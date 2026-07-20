package fr.phoenix.newnovel.sitetrad;

import android.text.Html;
import android.text.Spanned;
import android.util.Log;

import org.jsoup.Jsoup;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import fr.phoenix.newnovel.activity.ListNovelActivity;
import fr.phoenix.newnovel.activity.NovelActivity;
import fr.phoenix.newnovel.interfaces.IRecupereChapitre;
import fr.phoenix.newnovel.objet.Chapitre;
import fr.phoenix.newnovel.objet.Novel;
import fr.phoenix.newnovel.objet.SiteTrad;

public class NovelFrance extends SiteTrad {
    private static final String TAG = "NovelFrance";
    private static final String BASE_URL = "https://novelfrance.fr";
    private static final String API_CHAPTERS_URL = BASE_URL + "/api/chapters/%s?skip=%d&take=50&order=asc";

    public NovelFrance() {
        super("NovelFrance", BASE_URL);
    }

    @Override
    public void recupererListNovels(ListNovelActivity activity) {
        new Thread(() -> {
            try {
                int skip = 0;
                int take = 100;
                boolean hasMore = true;

                while (hasMore) {
                    List<Novel> listNovels = new ArrayList<>();
                    String apiUrl = String.format(Locale.ROOT,
                            BASE_URL + "/api/search?sortBy=views&sortOrder=desc&skip=%d&take=%d", skip, take);

                    String jsonResponse = Jsoup.connect(apiUrl)
                            .userAgent("Mozilla/5.0")
                            .ignoreContentType(true)
                            .execute()
                            .body();

                    JSONObject root = new JSONObject(jsonResponse);
                    JSONArray novelsArray = root.optJSONArray("novels");
                    int totalCount = root.optInt("total", 0);

                    if (novelsArray != null && novelsArray.length() > 0) {
                        for (int i = 0; i < novelsArray.length(); i++) {
                            JSONObject obj = novelsArray.getJSONObject(i);

                            // Extraction des infos de base
                            String title = obj.optString("title");
                            String novelLien = BASE_URL + "/novel/" + obj.optString("slug");
                            String novelLienFonctionnel = BASE_URL + "/api/chapters/" + obj.optString("slug");
                            String imageUrl = BASE_URL + obj.optString("coverImage");

                            // Création de l'objet Novel
                            Novel novel = new Novel(title, novelLien, this, imageUrl);
                            novel.setLienFonctionnel(novelLienFonctionnel);

                            // Extraction des infos supplémentaires dispos dans le JSON
                            novel.setSynopsis(obj.optString("description"));
                            novel.setStatutParution(tradStatusEnFrancais(obj.optString("status")));

                            listNovels.add(novel);
                        }

                        skip += listNovels.size();

                        // On envoie les résultats au fur et à mesure à l'UI pour ne pas faire attendre l'utilisateur
                        activity.addNovelToList(listNovels);

                        // On s'arrête si on a tout récupéré ou si l'API ne renvoie plus rien
                        hasMore = skip < totalCount;
                    } else {
                        hasMore = false;
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "Erreur lors de la récupération totale des novels", e);
            }

            activity.runOnUiThread(activity::finChargement);
        }).start();
    }

    @Override
    public void recupererNovel(NovelActivity activity, Novel novel) {
        new Thread(() -> {
            try {
                novel.clearChapitres();
                int skip = 0;
                int take = 100;
                boolean hasMore = true;

                while (hasMore) {
                    List<Chapitre> listeChapitres = new ArrayList<>();
                    String apiUrl = String.format(Locale.ROOT,
                            novel.getLienFonctionnel() +"?skip=%d&take=%d&order=asc", skip, take);

                    String jsonResponse = Jsoup.connect(apiUrl)
                            .userAgent("Mozilla/5.0")
                            .ignoreContentType(true)
                            .execute()
                            .body();

                    JSONObject root = new JSONObject(jsonResponse);
                    JSONArray chaptersArray = root.optJSONArray("chapters");
                    int totalCount = root.optInt("total", 0);

                    if (chaptersArray != null && chaptersArray.length() > 0) {
                        for (int i = 0; i < chaptersArray.length(); i++) {
                            JSONObject obj = chaptersArray.getJSONObject(i);

                            // Extraction des infos de base
                            String title = obj.optString("title");
                            String chapitreUrl = novel.getLienFonctionnel() + "/" + obj.optString("slug");

                            // Création de l'objet Novel
                            Chapitre chapitre = new Chapitre(title, chapitreUrl, skip + i + 1, novel);

                            listeChapitres.add(chapitre);
                        }

                        skip += listeChapitres.size();
                        novel.ajouterChapitres(listeChapitres);
                        activity.chapitreAjoutes(listeChapitres, false);

                        // On envoie les résultats au fur et à mesure à l'UI pour ne pas faire attendre l'utilisateur

                        // On s'arrête si on a tout récupéré ou si l'API ne renvoie plus rien
                        hasMore = skip < totalCount;
                    } else {
                        hasMore = false;
                    }
                }
                activity.novelRecupere();
            } catch (Exception e) {
                Log.e(TAG, "Erreur lors de la récupération totale des novels", e);
                activity.erreurRecuperationNovel();
            }
        }).start();
    }

    @Override
    public void recupererChapitreInThread(IRecupereChapitre retour, Chapitre chapitre) {
        new Thread(() -> {
            try {
                // L'URL est maintenant celle de l'API JSON
                // Exemple : https://novelfrance.fr/api/chapters/shadow-slave/chapter-2887
                String apiUrl = chapitre.getLien();

                String jsonResponse = Jsoup.connect(apiUrl)
                        .userAgent("Mozilla/5.0")
                        .ignoreContentType(true)
                        .execute()
                        .body();

                JSONObject root = new JSONObject(jsonResponse);
                JSONArray paragraphs = root.optJSONArray("paragraphs");

                if (paragraphs != null && paragraphs.length() > 0) {
                    StringBuilder contentBuilder = new StringBuilder();

                    for (int i = 0; i < paragraphs.length(); i++) {
                        JSONObject p = paragraphs.getJSONObject(i);
                        String text = p.optString("content", "");

                        if (!text.isEmpty()) {
                            // On ajoute le texte et deux retours à la ligne pour séparer les paragraphes
                            contentBuilder.append(text).append("<br><br>");
                        }
                    }

                    // Conversion du texte accumulé en Spanned pour l'affichage dans le TextView
                    // Utilisation de FROM_HTML_MODE_LEGACY pour interpréter les <br>
                    Spanned spannedText = Html.fromHtml(contentBuilder.toString(), Html.FROM_HTML_MODE_LEGACY);
                    chapitre.setTexteChapitre(spannedText);
                }

                // Notification du succès
                retour.chapitreRecupere(chapitre);

            } catch (Exception e) {
                Log.e(TAG, "Erreur lors de la récupération du chapitre via API JSON", e);
                // Il est préférable de notifier même en cas d'erreur pour débloquer l'UI
                retour.chapitreRecupere(chapitre);
            }
        }).start();
    }

    /**
     * Convertit le statut anglais de l'API en français.
     */
    private String tradStatusEnFrancais(String status) {
        switch (status) {
            case "COMPLETED": return "Terminé";
            case "ONGOING":   return "En cours";
            case "HIATUS":    return "En pause";
            case "ABANDONED": return "Abandonné";
            default:          return status;
        }
    }
}