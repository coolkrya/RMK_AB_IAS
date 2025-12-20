package ru.mirea.lyakinda.audiorecord;


import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.pm.PackageManager;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "AudioRecordApp";
    private static final String FILE_EXTENSION = ".mp3";

    private Button recordButton;
    private Button playButton;
    private TextView statusTextView;
    private TextView fileInfoTextView;

    private MediaRecorder mediaRecorder = null;
    private MediaPlayer mediaPlayer = null;

    private boolean isRecording = false;
    private boolean isPlaying = false;
    private boolean hasRecording = false;
    private boolean isWork = false;

    private String audioFilePath = null;

    private ActivityResultLauncher<String[]> permissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Инициализация UI элементов
        recordButton = findViewById(R.id.recordButton);
        playButton = findViewById(R.id.playButton);
        statusTextView = findViewById(R.id.statusTextView);
        fileInfoTextView = findViewById(R.id.fileInfoTextView);

        // Инициализация лаунчера разрешений
        initPermissionLauncher();

        // Проверка разрешений
        checkPermissions();

        // Обработчики нажатий кнопок
        recordButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isWork) {
                    toggleRecording();
                } else {
                    Toast.makeText(MainActivity.this,
                            "Нужно предоставить разрешения", Toast.LENGTH_SHORT).show();
                    checkPermissions();
                }
            }
        });

        playButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                togglePlayback();
            }
        });
    }

    private void initPermissionLauncher() {
        permissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(),
                permissions -> {
                    boolean recordAudioGranted = permissions.getOrDefault(
                            Manifest.permission.RECORD_AUDIO, false);
                    boolean mediaGranted = false;

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        mediaGranted = permissions.getOrDefault(
                                Manifest.permission.READ_MEDIA_AUDIO, true);
                    } else {
                        // Для старых версий считаем, что разрешение есть
                        mediaGranted = true;
                    }

                    Log.d(TAG, "Результат разрешений: RECORD_AUDIO=" + recordAudioGranted +
                            ", MEDIA_AUDIO=" + mediaGranted);

                    if (recordAudioGranted && mediaGranted) {
                        isWork = true;
                        statusTextView.setText("Разрешения получены");
                        Toast.makeText(this, "Разрешения предоставлены!", Toast.LENGTH_SHORT).show();
                    } else {
                        isWork = false;
                        statusTextView.setText("Разрешения не предоставлены");
                        Toast.makeText(this,
                                "Нужны разрешения для записи аудио", Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void checkPermissions() {
        String[] permissions;

        // Определяем нужные разрешения в зависимости от версии Android
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                // Android 14+
                permissions = new String[] {
                        Manifest.permission.RECORD_AUDIO,
                        Manifest.permission.READ_MEDIA_AUDIO
                };
            } else {
                // Android 13
                permissions = new String[] {
                        Manifest.permission.RECORD_AUDIO,
                        Manifest.permission.READ_MEDIA_AUDIO
                };
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Android 11-12
            permissions = new String[] {
                    Manifest.permission.RECORD_AUDIO,
                    Manifest.permission.MANAGE_EXTERNAL_STORAGE
            };
        } else {
            // Android 10 и ниже
            permissions = new String[] {
                    Manifest.permission.RECORD_AUDIO,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
            };
        }

        // Проверяем, все ли разрешения уже предоставлены
        boolean allGranted = true;
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(this, permission)
                    != PackageManager.PERMISSION_GRANTED) {
                allGranted = false;
                break;
            }
        }

        if (allGranted) {
            isWork = true;
            statusTextView.setText("Готов к записи");
            Log.d(TAG, "Все разрешения уже предоставлены");
        } else {
            // Запрашиваем разрешения
            permissionLauncher.launch(permissions);
        }
    }

    private void toggleRecording() {
        if (!isRecording) {
            startRecording();
        } else {
            stopRecording();
        }
    }

    private void startRecording() {
        try {
            // Создаем файл для записи
            audioFilePath = createAudioFile();

            // Настраиваем MediaRecorder
            mediaRecorder = new MediaRecorder();
            mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            mediaRecorder.setAudioEncodingBitRate(128000);
            mediaRecorder.setAudioSamplingRate(44100);
            mediaRecorder.setOutputFile(audioFilePath);

            mediaRecorder.prepare();
            mediaRecorder.start();

            isRecording = true;
            hasRecording = true;

            // Обновляем UI
            recordButton.setText("Остановить запись");
            playButton.setEnabled(false);
            statusTextView.setText("Идет запись...");
            fileInfoTextView.setText("Записывается: " + new File(audioFilePath).getName());

            Toast.makeText(this, "Запись начата", Toast.LENGTH_SHORT).show();
            Log.d(TAG, "Запись начата: " + audioFilePath);

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Ошибка начала записи: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
            Log.e(TAG, "Ошибка начала записи", e);
        }
    }

    private void stopRecording() {
        if (mediaRecorder != null) {
            try {
                mediaRecorder.stop();
                mediaRecorder.release();
                mediaRecorder = null;

                isRecording = false;

                // Обновляем UI
                recordButton.setText("Начать запись");
                playButton.setEnabled(true);
                statusTextView.setText("Запись завершена");

                // Показываем информацию о файле
                File audioFile = new File(audioFilePath);
                String fileInfo = String.format("Файл: %s (%.2f МБ)",
                        audioFile.getName(),
                        audioFile.length() / (1024.0 * 1024.0));
                fileInfoTextView.setText(fileInfo);

                Toast.makeText(this, "Запись сохранена", Toast.LENGTH_SHORT).show();
                Log.d(TAG, "Запись сохранена: " + audioFilePath);

            } catch (RuntimeException e) {
                e.printStackTrace();
                Toast.makeText(this, "Ошибка остановки записи", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Ошибка остановки записи", e);
            }
        }
    }

    private void togglePlayback() {
        if (!isPlaying) {
            startPlayback();
        } else {
            stopPlayback();
        }
    }

    private void startPlayback() {
        if (audioFilePath != null && new File(audioFilePath).exists()) {
            try {
                mediaPlayer = new MediaPlayer();
                mediaPlayer.setDataSource(audioFilePath);
                mediaPlayer.prepare();
                mediaPlayer.start();

                isPlaying = true;

                // Обновляем UI
                playButton.setText("Остановить воспроизведение");
                recordButton.setEnabled(false);
                statusTextView.setText("Воспроизведение...");

                // Обработчик завершения воспроизведения
                mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                    @Override
                    public void onCompletion(MediaPlayer mp) {
                        stopPlayback();
                    }
                });

                Log.d(TAG, "Воспроизведение начато: " + audioFilePath);

            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Ошибка воспроизведения", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Ошибка воспроизведения", e);
            }
        } else {
            Toast.makeText(this, "Файл не найден", Toast.LENGTH_SHORT).show();
        }
    }

    private void stopPlayback() {
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }
            mediaPlayer.release();
            mediaPlayer = null;
        }

        isPlaying = false;

        // Обновляем UI
        playButton.setText("Воспроизвести");
        recordButton.setEnabled(true);
        statusTextView.setText("Готов к записи");

        Log.d(TAG, "Воспроизведение остановлено");
    }

    private String createAudioFile() {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                .format(new Date());
        String fileName = "AUDIO_" + timeStamp + FILE_EXTENSION;

        File storageDir;

        // В зависимости от версии Android выбираем директорию
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Для Android 10+ используем специальную директорию
            storageDir = getExternalFilesDir(Environment.DIRECTORY_MUSIC);
        } else {
            // Для старых версий
            storageDir = Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_MUSIC);
        }

        // Создаем директорию, если ее нет
        if (storageDir != null && !storageDir.exists()) {
            storageDir.mkdirs();
        }

        if (storageDir != null) {
            return new File(storageDir, fileName).getAbsolutePath();
        } else {
            // Fallback на внутреннее хранилище
            return new File(getFilesDir(), fileName).getAbsolutePath();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();

        // Останавливаем запись и воспроизведение при закрытии приложения
        if (isRecording) {
            stopRecording();
        }

        if (isPlaying) {
            stopPlayback();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        // Освобождаем ресурсы
        if (mediaRecorder != null) {
            mediaRecorder.release();
            mediaRecorder = null;
        }

        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}