package ru.mirea.lyakinda.looper;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;

public class MyLooper extends Thread {
    public Handler mHandler;
    private Handler mainHandler;

    public MyLooper(Handler mainThreadHandler) {
        mainHandler = mainThreadHandler;
    }

    public void run() {
        Log.d("MyLooper", "run");
        Looper.prepare();

        mHandler = new Handler(Looper.myLooper()) {
            public void handleMessage(Message msg) {
                String data = msg.getData().getString("KEY");
                Log.d("MyLooper", "Получено сообщение: " + data);


                String[] parts = data.split("\\|");
                if (parts.length == 2) {
                    String ageStr = parts[0];
                    String job = parts[1];

                    try {
                        int age = Integer.parseInt(ageStr);


                        try {
                            Thread.sleep(age * 1000);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }

                        String result = String.format(
                                "Возраст: %s лет, Работа: %s\n" +
                                        "Задержка: %d секунд\n" +
                                        "Длина строки работы: %d символов",
                                age, job, age, job.length());


                        Message message = new Message();
                        Bundle bundle = new Bundle();
                        bundle.putString("result", result);
                        message.setData(bundle);
                        mainHandler.sendMessage(message);

                    } catch (NumberFormatException e) {
                        Log.e("MyLooper", "Ошибка парсинга возраста");
                    }
                }
            }
        };

        Looper.loop();
    }
}