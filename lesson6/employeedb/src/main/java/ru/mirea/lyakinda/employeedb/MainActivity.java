package ru.mirea.lyakinda.employeedb;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private SuperHeroAdapter adapter;
    private AppDatabase database;
    private SuperHeroDao superheroDao;

    private EditText etName, etRealName, etUniverse, etPowers, etPowerLevel, etFirstAppearance;
    private Button btnAdd, btnDeleteAll, btnShowAll, btnSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Инициализация базы данных
        database = App.getInstance().getDatabase();
        superheroDao = database.superheroDao();

        // Инициализация UI элементов
        initUI();

        // Настройка RecyclerView
        setupRecyclerView();

        // Загрузка и отображение данных
        loadSuperheroes();
    }

    private void initUI() {
        recyclerView = findViewById(R.id.recyclerView);

        etName = findViewById(R.id.etName);
        etRealName = findViewById(R.id.etRealName);
        etUniverse = findViewById(R.id.etUniverse);
        etPowers = findViewById(R.id.etPowers);
        etPowerLevel = findViewById(R.id.etPowerLevel);
        etFirstAppearance = findViewById(R.id.etFirstAppearance);

        btnAdd = findViewById(R.id.btnAdd);
        btnDeleteAll = findViewById(R.id.btnDeleteAll);
        btnShowAll = findViewById(R.id.btnShowAll);
        btnSearch = findViewById(R.id.btnSearch);

        // Обработчики нажатий
        btnAdd.setOnClickListener(v -> addSuperHero());
        btnDeleteAll.setOnClickListener(v -> deleteAllSuperheroes());
        btnShowAll.setOnClickListener(v -> loadSuperheroes());
        btnSearch.setOnClickListener(v -> searchByUniverse());
    }

    private void setupRecyclerView() {
        adapter = new SuperHeroAdapter(List.of());
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void loadSuperheroes() {
        new Thread(() -> {
            List<SuperHero> superheroes = superheroDao.getAll();
            runOnUiThread(() -> adapter.updateData(superheroes));
        }).start();
    }

    private void addSuperHero() {
        // Получение данных из полей ввода
        String name = etName.getText().toString().trim();
        String realName = etRealName.getText().toString().trim();
        String universe = etUniverse.getText().toString().trim();
        String powers = etPowers.getText().toString().trim();
        String powerLevelStr = etPowerLevel.getText().toString().trim();
        String firstAppearance = etFirstAppearance.getText().toString().trim();

        // Валидация
        if (name.isEmpty() || realName.isEmpty() || universe.isEmpty() ||
                powers.isEmpty() || powerLevelStr.isEmpty()) {
            Toast.makeText(this, "Заполните все обязательные поля!", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int powerLevel = Integer.parseInt(powerLevelStr);

            // Создание нового супер-героя
            SuperHero superhero = new SuperHero(
                    name, realName, universe, powers, powerLevel, firstAppearance
            );

            // Добавление в базу данных в отдельном потоке
            new Thread(() -> {
                superheroDao.insert(superhero);
                runOnUiThread(() -> {
                    Toast.makeText(this, "Супер-герой добавлен!", Toast.LENGTH_SHORT).show();
                    clearFields();
                    loadSuperheroes(); // Обновление списка
                });
            }).start();

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Уровень силы должен быть числом!", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteAllSuperheroes() {
        new Thread(() -> {
            superheroDao.deleteAll();
            runOnUiThread(() -> {
                Toast.makeText(this, "Все супер-герои удалены!", Toast.LENGTH_SHORT).show();
                loadSuperheroes(); // Обновление списка
            });
        }).start();
    }

    private void searchByUniverse() {
        String universe = etUniverse.getText().toString().trim();

        if (universe.isEmpty()) {
            Toast.makeText(this, "Введите вселенную для поиска", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            List<SuperHero> superheroes = superheroDao.getByUniverse(universe);
            runOnUiThread(() -> {
                if (superheroes.isEmpty()) {
                    Toast.makeText(this, "Супер-герои не найдены", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Найдено: " + superheroes.size(), Toast.LENGTH_SHORT).show();
                }
                adapter.updateData(superheroes);
            });
        }).start();
    }

    private void clearFields() {
        etName.setText("");
        etRealName.setText("");
        etUniverse.setText("");
        etPowers.setText("");
        etPowerLevel.setText("");
        etFirstAppearance.setText("");
    }
}