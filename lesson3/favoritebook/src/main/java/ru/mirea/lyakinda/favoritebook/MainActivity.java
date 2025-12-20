package ru.mirea.lyakinda.favoritebook;


import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private ActivityResultLauncher<Intent> activityResultLauncher;
    static final String BOOK_NAME_KEY = "book_name";
    static final String QUOTES_KEY = "quotes_name";
    static final String USER_MESSAGE = "MESSAGE";

    private TextView textViewDeveloperBook;
    private TextView textViewUserBook;
    private Button btnOpenInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        textViewDeveloperBook = findViewById(R.id.textViewDeveloperBook);
        textViewUserBook = findViewById(R.id.textViewUserBook);
        btnOpenInput = findViewById(R.id.btnOpenInput);


        textViewDeveloperBook.setText("Любимая книга разработчика: Мастер и Маргарита\nЦитата: 'Рукописи не горят'");


        ActivityResultCallback<ActivityResult> callback = new ActivityResultCallback<ActivityResult>() {
            @Override
            public void onActivityResult(ActivityResult result) {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    Intent data = result.getData();
                    if (data != null) {
                        String userMessage = data.getStringExtra(USER_MESSAGE);
                        if (userMessage != null && !userMessage.isEmpty()) {
                            textViewUserBook.setText("Название Вашей любимой книги: " + userMessage);
                        }
                    }
                }
            }
        };

        activityResultLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                callback);


        btnOpenInput.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getInfoAboutBook();
            }
        });
    }

    public void getInfoAboutBook() {
        Intent intent = new Intent(this, ShareActivity.class);

        intent.putExtra(BOOK_NAME_KEY, "Мастер и Маргарита");
        intent.putExtra(QUOTES_KEY, "Рукописи не горят");
        activityResultLauncher.launch(intent);
    }
}