package ru.mirea.lyakinda.workmanager;

import androidx.appcompat.app.AppCompatActivity;
import androidx.work.Constraints;
import androidx.work.Data;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Calendar;
import java.util.concurrent.TimeUnit;

import ru.mirea.lyakinda.workmanager.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private static final String TAG = "WorkManagerApp";
    private static int taskCounter = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Обновляем статус устройства
        updateDeviceStatus();

        // Обработчики кнопок
        binding.buttonOneTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startOneTimeWork();
            }
        });

        binding.buttonPeriodic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startPeriodicWork();
            }
        });

        binding.buttonCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cancelAllWork();
            }
        });

        logMessage("Приложение запущено");
    }

    private void updateDeviceStatus() {
        String status = "Требования для выполнения задач:\n" +
                "• Подключение к WiFi\n" +
                "• Устройство на зарядке\n" +
                "• Достаточный заряд батареи\n\n" +
                "Задачи будут выполняться только при выполнении условий";

        binding.textViewStatus.setText(status);
    }

    private void startOneTimeWork() {
        logMessage("Запуск разовой задачи #" + taskCounter);

        // Создаем ограничения (как в задании)
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.UNMETERED)  // WiFi, не мобильный интернет
                .setRequiresCharging(true)                     // Только при зарядке
                .setRequiresBatteryNotLow(true)                // Батарея не на низком уровне
                .build();

        // Подготавливаем входные данные
        Data inputData = new Data.Builder()
                .putString("KEY_DATA", "Студент MIREA")
                .putInt("TASK_NUMBER", taskCounter)
                .build();

        // Создаем запрос на выполнение задачи
        OneTimeWorkRequest uploadWorkRequest =
                new OneTimeWorkRequest.Builder(UploadWorker.class)
                        .setConstraints(constraints)
                        .setInputData(inputData)
                        .build();

        // Запускаем задачу
        WorkManager.getInstance(this).enqueue(uploadWorkRequest);

        // Следим за статусом задачи
        WorkManager.getInstance(this)
                .getWorkInfoByIdLiveData(uploadWorkRequest.getId())
                .observe(this, workInfo -> {
                    if (workInfo != null) {
                        String status = workInfo.getState().name();
                        logMessage("Статус задачи #" + taskCounter + ": " + status);

                        if (workInfo.getState().isFinished()) {
                            Data outputData = workInfo.getOutputData();
                            String result = outputData.getString("RESULT");
                            if (result != null) {
                                logMessage("Результат: " + result);
                            }
                        }
                    }
                });

        // Также запускаем задачу с уведомлением (без ограничений)
        startNotificationWorker();

        taskCounter++;
        Toast.makeText(this, "Разовая задача запущена", Toast.LENGTH_SHORT).show();
    }

    private void startPeriodicWork() {
        logMessage("Запуск периодической задачи (каждые 15 минут)");

        // Ограничения помягче для периодической задачи
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)  // Любое подключение
                .setRequiresBatteryNotLow(true)
                .build();

        // Периодическая задача (минимум 15 минут)
        PeriodicWorkRequest periodicWorkRequest =
                new PeriodicWorkRequest.Builder(UploadWorker.class,
                        15, TimeUnit.MINUTES)  // Интервал
                        .setConstraints(constraints)
                        .build();

        WorkManager.getInstance(this).enqueue(periodicWorkRequest);

        Toast.makeText(this,
                "Периодическая задача запущена (каждые 15 мин)",
                Toast.LENGTH_LONG).show();

        logMessage("Периодическая задача запланирована");
    }

    private void startNotificationWorker() {
        Data inputData = new Data.Builder()
                .putString("MESSAGE", "Разовая задача #" + taskCounter + " выполнена!")
                .build();

        OneTimeWorkRequest notificationRequest =
                new OneTimeWorkRequest.Builder(NotificationWorker.class)
                        .setInitialDelay(10, TimeUnit.SECONDS)  // Задержка 10 сек
                        .setInputData(inputData)
                        .build();

        WorkManager.getInstance(this).enqueue(notificationRequest);

        logMessage("Задача уведомления запланирована");
    }

    private void cancelAllWork() {
        WorkManager.getInstance(this).cancelAllWork();
        logMessage("Все задачи отменены");
        Toast.makeText(this, "Все задачи отменены", Toast.LENGTH_SHORT).show();
    }

    private void logMessage(String message) {
        Log.d(TAG, message);

        // Обновляем UI
        String currentLog = binding.textViewLog.getText().toString();
        String timestamp = getCurrentTime();
        binding.textViewLog.setText(currentLog + "\n[" + timestamp + "] " + message);

        // Прокручиваем вниз
        binding.textViewLog.post(() -> {
            int scrollAmount = binding.textViewLog.getLayout()
                    .getLineTop(binding.textViewLog.getLineCount()) -
                    binding.textViewLog.getHeight();
            if (scrollAmount > 0) {
                binding.textViewLog.scrollTo(0, scrollAmount);
            } else {
                binding.textViewLog.scrollTo(0, 0);
            }
        });
    }

    private String getCurrentTime() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);
        int second = calendar.get(Calendar.SECOND);
        return String.format("%02d:%02d:%02d", hour, minute, second);
    }
}