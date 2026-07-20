package fr.phoenix.newnovel.storage;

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

import fr.phoenix.newnovel.objet.Memo;

public class MemoManager {

    /**
     * Récupère tous les mémos associés à un Novel spécifique, triés par leur ordre de position.
     */
    public static List<Memo> getMemosByNovel(android.content.Context context, String novelLien) {
        List<MemoEntity> entities = AppDatabase.getInstance(context).memoDao().getMemosForNovel(novelLien);
        List<Memo> memos = new ArrayList<>();
        for (MemoEntity entity : entities) {
            memos.add(entity.toMemo());
        }
        return memos;
    }

    /**
     * Sauvegarde ou met à jour un mémo dans la base de données.
     * Grâce à OnConflictStrategy.REPLACE et l'UUID stable, Room fera automatiquement un UPDATE si le mémo existe déjà.
     */
    public static void saveMemo(android.content.Context context, String novelLien, Memo memo) {
        AppDatabase.getInstance(context).memoDao().insertMemo(new MemoEntity(novelLien, memo));
    }

    /**
     * Supprime un mémo de la base de données via son UUID.
     */
    public static void deleteMemo(android.content.Context context, String novelLien, Memo memo) {
        AppDatabase.getInstance(context).memoDao().deleteMemo(new MemoEntity(novelLien, memo));
    }

    /**
     * Supprime l'intégralité des mémos liés à un roman.
     */
    public static void deleteAllMemosForNovel(android.content.Context context, String novelLien) {
        AppDatabase.getInstance(context).memoDao().clearMemosForNovel(novelLien);
    }

    // --- ENTITÉ ROOM ---

    @Entity(tableName = "memos")
    public static class MemoEntity {

        @PrimaryKey
        @NonNull
        public String id = ""; // 🛠️ L'UUID devient la clé primaire absolue de la table

        @NonNull
        public String novelLien = ""; // Index de liaison avec le roman

        public String nom = "";
        public String description;
        public int position; // Conservé pour maintenir l'ordre d'affichage (ORDER BY)

        // Constructeur vide obligatoire exigé par Room (avec valeurs par défaut pour les champs non-null)
        public MemoEntity() {}

        public MemoEntity(String novelLien, Memo memo) {
            this.id = memo.getId();
            this.novelLien = novelLien != null ? novelLien : "";
            this.nom = memo.getNom() != null ? memo.getNom() : "";
            this.description = memo.getDescription();
            this.position = memo.getPosition();
        }

        public Memo toMemo() {
            // Restauration de l'objet Java avec son UUID d'origine
            return new Memo(this.id, this.nom, this.description, this.position);
        }
    }

    // --- DAO (Data Access Object) ---

    @Dao
    public interface MemoDao {
        // Récupère les mémos d'un livre et les classe par leur ordre logique de position
        @Query("SELECT * FROM memos WHERE novelLien = :novelLien ORDER BY position ASC")
        List<MemoEntity> getMemosForNovel(String novelLien);

        @Insert(onConflict = OnConflictStrategy.REPLACE)
        void insertMemo(MemoEntity memo);

        @Delete
        void deleteMemo(MemoEntity memo);

        @Query("DELETE FROM memos WHERE novelLien = :novelLien")
        void clearMemosForNovel(String novelLien);
    }
}