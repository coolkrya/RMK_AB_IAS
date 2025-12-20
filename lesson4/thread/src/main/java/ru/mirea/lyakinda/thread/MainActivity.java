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


        Thread mainThread = Thread.currentThread();
        String initialThreadName = mainThread.getName();
        binding.textViewThreadInfo.setText("Имя главного потока: " + initialThreadName);

        mainThread.setName("MIREA_MAIN_THREAD");
        binding.textViewThreadInfo.append("\nНовое имя: " + mainThread.getName());


        Log.d("ThreadInfo", "Group: " + mainThread.getThreadGroup());


        binding.textViewThreadInfo.append("\nПриоритет: " + mainThread.getPriority());


        binding.buttonCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateAverageInBackground();
            }
        });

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


        new Thread(new Runnable() {
            public void run() {
                int numberThread = counter++;
                String group = "БИСО-01-21"; 

                Log.d("ThreadProject", String.format(
                        "Запущен поток № %d студентом группы № %s номер по списку № %d",
                        numberThread, group, listNumber));


                long endTime = System.currentTimeMillis() + 5 * 1000; 
                while (System.currentTimeMillis() < endTime) {
                    synchronized (this) {
                        try {
                            wait(endTime - System.currentTimeMillis());
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                    }
                }

   
                final double average = (double) totalPairs / studyDays;

     
                Log.d("ThreadProject", "Выполнен поток № " + numberThread);
                Log.d("ThreadProject", String.format(
                        "Результат: %.2f пар в день", average));

               
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        binding.textViewResult.setText(
                                String.format("Среднее количество пар в день: %.2f", average));

                        
                        binding.textViewThreadInfo.append(
                                "\nРасчет выполнен в фоновом потоке");
                    }
                });
            }
        }).start();
    }

    
    private void simulateLongOperationInMainThread() {
        Toast.makeText(this, "Начата долгая операция в главном потоке...", Toast.LENGTH_SHORT).show();

    
        long endTime = System.currentTimeMillis() + 5 * 1000;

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