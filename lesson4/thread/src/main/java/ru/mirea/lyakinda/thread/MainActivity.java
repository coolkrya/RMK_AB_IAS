package ru.mirea.lyakinda.thread;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import ru.mirea.lyakinda.thread.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private int counter = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 1. Работа с главным потоком (как в файле)
        Thread mainThread = Thread.currentThread();
        String initialThreadName = mainThread.getName();
        binding.textViewThreadInfo.setText("Имя главного потока: " + initialThreadName);

        // Изменяем имя главного потока
        mainThread.setName("MIREA_MAIN_THREAD");
        binding.textViewThreadInfo.append("\nНовое имя: " + mainThread.getName());

        // Получаем информацию о группе потоков
        Log.d("ThreadInfo", "Group: " + mainThread.getThreadGroup());

        // Приоритет потока
        binding.textViewThreadInfo.append("\nПриоритет: " + mainThread.getPriority());

        // 2. Обработка нажатия кнопки расчета
        binding.buttonCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateAverageInBackground();
            }
        });

        // 3. Кнопка для демонстрации блокировки UI (как в файле)
        binding.buttonCalculate.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                simulateLongOperationInMainThread();
                return true;
            }
        });
    }

    private void calculateAverageInBackground() {
        String totalPairsStr = binding.editTextTotalPairs.getText().toString();
        String studyDaysStr = binding.editTextStudyDays.getText().toString();

        if (totalPairsStr.isEmpty() || studyDaysStr.isEmpty()) {
            Toast.makeText(this, "Введите оба значения", Toast.LENGTH_SHORT).show();
            return;
        }

        final int totalPairs = Integer.parseInt(totalPairsStr);
        final int studyDays = Integer.parseInt(studyDaysStr);

        if (studyDays == 0) {
            Toast.makeText(this, "Количество дней не может быть 0", Toast.LENGTH_SHORT).show();
            return;
        }

        // Создаем фоновый поток как в примере из файла
        new Thread(new Runnable() {
            public void run() {
                int numberThread = counter++;
                String group = "БСБО-XX-XX"; // Замените на вашу группу
                int listNumber = 1; // Ваш номер по списку

                Log.d("ThreadProject", String.format(
                        "Запущен поток № %d студентом группы № %s номер по списку № %d",
                        numberThread, group, listNumber));

                // Имитация долгой операции (как в файле)
                long endTime = System.currentTimeMillis() + 5 * 1000; // 5 секунд
                while (System.currentTimeMillis() < endTime) {
                    synchronized (this) {
                        try {
                            wait(endTime - System.currentTimeMillis());
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                    }
                }

                // Расчет среднего
                final double average = (double) totalPairs / studyDays;

                // Вывод в лог
                Log.d("ThreadProject", "Выполнен поток № " + numberThread);
                Log.d("ThreadProject", String.format(
                        "Результат: %.2f пар в день", average));

                // Обновляем UI в главном потоке
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        binding.textViewResult.setText(
                                String.format("Среднее количество пар в день: %.2f", average));

                        // Добавляем информацию о фоновом потоке
                        binding.textViewThreadInfo.append(
                                "\nРасчет выполнен в фоновом потоке");
                    }
                });
            }
        }).start();
    }

    // Метод для демонстрации блокировки UI (как в файле, стр. 14-15)
    private void simulateLongOperationInMainThread() {
        Toast.makeText(this, "Начата долгая операция в главном потоке...", Toast.LENGTH_SHORT).show();

        // Код из файла (стр. 14)
        long endTime = System.currentTimeMillis() + 5 * 1000; // 5 секунд

        while (System.currentTimeMillis() < endTime) {
            synchronized (this) {
                try {
                    wait(endTime - System.currentTimeMillis());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }

        Toast.makeText(this, "Долгая операция завершена", Toast.LENGTH_SHORT).show();
    }
}