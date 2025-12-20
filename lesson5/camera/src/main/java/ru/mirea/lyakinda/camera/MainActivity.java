package ru.mirea.lyakinda.camera;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "CameraApp";
    private Uri imageUri;
    private ImageView imageView;
    private boolean isWork = false;

    // Новый способ запроса разрешений (для Android 10+)
    private ActivityResultLauncher<String[]> requestPermissionLauncher;
    private ActivityResultLauncher<Intent> cameraLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        imageView = findViewById(R.id.imageView);

        // Инициализация нового лаунчера разрешений
        initPermissionLaunchers();

        // Проверяем разрешения при запуске
        checkPermissions();

        imageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d(TAG, "Нажатие на изображение, isWork = " + isWork);
                if (isWork) {
                    openCamera();
                } else {
                    Toast.makeText(MainActivity.this,
                            "Нужно предоставить разрешения", Toast.LENGTH_SHORT).show();
                    checkPermissions();
                }
            }
        });
    }

    private void initPermissionLaunchers() {
        // Лаунчер для запроса разрешений
        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(),
                permissions -> {
                    boolean cameraGranted = permissions.getOrDefault(
                            Manifest.permission.CAMERA, false);
                    boolean mediaGranted = permissions.getOrDefault(
                            Manifest.permission.READ_MEDIA_IMAGES, false);

                    Log.d(TAG, "Результат разрешений: CAMERA=" + cameraGranted +
                            ", MEDIA=" + mediaGranted);

                    if (cameraGranted && mediaGranted) {
                        isWork = true;
                        Toast.makeText(this, "Разрешения предоставлены!", Toast.LENGTH_SHORT).show();
                        openCamera();
                    } else if (!cameraGranted) {
                        Toast.makeText(this,
                                "Нужно разрешение на камеру для фото", Toast.LENGTH_LONG).show();
                        isWork = false;
                    } else {
                        Toast.makeText(this,
                                "Нужно разрешение на доступ к медиафайлам", Toast.LENGTH_LONG).show();
                        isWork = false;
                    }
                });

        // Лаунчер для камеры
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        if (imageUri != null) {
                            imageView.setImageURI(imageUri);
                            Toast.makeText(this, "Фото сохранено!", Toast.LENGTH_SHORT).show();
                            Log.d(TAG, "Фото отображено: " + imageUri);

                            // После сохранения фото, сканируем его в галерею
                            Intent mediaScanIntent = new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE);
                            mediaScanIntent.setData(imageUri);
                            sendBroadcast(mediaScanIntent);
                        }
                    } else {
                        Toast.makeText(this, "Съемка отменена", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void checkPermissions() {
        // Для Android 14 (SDK 34+) нужны другие разрешения
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ (API 33+)
            checkPermissionsForAndroid13Plus();
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Android 11-12 (API 30-32)
            checkPermissionsForAndroid11Plus();
        } else {
            // Android 10 и ниже
            checkPermissionsForLegacy();
        }
    }

    private void checkPermissionsForAndroid13Plus() {
        String[] permissions;

        // Для Android 14 (SDK 34+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            permissions = new String[] {
                    Manifest.permission.CAMERA,
                    Manifest.permission.READ_MEDIA_IMAGES,
                    Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED  // Для Android 14
            };
        }
        // Для Android 13 (SDK 33)
        else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions = new String[] {
                    Manifest.permission.CAMERA,
                    Manifest.permission.READ_MEDIA_IMAGES
            };
        } else {
            permissions = new String[] {Manifest.permission.CAMERA};
        }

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
            Log.d(TAG, "Все разрешения уже предоставлены (Android 13+)");
        } else {
            // Запрашиваем разрешения
            requestPermissionLauncher.launch(permissions);
        }
    }

    private void checkPermissionsForAndroid11Plus() {
        // Android 11-12: READ_EXTERNAL_STORAGE устарел, используем управление всеми файлами
        if (Environment.isExternalStorageManager()) {
            isWork = true;
            Log.d(TAG, "Доступ ко всем файлам предоставлен");
        } else {
            // Запрос на управление всеми файлами
            Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
            Uri uri = Uri.fromParts("package", getPackageName(), null);
            intent.setData(uri);
            startActivity(intent);

            // Также запрашиваем камеру
            String[] permissions = new String[] {Manifest.permission.CAMERA};
            requestPermissionLauncher.launch(permissions);
        }
    }

    private void checkPermissionsForLegacy() {
        String[] permissions = new String[] {
                Manifest.permission.CAMERA,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
        };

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
            Log.d(TAG, "Все разрешения уже предоставлены (Legacy)");
        } else {
            requestPermissionLauncher.launch(permissions);
        }
    }

    private void openCamera() {
        try {
            Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

            if (cameraIntent.resolveActivity(getPackageManager()) != null) {
                File photoFile = createImageFile();
                if (photoFile != null) {
                    String authorities = getApplicationContext().getPackageName() + ".fileprovider";
                    imageUri = FileProvider.getUriForFile(this, authorities, photoFile);

                    Log.d(TAG, "Файл создан: " + photoFile.getAbsolutePath());
                    Log.d(TAG, "URI создан: " + imageUri);

                    cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, imageUri);
                    cameraIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    cameraIntent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);

                    // Запускаем через новый лаунчер
                    cameraLauncher.launch(cameraIntent);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Ошибка: " + e.getMessage(), Toast.LENGTH_LONG).show();
            Log.e(TAG, "Ошибка создания файла", e);
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                .format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";

        // Для Android 10+ используем MediaStore
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return createImageFileForAndroid10Plus(imageFileName);
        } else {
            return createImageFileLegacy(imageFileName);
        }
    }

    private File createImageFileLegacy(String imageFileName) throws IOException {
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        if (storageDir != null && !storageDir.exists()) {
            storageDir.mkdirs();
        }
        return File.createTempFile(imageFileName, ".jpg", storageDir);
    }

    private File createImageFileForAndroid10Plus(String imageFileName) throws IOException {
        // В Android 10+ файлы сохраняются в специальные директории
        File picturesDir = Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_PICTURES);
        File appDir = new File(picturesDir, "CameraApp");

        if (!appDir.exists()) {
            appDir.mkdirs();
        }

        return File.createTempFile(imageFileName, ".jpg", appDir);
    }
}