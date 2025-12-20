package ru.mirea.lyakinda.sharer;


import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnShare = findViewById(R.id.btnShare);
        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareText();
            }
        });
    }

    private void shareText() {
        // Создаем Intent с действием SEND
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain"); // Устанавливаем MIME-тип

        // Добавляем текст для отправки
        String shareText = "MIREA - Российский технологический университет";
        intent.putExtra(Intent.EXTRA_TEXT, shareText);

        // Добавляем тему (опционально, для email)
        intent.putExtra(Intent.EXTRA_SUBJECT, "Информация о MIREA");

        // Создаем диалог выбора приложения
        Intent chooser = Intent.createChooser(intent, "Выбор за вами!");

        // Запускаем диалог
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(chooser);
        }
    }
}