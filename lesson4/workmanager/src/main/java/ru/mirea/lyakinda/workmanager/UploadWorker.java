package ru.mirea.lyakinda.workmanager;



import android.content.Context;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import java.util.concurrent.TimeUnit;

public class UploadWorker extends Worker {
    private static final String TAG = "UploadWorker";

    public UploadWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        // Получаем входные данные
        String inputData = getInputData().getString("KEY_DATA");
        int taskNumber = getInputData().getInt("TASK_NUMBER", 0);

        logMessage("Задача " + taskNumber + " начата. Данные: " + inputData);
        logMessage("Требования: " + getRequirementsInfo());

        try {
            // Имитация работы (10 секунд)
            TimeUnit.SECONDS.sleep(10);

            // Создаем выходные данные
            Data outputData = new Data.Builder()
                    .putString("RESULT", "Задача " + taskNumber + " выполнена успешно!")
                    .putLong("TIMESTAMP", System.currentTimeMillis())
                    .build();

            logMessage("Задача " + taskNumber + " завершена успешно");
            return Result.success(outputData);

        } catch (InterruptedException e) {
            logMessage("Задача " + taskNumber + " прервана");
            return Result.failure();
        } catch (Exception e) {
            logMessage("Ошибка в задаче " + taskNumber + ": " + e.getMessage());
            return Result.failure();
        }
    }

    private String getRequirementsInfo() {
        StringBuilder info = new StringBuilder();

        // Проверяем требования (пример)
        info.append("WiFi: ").append(isWiFiConnected() ? "да" : "нет").append(", ");
        info.append("Зарядка: ").append(isCharging() ? "да" : "нет").append(", ");
        info.append("Батарея: ").append(getBatteryLevel()).append("%");

        return info.toString();
    }

    private boolean isWiFiConnected() {
        // В реальном приложении здесь проверка подключения
        return true;
    }

    private boolean isCharging() {
        // В реальном приложении здесь проверка зарядки
        return false;
    }

    private int getBatteryLevel() {
        // В реальном приложении здесь получение уровня батареи
        return 75;
    }

    private void logMessage(String message) {
        Log.d(TAG, message);

        // Можно отправить сообщение в активность через LiveData или Broadcast
        // Но для простоты используем только Log
    }
}