package fr.phoenix.newnovel.storage;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Dao;
import androidx.room.Entity;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.PrimaryKey;
import androidx.room.Query;

import fr.phoenix.newnovel.objet.Chapitre;
import fr.phoenix.newnovel.objet.Novel;

/**
 * permet de sauvegarder la position du scroll du dernier chapitre lu d'un novel
 * et par la même occasion de récupérer le dernier chapitre lu
 */
public class ReprendreChapitreManager {

    /**
     * Récupère le numéro du dernier chapitre
     * @param context contexte
     * @param novel novel dont on veut récupérer le dernier chapitre
     * @return numéro du dernier chapitre
     */
    public static int getLastChapitreLu(Context context, Novel novel) {
        ReprendreChapitre pos = AppDatabase.getInstance(context)
                .positionLectureDao()
                .getPositionByNovel(novel.getLien());

        return (pos != null) ? pos.numeroChapitre : 1;
    }

    /**
     * Récupère la position du scroll pour un chapitre spécifique
     * @param context contexte
     * @param chapitre chapitre dont on veut récupérer la position du scroll
     * @return position du scroll
     */
    public static int getPositionScroll(Context context, Chapitre chapitre) {
        ReprendreChapitre pos = AppDatabase.getInstance(context)
                .positionLectureDao()
                .getPositionByNovel(chapitre.getNovel().getLien());

        // On ne rend le scroll que si on est sur le bon chapitre
        if (pos != null && pos.numeroChapitre == chapitre.getNumero()) {
            return pos.positionScroll;
        }
        return 0;
    }

    /**
     * Sauvegarde la position du scroll pour un chapitre spécifique, sauvegarde également le numéro du chapitre comme étant le dernier lu
     * @param context contexte
     * @param chapitre chapitre dont on veut sauvegarder la position du scroll
     * @param positionScroll position du scroll
     */
    public static void setPositionScroll(Context context, Chapitre chapitre, int positionScroll) {
        ReprendreChapitre nouvellePos = new ReprendreChapitre(
                chapitre.getNovel().getLien(),
                chapitre.getNumero(),
                positionScroll
        );

        AppDatabase.getInstance(context)
                .positionLectureDao()
                .savePosition(nouvellePos);
    }

    @Entity(tableName = "reprendre_chapitre")
    public static class ReprendreChapitre {
        @PrimaryKey
        @NonNull
        public String novelLien; // Utilisation du lien comme clé unique
        public int numeroChapitre;
        public int positionScroll;

        public ReprendreChapitre(@NonNull String novelLien, int numeroChapitre, int positionScroll) {
            this.novelLien = novelLien;
            this.numeroChapitre = numeroChapitre;
            this.positionScroll = positionScroll;
        }
    }

    @Dao
    public interface PositionLectureDao {
        @Query("SELECT * FROM reprendre_chapitre WHERE novelLien = :lien LIMIT 1")
        ReprendreChapitre getPositionByNovel(String lien);

        @Insert(onConflict = OnConflictStrategy.REPLACE)
        void savePosition(ReprendreChapitre position);
    }
}