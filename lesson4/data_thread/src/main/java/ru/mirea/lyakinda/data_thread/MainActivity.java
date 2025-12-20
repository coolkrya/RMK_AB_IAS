package ru.mirea.lyakinda.data_thread;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import java.util.concurrent.TimeUnit;

import ru.mirea.lyakinda.data_thread.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private TextView tvInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        tvInfo = binding.tvInfo;

        
        String description = "Методы:\n" +
                "1. runOnUiThread(Runnable) - выполняется немедленно в UI потоке\n" +
                "2. post(Runnable) - добавляет в очередь UI потока\n" +
                "3. postDelayed(Runnable, delay) - выполнится с задержкой\n\n" +
                "Последовательность запуска будет видна ниже:\n";
        tvInfo.setText(description);

        binding.buttonStart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startThreads();
            }
        });
    }

    private void startThreads() {
        
        final Runnable runn1 = new Runnable() {
            public void run() {
                String text = tvInfo.getText() + "\nrunn1 выполнен (runOnUiThread)";
                tvInfo.setText(text);
                Log.d("ThreadUI", "runn1 выполнен");
            }
        };

        final Runnable runn2 = new Runnable() {
            public void run() {
                String text = tvInfo.getText() + "\nrunn2 выполнен (post)";
                tvInfo.setText(text);
                Log.d("ThreadUI", "runn2 выполнен");
            }
        };

        final Runnable runn3 = new Runnable() {
            public void run() {
                String text = tvInfo.getText() + "\nrunn3 выполнен (postDelayed 2s)";
                tvInfo.setText(text);
                Log.d("ThreadUI", "runn3 выполнен");
            }
        };

        
        Thread t = new Thread(new Runnable() {
            public void run() {
                try {
                    
                    TimeUnit.SECONDS.sleep(2);

                    
                    runOnUiThread(runn1);

                    
                    TimeUnit.SECONDS.sleep(1);

                    
                    tvInfo.postDelayed(runn3, 2000);

                    
                    tvInfo.post(runn2);

                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });
        t.start();

        tvInfo.setText(tvInfo.getText() + "\n\n--- Запущен фоновый поток ---");
    }
}