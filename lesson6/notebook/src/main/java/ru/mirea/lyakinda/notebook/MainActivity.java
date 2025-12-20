package ru.mirea.lyakinda.notebook;


import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private EditText etFileName, etQuote;
    private Button btnSave, btnLoad;
    private ListView lvFiles;
    private final String DIR_NAME = "MyQuotes";
    private File documentsDir;
    private static final int REQUEST_PERMISSION_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Инициализация элементов
        etFileName = findViewById(R.id.etFileName);
        etQuote = findViewById(R.id.etQuote);
        btnSave = findViewById(R.id.btnSave);
        btnLoad = findViewById(R.id.btnLoad);
        lvFiles = findViewById(R.id.lvFiles);

        // Получение пути к директории Documents
        documentsDir = Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_DOCUMENTS);

        // Создание поддиректории MyQuotes
        File myQuotesDir = new File(documentsDir, DIR_NAME);
        if (!myQuotesDir.exists()) {
            myQuotesDir.mkdirs();
        }

        // Проверка и запрос разрешений
        checkAndRequestPermissions();

        // Обработчик сохранения
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveQuoteToFile();
            }
        });

        // Обработчик загрузки
        btnLoad.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadQuoteFromFile();
            }
        });

        // Обновление списка файлов
        updateFileList();
    }

    private void checkAndRequestPermissions() {
        List<String> permissionsNeeded = new ArrayList<>();

        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        }

        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.READ_EXTERNAL_STORAGE);
        }

        if (!permissionsNeeded.isEmpty()) {
            ActivityCompat.requestPermissions(this,
                    permissionsNeeded.toArray(new String[0]),
                    REQUEST_PERMISSION_CODE);
        }
    }

    private void saveQuoteToFile() {
        String fileName = etFileName.getText().toString().trim();
        String quote = etQuote.getText().toString().trim();

        if (fileName.isEmpty() || quote.isEmpty()) {
            Toast.makeText(this, "Заполните все поля!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Добавляем расширение .txt если его нет
        if (!fileName.endsWith(".txt")) {
            fileName += ".txt";
        }

        File file = new File(documentsDir, DIR_NAME + "/" + fileName);

        try (FileOutputStream fos = new FileOutputStream(file);
             OutputStreamWriter osw = new OutputStreamWriter(fos, StandardCharsets.UTF_8)) {

            osw.write(quote);
            osw.flush();

            Toast.makeText(this, "Цитата сохранена в " + file.getAbsolutePath(),
                    Toast.LENGTH_LONG).show();
            clearFields();
            updateFileList();

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Ошибка сохранения: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void loadQuoteFromFile() {
        String fileName = etFileName.getText().toString().trim();

        if (fileName.isEmpty()) {
            Toast.makeText(this, "Введите имя файла!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!fileName.endsWith(".txt")) {
            fileName += ".txt";
        }

        File file = new File(documentsDir, DIR_NAME + "/" + fileName);

        if (!file.exists()) {
            Toast.makeText(this, "Файл не найден!", Toast.LENGTH_SHORT).show();
            return;
        }

        try (FileInputStream fis = new FileInputStream(file);
             InputStreamReader isr = new InputStreamReader(fis, StandardCharsets.UTF_8);
             BufferedReader br = new BufferedReader(isr)) {

            StringBuilder stringBuilder = new StringBuilder();
            String line;

            while ((line = br.readLine()) != null) {
                stringBuilder.append(line).append("\n");
            }

            etQuote.setText(stringBuilder.toString().trim());
            Toast.makeText(this, "Цитата загружена!", Toast.LENGTH_SHORT).show();

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Ошибка чтения файла", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateFileList() {
        File dir = new File(documentsDir, DIR_NAME);

        if (dir.exists() && dir.isDirectory()) {
            File[] files = dir.listFiles((d, name) -> name.endsWith(".txt"));

            if (files != null && files.length > 0) {
                List<String> fileNames = new ArrayList<>();
                for (File file : files) {
                    fileNames.add(file.getName());
                }

                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_list_item_1,
                        fileNames
                );
                lvFiles.setAdapter(adapter);

                // Обработчик клика по файлу в списке
                lvFiles.setOnItemClickListener((parent, view, position, id) -> {
                    String selectedFile = fileNames.get(position);
                    etFileName.setText(selectedFile.replace(".txt", ""));
                    loadQuoteFromFile();
                });
            } else {
                lvFiles.setAdapter(new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_list_item_1,
                        new String[]{"Файлы не найдены"}
                ));
            }
        }
    }

    private void clearFields() {
        etFileName.setText("");
        etQuote.setText("");
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Разрешения получены!", Toast.LENGTH_SHORT).show();
                updateFileList();
            } else {
                Toast.makeText(this, "Разрешения необходимы для работы с файлами",
                        Toast.LENGTH_LONG).show();
            }
        }
    }
}