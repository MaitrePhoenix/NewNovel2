package fr.phoenix.newnovel.storage;

import android.content.Context;

import androidx.room.AutoMigration;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {
        ReprendreChapitreManager.ReprendreChapitre.class,
        FavorisManager.FavoriEntity.class,
        DownloadManager.DownloadedNovelEntity.class,
        DownloadManager.DownloadedChapterEntity.class,
        SettingsManager.SiteTradExclu.class,
        MemoManager.MemoEntity.class
}, version = 5, autoMigrations = {
        @AutoMigration(from = 1, to = 2),
        @AutoMigration(from = 2, to = 3),
        @AutoMigration(from = 3, to = 4),
        @AutoMigration(from = 4, to = 5)
})
public abstract class AppDatabase extends RoomDatabase {
    public abstract ReprendreChapitreManager.PositionLectureDao positionLectureDao();
    public abstract FavorisManager.FavorisDao favorisDao();
    public abstract DownloadManager.DownloadDao downloadDao();
    public abstract SettingsManager.SettingsDao settingsDao();
    public abstract MemoManager.MemoDao memoDao();

    private static AppDatabase instance;

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "newnovel_db")
                    .allowMainThreadQueries()
                    .build();
        }
        return instance;
    }
}