package fr.phoenix.newnovel.storage;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Entity;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.PrimaryKey;
import androidx.room.Query;

import java.util.List;

import fr.phoenix.newnovel.objet.SiteTrad;

public class SettingsManager {

    public static boolean isSiteTradExclu(Context context, SiteTrad siteTrad) {
        return AppDatabase.getInstance(context)
                .settingsDao()
                .getSiteTradExcluByNom(siteTrad.getNom()) != null;
    }

    public static void addSiteTradExclu(Context context, SiteTrad siteTrad) {
        AppDatabase.getInstance(context)
                .settingsDao()
                .addSiteTradExclu(new SiteTradExclu(siteTrad.getNom()));
    }

    public static void removeSiteTradExclu(Context context, SiteTrad siteTrad) {
        AppDatabase.getInstance(context)
                .settingsDao()
                .removeSiteTradExclu(new SiteTradExclu(siteTrad.getNom()));
    }

    @Entity(tableName = "sitetrad_exclu")
    public static class SiteTradExclu {
        @PrimaryKey
        @NonNull
        public String nom;

        public SiteTradExclu(@NonNull String nom) {
            this.nom = nom;
        }
    }

    @Dao
    public interface SettingsDao {
        @Query("SELECT * FROM sitetrad_exclu WHERE nom = :nom LIMIT 1")
        SiteTradExclu getSiteTradExcluByNom(String nom);

        @Insert(onConflict = OnConflictStrategy.REPLACE)
        void addSiteTradExclu(SiteTradExclu siteTradExclu);

        @Delete
        void removeSiteTradExclu(SiteTradExclu siteTradExclu);
    }
}
