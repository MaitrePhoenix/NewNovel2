package fr.phoenix.newnovel.storage;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {
        ReprendreChapitreManager.ReprendreChapitre.class,
        FavorisManager.FavoriEntity.class,
        DownloadManager.DownloadedNovelEntity.class,
        DownloadManager.DownloadedChapterEntity.class,
        SettingsManager.SiteTradExclu.class
}, version = 1)
public abstract class AppDatabase extends RoomDatabase {
    public abstract ReprendreChapitreManager.PositionLectureDao positionLectureDao();
    public abstract FavorisManager.FavorisDao favorisDao();
    public abstract DownloadManager.DownloadDao downloadDao();
    public abstract SettingsManager.SettingsDao settingsDao();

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