package ru.mirea.lyakinda.favoritebook;


import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ShareActivity extends AppCompatActivity {

    private TextView textViewBookDev;
    private TextView textViewQuoteDev;
    private EditText editTextBook;
    private EditText editTextQuote;
    private Button btnSendData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_share);


        textViewBookDev = findViewById(R.id.textViewBookDev);
        textViewQuoteDev = findViewById(R.id.textViewQuoteDev);
        editTextBook = findViewById(R.id.editTextBook);
        editTextQuote = findViewById(R.id.editTextQuote);
        btnSendData = findViewById(R.id.btnSendData);


        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            String bookName = extras.getString(MainActivity.BOOK_NAME_KEY);
            String quotesName = extras.getString(MainActivity.QUOTES_KEY);

            if (bookName != null && quotesName != null) {
                textViewBookDev.setText(bookName);
                textViewQuoteDev.setText(quotesName);
            }
        }


        btnSendData.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendDataBack();
            }
        });
    }

    private void sendDataBack() {
        String userBook = editTextBook.getText().toString().trim();
        String userQuote = editTextQuote.getText().toString().trim();

        if (userBook.isEmpty()) {
            editTextBook.setError("Введите название книги");
            return;
        }


        String message = userBook;
        if (!userQuote.isEmpty()) {
            message += "\nЦитата: " + userQuote;
        }


        Intent data = new Intent();
        data.putExtra(MainActivity.USER_MESSAGE, message);


        setResult(Activity.RESULT_OK, data);
        finish();
    }
}