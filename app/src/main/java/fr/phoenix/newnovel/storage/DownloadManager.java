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

import org.jsoup.Jsoup;

import java.util.ArrayList;
import java.util.List;

import fr.phoenix.newnovel.ListSiteTrad;
import fr.phoenix.newnovel.objet.Chapitre;
import fr.phoenix.newnovel.objet.Novel;
import fr.phoenix.newnovel.objet.SiteTrad;

public class DownloadManager {
    private static final String TAG = "DownloadManager";

    /**
     * Récupère la liste de tous les novels qui ont au moins un chapitre téléchargé
     */
    public static List<Novel> getDownloadedNovels(Context context) {
        List<DownloadedNovelEntity> entities = AppDatabase.getInstance(context).downloadDao().getAllDownloadedNovels();
        List<Novel> novels = new ArrayList<>();
        for (DownloadedNovelEntity entity : entities) {
            Novel n = entity.toNovel();
            if (n != null) novels.add(n);
        }
        return novels;
    }

    /**
     * Récupère tous les chapitres téléchargés pour un novel donné
     * @param context Le contexte
     * @param novel Le novel dont on veut les chapitres
     * @return Liste des chapitres téléchargés du novel
     */
    public static List<Chapitre> getDownloadedChaptersForNovel(Context context, Novel novel) {
        // 1. Récupération des entités depuis la BDD
        List<DownloadedChapterEntity> entities = AppDatabase.getInstance(context)
                .downloadDao()
                .getChaptersByNovelLien(novel.getLien());

        // 2. Conversion des entités en objets Chapitre
        List<Chapitre> chapitres = new ArrayList<>();
        for (DownloadedChapterEntity entity : entities) {
            // On utilise la méthode toChapitre qu'on a créée précédemment
            chapitres.add(entity.toChapitre(novel));
        }

        return chapitres;
    }

    /**
     * Supprime un novel et tous ses chapitres du stockage local
     */
    public static void deleteNovelDownloads(Context context, Novel novel) {
        AppDatabase db = AppDatabase.getInstance(context);
        // Supprimer les chapitres d'abord (intégrité)
        db.downloadDao().deleteChaptersByNovelLien(novel.getLien());
        // Supprimer l'entrée du novel
        DownloadedNovelEntity entity = db.downloadDao().getDownloadedNovelByLien(novel.getLien());
        if (entity != null) {
            db.downloadDao().deleteDownloadedNovel(entity);
        }
    }

    /**
     * Sauvegarde le contenu d'un chapitre pour la lecture hors-ligne
     */
    public static void saveDownloadedChapter(Context context, Chapitre chapitre) {
        new Thread(()->{
            AppDatabase db = AppDatabase.getInstance(context);

            // On vérifie si le novel est déjà enregistré
            DownloadedNovelEntity existingNovel = db.downloadDao().getDownloadedNovelByLien(chapitre.getNovel().getLien());

            if (existingNovel == null) {
                // Premier téléchargement pour ce novel : on récupère l'image
                byte[] imageBytes = downloadImageBytes(chapitre.getNovel().getImageLien());
                db.downloadDao().insertDownloadedNovel(new DownloadedNovelEntity(chapitre.getNovel(), imageBytes));
            }

            // On enregistre le chapitre
            db.downloadDao().insertDownloadedChapter(new DownloadedChapterEntity(chapitre));
        }).start();
    }

    /**
     * Vérifie si un chapitre spécifique est disponible hors-ligne
     */
    public static boolean isChapterDownloaded(Context context, String chapitreLien) {
        return AppDatabase.getInstance(context).downloadDao().getChapterByLien(chapitreLien) != null;
    }

    private static byte[] downloadImageBytes(String imageUrl) {
        try {
            return Jsoup.connect(imageUrl)
                    .ignoreContentType(true)
                    .execute()
                    .bodyAsBytes();
        } catch (Exception e) {
            Log.e(TAG, "Erreur téléchargement image : " + imageUrl, e);
            return null;
        }
    }

