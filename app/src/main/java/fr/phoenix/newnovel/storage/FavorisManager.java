package fr.phoenix.newnovel.storage;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Entity;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.PrimaryKey;
import androidx.room.Query;

import java.util.ArrayList;
import java.util.List;

import fr.phoenix.newnovel.ListSiteTrad;
import fr.phoenix.newnovel.objet.Novel;
import fr.phoenix.newnovel.objet.SiteTrad;

public class FavorisManager {
    private static final String TAG = "FavorisManager";

    /**
     * Récupère la liste des favoris (Méthode synchrone pour usage simple)
     */
    public static List<Novel> getFavoris(Context context) {
        List<FavoriEntity> entities = AppDatabase.getInstance(context).favorisDao().getAllFavoris();
        List<Novel> novels = new ArrayList<>();
        for (FavoriEntity entity : entities) {
            novels.add(entity.toNovel());
        }
        return novels;
    }

    public static boolean estFavori(Context context, Novel novel) {
        return AppDatabase.getInstance(context).favorisDao().getFavoriByLien(novel.getLien()) != null;
    }

    /**
     * Ajoute un novel aux favoris
     * @param context contexte
     * @param novel novel à ajouter aux favoris
     */
    public static void addFavori(Context context, Novel novel) {
        AppDatabase.getInstance(context).favorisDao().insertFavori(new FavoriEntity(novel));
    }

    /**
     * Supprime un novel des favoris
     * @param context contexte
     * @param novel novel à supprimer des favoris
     */
    public static void removeFavori(Context context, Novel novel) {
        FavorisDao dao = AppDatabase.getInstance(context).favorisDao();
        FavoriEntity existant = dao.getFavoriByLien(novel.getLien());
        if (existant != null) {
            dao.deleteFavori(existant);
        }
    }

    /**
     * Alterne l'état favori.
     * Note: Dans une vraie appli, il vaudrait mieux passer un callback pour l'UI.
     */
    public static boolean toggleFavori(Context context, Novel novel) {
        FavorisDao dao = AppDatabase.getInstance(context).favorisDao();
        FavoriEntity existant = dao.getFavoriByLien(novel.getLien());

        if (existant != null) {
            dao.deleteFavori(existant);
            return false;
        } else {
            dao.insertFavori(new FavoriEntity(novel));
            return true;
        }
    }

    // --- ENTITÉ (Conversion Novel <-> BDD) ---

    @Entity(tableName = "favoris")
    public static class FavoriEntity {
        @PrimaryKey @NonNull
        public String lien;
        public String lienFonctionnel;
        public String nom;
        public String imageLien;
        public String siteTradName; // Pour récupérer le bon SiteTrad (Chireads, etc.)
        public String synopsis;
        public String classification;
        public String statutParution;

        public FavoriEntity() {}

        public FavoriEntity(Novel novel) {
            this.lien = novel.getLien();
            this.lienFonctionnel = novel.getLienFonctionnel();
            this.nom = novel.getNom();
            this.imageLien = novel.getImageLien();
            this.siteTradName = novel.getSiteTrad().getNom();
            this.synopsis = novel.getSynopsis();
            this.classification = novel.getClassification();
            this.statutParution = novel.getStatutParution();
        }

        public Novel toNovel() {
            try {
                // On réinstancie dynamiquement la classe du site de traduction
                SiteTrad site = ListSiteTrad.getSiteTrad(siteTradName);
                Novel novel = new Novel(nom, lien, site, imageLien);
                novel.setLienFonctionnel(lienFonctionnel);
                novel.setSynopsis(synopsis);
                novel.setClassification(classification);
                novel.setStatutParution(statutParution);
                return novel;
            } catch (Exception e) {
                Log.e(TAG, "Erreur lors de la conversion de FavoriEntity vers Novel", e);
                return null;
            }
        }
    }

    @Dao
    public interface FavorisDao {
        @Query("SELECT * FROM favoris")
        List<FavoriEntity> getAllFavoris();

        @Query("SELECT * FROM favoris WHERE lien = :lien LIMIT 1")
        FavoriEntity getFavoriByLien(String lien);

        @Insert(onConflict = OnConflictStrategy.REPLACE)
        void insertFavori(FavoriEntity favori);

        @Delete
        void deleteFavori(FavoriEntity favori);
    }
}