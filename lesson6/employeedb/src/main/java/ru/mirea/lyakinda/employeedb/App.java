package ru.mirea.lyakinda.employeedb;


import android.app.Application;

public class App extends Application {
    private static App instance;
    private AppDatabase database;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        database = AppDatabase.getInstance(this);

        // Добавим тестовые данные при первом запуске
        populateInitialData();
    }

    public static App getInstance() {
        return instance;
    }

    public AppDatabase getDatabase() {
        return database;
    }

    private void populateInitialData() {
        new Thread(() -> {
            if (getDatabase().superheroDao().getCount() == 0) {
                // Добавляем начальные данные
                SuperHero hero1 = new SuperHero(
                        "Супермен",
                        "Кларк Кент",
                        "DC Comics",
                        "Неуязвимость, полет, суперсила, тепловое зрение",
                        95,
                        "Action Comics #1 (1938)"
                );

                SuperHero hero2 = new SuperHero(
                        "Бэтмен",
                        "Брюс Уэйн",
                        "DC Comics",
                        "Высокий интеллект, боевые искусства, технологии",
                        90,
                        "Detective Comics #27 (1939)"
                );

                SuperHero hero3 = new SuperHero(
                        "Человек-паук",
                        "Питер Паркер",
                        "Marvel Comics",
                        "Паучье чутье, способность лазать по стенам, сверхчеловеческая сила",
                        85,
                        "Amazing Fantasy #15 (1962)"
                );

                getDatabase().superheroDao().insert(hero1);
                getDatabase().superheroDao().insert(hero2);
                getDatabase().superheroDao().insert(hero3);
            }
        }).start();
    }
}
