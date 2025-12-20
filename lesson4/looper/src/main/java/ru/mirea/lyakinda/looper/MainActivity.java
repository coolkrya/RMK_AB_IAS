package ru.mirea.lyakinda.looper;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import android.view.View;

import ru.mirea.lyakinda.looper.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private MyLooper myLooper;
    private Handler mainThreadHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Создание обработчика для главного потока (1)
        mainThreadHandler = new Handler(Looper.getMainLooper()) {
            @Override
            public void handleMessage(Message msg) {
                String result = msg.getData().getString("result");
                binding.textViewResult.setText("Результат:\n" + result);
                Log.d("MainActivity", "Получен результат: " + result);
            }
        };

        // Создание и запуск потока с Looper (2)
        myLooper = new MyLooper(mainThreadHandler);
        myLooper.start();

        binding.buttonSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendMessageToLooper();
            }
        });
    }

    private void sendMessageToLooper() {
        String age = binding.editTextAge.getText().toString();
        String job = binding.editTextJob.getText().toString();

        if (age.isEmpty() || job.isEmpty()) {
            binding.textViewResult.setText("Введите возраст и работу");
            return;
        }

        // Формируем данные для отправки
        String data = age + "|" + job;

        // Проверяем, готов ли handler в MyLooper
        if (myLooper.mHandler == null) {
            binding.textViewResult.setText("Looper еще не готов. Подождите...");
            return;
        }

        // Создаем и отправляем сообщение (как в файле стр. 22)
        Message msg = Message.obtain();
        Bundle bundle = new Bundle();
        bundle.putString("KEY", data);
        msg.setData(bundle);

        myLooper.mHandler.sendMessage(msg);

        binding.textViewResult.setText("Сообщение отправлено в поток...");
        Log.d("MainActivity", "Отправлено: " + data);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Останавливаем Looper при уничтожении Activity
        if (myLooper != null && myLooper.mHandler != null) {
            myLooper.mHandler.getLooper().quit();
        }
    }
}