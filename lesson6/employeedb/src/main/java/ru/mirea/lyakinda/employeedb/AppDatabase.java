package ru.mirea.lyakinda.employeedb;


import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import android.content.Context;

@Database(entities = {SuperHero.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    public abstract SuperHeroDao superheroDao();

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "superhero_database.db"
                            ).allowMainThreadQueries() // Для упрощения (в реальном проекте не рекомендуется)
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}