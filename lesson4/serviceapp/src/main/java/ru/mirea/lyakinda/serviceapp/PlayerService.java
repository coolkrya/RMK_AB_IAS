package ru.mirea.lyakinda.serviceapp;


import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.IBinder;
import android.util.Log;
import androidx.core.app.NotificationCompat;

public class PlayerService extends Service {
    private MediaPlayer mediaPlayer;
    public static final String CHANNEL_ID = "ForegroundServiceChannel";

    @Override
    public IBinder onBind(Intent intent) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d("PlayerService", "onCreate");

        // Создание канала уведомлений (Android 8.0+)
        createNotificationChannel();

        // Создание уведомления
        Notification notification = createNotification();

        // Запуск сервиса в foreground с уведомлением
        startForeground(1, notification);

        // Инициализация MediaPlayer
        mediaPlayer = MediaPlayer.create(this, R.raw.music);
        mediaPlayer.setLooping(false); // Не зацикливать воспроизведение

        Log.d("PlayerService", "MediaPlayer создан");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d("PlayerService", "onStartCommand");

        if (mediaPlayer != null && !mediaPlayer.isPlaying()) {
            mediaPlayer.start();
            Log.d("PlayerService", "Воспроизведение начато");

            // Слушатель окончания воспроизведения
            mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer mp) {
                    Log.d("PlayerService", "Воспроизведение завершено");
                    stopForeground(true); // Убираем уведомление
                    stopSelf(); // Останавливаем сервис
                }
            });
        }

        return START_STICKY; // Поведение при перезапуске
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d("PlayerService", "onDestroy");

        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }
            mediaPlayer.release();
            mediaPlayer = null;
        }

        stopForeground(true);
        Log.d("PlayerService", "Ресурсы освобождены");
    }

    private void createNotificationChannel() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            NotificationChannel serviceChannel = new NotificationChannel(
                    CHANNEL_ID,
                    "MIREA Player Channel",
                    NotificationManager.IMPORTANCE_DEFAULT
            );

            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(serviceChannel);
            }
        }
    }

    private Notification createNotification() {
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Музыкальный плеер")
                .setContentText("Воспроизводится: Мой трек - music.pm3")
                .setSmallIcon(R.mipmap.ic_launcher)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build();
    }
}