    // --- ENTITÉS ---

    @Entity(tableName = "downloaded_novels")
    public static class DownloadedNovelEntity {
        @PrimaryKey @NonNull
        public String lien;
        public String nom;
        public String imageLien;
        public byte[] imageData;
        public String siteTradName;// Pour récupérer le bon SiteTrad (Chireads, etc.)
        public String synopsis;
        public String classification;
        public String statutParution;

        public DownloadedNovelEntity() {}

        public DownloadedNovelEntity(Novel novel, byte[] imageData) {
            this.lien = novel.getLien();
            this.nom = novel.getNom();
            this.imageLien = novel.getImageLien();
            this.imageData = imageData;
            this.siteTradName = novel.getSiteTrad().getNom();
            this.synopsis = novel.getSynopsis();
            this.classification = novel.getClassification();
            this.statutParution = novel.getStatutParution();
        }

        public Novel toNovel() {
            try {
                SiteTrad site = ListSiteTrad.getSiteTrad(siteTradName);
                Novel novel = new Novel(nom, lien, site, imageLien);
                novel.setImageData(imageData);
                novel.setSynopsis(synopsis);
                novel.setClassification(classification);
                novel.setStatutParution(statutParution);
                return novel;
            } catch (Exception e) {
                Log.e(TAG, "Erreur conversion DownloadedNovelEntity", e);
                return null;
            }
        }
    }

    @Entity(tableName = "downloaded_chapters")
    public static class DownloadedChapterEntity {
        @PrimaryKey @NonNull
        public String lien;
        public String novelLien;
        public String titre;
        public int numero;
        public String textChapitre;

        public DownloadedChapterEntity() {}

        /**
         * Constructeur pour créer l'entité à partir de l'objet Chapitre
         */
        public DownloadedChapterEntity(Chapitre chapitre) {
            this.lien = chapitre.getLien();
            this.novelLien = chapitre.getNovel().getLien();
            this.titre = chapitre.getTitre();
            this.numero = chapitre.getNumero();

            // On convertit le CharSequence en String pour le stockage SQLite
            if (chapitre.getTexteChapitre() != null) {
                this.textChapitre = chapitre.getTexteChapitre().toString();
            }
        }

        /**
         * Reconvertit l'entité en objet Chapitre
         * @param parentNovel Le novel associé récupéré via DownloadedNovelEntity
         */
        public Chapitre toChapitre(Novel parentNovel) {
            Chapitre chapitre = new Chapitre(titre, lien, numero, parentNovel);

            chapitre.setTexteChapitre(this.textChapitre);

            return chapitre;
        }
    }

    // --- DAO ---

    @Dao
    public interface DownloadDao {
        @Insert(onConflict = OnConflictStrategy.REPLACE)
        void insertDownloadedNovel(DownloadedNovelEntity novel);

        @Query("SELECT * FROM downloaded_novels")
        List<DownloadedNovelEntity> getAllDownloadedNovels();

        @Query("SELECT * FROM downloaded_novels WHERE lien = :lien LIMIT 1")
        DownloadedNovelEntity getDownloadedNovelByLien(String lien);

        @Query("SELECT * FROM downloaded_chapters WHERE novelLien = :novelLien ORDER BY numero ASC")
        List<DownloadedChapterEntity> getChaptersByNovelLien(String novelLien);

        @Delete
        void deleteDownloadedNovel(DownloadedNovelEntity novel);

        @Insert(onConflict = OnConflictStrategy.REPLACE)
        void insertDownloadedChapter(DownloadedChapterEntity chapter);

        @Query("SELECT * FROM downloaded_chapters WHERE lien = :lien LIMIT 1")
        DownloadedChapterEntity getChapterByLien(String lien);

        @Query("DELETE FROM downloaded_chapters WHERE novelLien = :novelLien")
        void deleteChaptersByNovelLien(String novelLien);
    }
}