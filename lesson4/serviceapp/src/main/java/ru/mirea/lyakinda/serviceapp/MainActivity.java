package ru.mirea.lyakinda.serviceapp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import ru.mirea.lyakinda.serviceapp.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private static final int PERMISSION_REQUEST_CODE = 200;
    private static final String TAG = "ServiceApp";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Проверка и запрос разрешений
        checkPermissions();

        // Обработчики кнопок
        binding.buttonPlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startMusicService();
            }
        });

        binding.buttonStop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopMusicService();
            }
        });

        // Обновляем статус
        updateStatus("Приложение запущено");
    }

    private void checkPermissions() {
        // Проверяем разрешение на уведомления (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {

                updateLog("Запрашиваем разрешение на уведомления");
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        PERMISSION_REQUEST_CODE);
            } else {
                updateLog("Разрешение на уведомления уже получено");
            }
        }

        // Проверяем разрешение на foreground service
        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.FOREGROUND_SERVICE) != PackageManager.PERMISSION_GRANTED) {

            updateLog("Запрашиваем разрешение на foreground service");
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.FOREGROUND_SERVICE},
                    PERMISSION_REQUEST_CODE);
        } else {
            updateLog("Разрешение на foreground service уже получено");
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                updateLog("Разрешения получены");
                Toast.makeText(this, "Разрешения получены", Toast.LENGTH_SHORT).show();
            } else {
                updateLog("Разрешения не получены");
                Toast.makeText(this, "Без разрешений сервис может работать некорректно",
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    private void startMusicService() {
        updateStatus("Запуск сервиса...");
        updateLog("Нажата кнопка Play");

        Intent serviceIntent = new Intent(this, PlayerService.class);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Для Android 8.0+ используем startForegroundService
            ContextCompat.startForegroundService(this, serviceIntent);
            updateLog("Используется startForegroundService (API 26+)");
        } else {
            // Для старых версий
            startService(serviceIntent);
            updateLog("Используется startService");
        }

        Toast.makeText(this, "Воспроизведение начато", Toast.LENGTH_SHORT).show();
        updateStatus("Воспроизведение...");
    }

    private void stopMusicService() {
        updateStatus("Остановка сервиса...");
        updateLog("Нажата кнопка Stop");

        Intent serviceIntent = new Intent(this, PlayerService.class);
        stopService(serviceIntent);

        Toast.makeText(this, "Воспроизведение остановлено", Toast.LENGTH_SHORT).show();
        updateStatus("Сервис остановлен");
    }

    private void updateStatus(String message) {
        binding.textViewStatus.setText("Статус: " + message);
        Log.d(TAG, "Status: " + message);
    }

    private void updateLog(String message) {
        String currentLog = binding.textViewLog.getText().toString();
        binding.textViewLog.setText(currentLog + "\n" + message);
        Log.d(TAG, "Log: " + message);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Останавливаем сервис при закрытии приложения
        stopMusicService();
    }
}