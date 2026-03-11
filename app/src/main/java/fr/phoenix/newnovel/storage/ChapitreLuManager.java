package fr.phoenix.newnovel.storage;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

import fr.phoenix.newnovel.objet.Chapitre;
import fr.phoenix.newnovel.objet.Novel;

public class ChapitreLuManager {
    private static final String TAG = "ChapitreLuManager";

    private static final String PREF_NAME = "ChapitreLuPref";
    private static final String KEY_CHAPITRES = "liste_chapitres_lu";

    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * Récupère l'historique des chapitres lus, tous novels confondus
     * @param context contexte
     * @return l'historique des chapitres lus
     */
    private static Map<String, List<String>> getHistorique(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY_CHAPITRES, null);
        if (json == null || json.isEmpty()) return new HashMap<>();
        try {
            return mapper.readValue(json, new TypeReference<>() {
            });
        } catch (Exception e) {
            Log.e(TAG, "Erreur lecture historique", e);
            return new HashMap<>();
        }
    }

    /**
     * marque un chapitre comme lu
     * @param context contexte
     * @param chapitre chapitre à marquer comme lu
     */
    public static void marquerCommeLu(Context context, Chapitre chapitre) {
        if (estLu(context, chapitre)) return;

        Map<String, List<String>> historique = getHistorique(context);
        List<String> intervalles = historique.getOrDefault(chapitre.getNovel().getLien(), new ArrayList<>());

        // 1. On décompresse tout en un Set pour ajouter le nouveau numéro et trier
        TreeSet<Integer> tousLesNums = decompresser(intervalles);
        tousLesNums.add(chapitre.getNumero());

        // 2. On recompresse en liste d'intervalles
        List<String> nouveauxIntervalles = compresser(tousLesNums);

        historique.put(chapitre.getNovel().getLien(), nouveauxIntervalles);
        sauvegarder(context, historique);
    }

    /**
     * Vérifie si le chapitre du novel est lu
     * @param context contexte
     * @param chapitre chapitre à vérifier
     * @return true si le chapitre est lu, false sinon
     */
    public static boolean estLu(Context context, Chapitre chapitre) {
        int numero = chapitre.getNumero();
        List<String> intervalles = getHistorique(context).get(chapitre.getNovel().getLien());
        if (intervalles == null) return false;

        for (String s : intervalles) {
            if (s.contains("-")) {
                String[] bornes = s.split("-");
                int debut = Integer.parseInt(bornes[0]);
                int fin = Integer.parseInt(bornes[1]);
                if (numero >= debut && numero <= fin) {
                    return true;
                }
            } else if (Integer.parseInt(s) == numero) {
                return true;
            }
        }
        return false;
    }

    /**
     * défini les chapitres lus d'un novel en fournissant une intervale et en supprimant les autres
     * si fin == 0, on supprime tout
     * @param context contexte
     * @param novel novel auquel on veut définir l'intervale
     * @param debut début de l'intervale
     * @param fin fin de l'intervale
     */
    public static void ecraserChapitresLu(Context context, Novel novel, int debut, int fin) {
        if (fin == 0){
            Map<String, List<String>> historique = getHistorique(context);
            historique.remove(novel.getLien());
            sauvegarder(context, historique);
            return;
        }
        if (debut > fin || debut < 1) {
            return;
        }

        Map<String, List<String>> historique = getHistorique(context);
        String novelLien = novel.getLien();

        List<String> nouvelleIntevalle = List.of(format(debut, fin));

        historique.put(novelLien, nouvelleIntevalle);
        sauvegarder(context, historique);
    }

    /**
     * Décompresse une liste d'intervalles en un Set d'entiers
     * @param intervalles liste d'intervalles
     * @return set d'entiers
     */
    private static TreeSet<Integer> decompresser(List<String> intervalles) {
        TreeSet<Integer> nums = new TreeSet<>();
        for (String s : intervalles) {
            if (s.contains("-")) {
                String[] b = s.split("-");
                int debut = Integer.parseInt(b[0]);
                int fin = Integer.parseInt(b[1]);
                for (int i = debut; i <= fin; i++) nums.add(i);
            } else {
                nums.add(Integer.parseInt(s));
            }
        }
        return nums;
    }

    /**
     * Compresse un Set d'entiers en une liste d'intervalles
     * @param nums set d'entiers
     * @return liste d'intervalles
     */
    private static List<String> compresser(TreeSet<Integer> nums) {
        if (nums.isEmpty()) return new ArrayList<>();
        List<String> result = new ArrayList<>();

        Integer first = nums.first();
        Integer last = first;

        for (Integer n : nums) {
            if (n.equals(first)) continue;
            if (n == last + 1) {
                last = n;
            } else {
                result.add(format(first, last));
                first = n;
                last = n;
            }
        }
        result.add(format(first, last));
        return result;
    }

    /**
     * Formatte un intervalle en une chaîne de caractères
     *
     * @param start début de l'intervalle
     * @param end fin de l'intervalle
     * @return chaîne de caractères représentant l'intervalle
     */
    private static String format(int start, int end) {
        return (start == end) ? String.valueOf(start) : start + "-" + end;
    }

    /**
     * Sauvegarde l'historique des chapitres lus
     * @param context contexte
     * @param map l'historique des chapitres lus
     */
    private static void sauvegarder(Context context, Map<String, List<String>> map) {
        try {
            String json = mapper.writeValueAsString(map);
            context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                    .edit().putString(KEY_CHAPITRES, json).apply();
        } catch (Exception e) {
            Log.e(TAG, "Erreur sauvegarde", e);
        }
    }
}