package ru.mirea.lyakinda.lesson6;



import androidx.appcompat.app.AppCompatActivity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    private EditText etGroup, etNumber, etMovie;
    private Button btnSave;
    private SharedPreferences sharedPref;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        etGroup = findViewById(R.id.etGroup);
        etNumber = findViewById(R.id.etNumber);
        etMovie = findViewById(R.id.etMovie);
        btnSave = findViewById(R.id.btnSave);


        sharedPref = getSharedPreferences("mirea_settings", Context.MODE_PRIVATE);


        loadSavedData();


        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveData();
            }
        });
    }

    private void saveData() {

        String group = etGroup.getText().toString();
        String numberStr = etNumber.getText().toString();
        String movie = etMovie.getText().toString();


        if (group.isEmpty() || numberStr.isEmpty() || movie.isEmpty()) {
            Toast.makeText(this, "Заполните все поля!", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int number = Integer.parseInt(numberStr);

            SharedPreferences.Editor editor = sharedPref.edit();
            editor.putString("GROUP", group);
            editor.putInt("NUMBER", number);
            editor.putString("MOVIE", movie);
            editor.apply();

            Toast.makeText(this, "Данные сохранены!", Toast.LENGTH_SHORT).show();

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Номер должен быть числом!", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadSavedData() {

        String group = sharedPref.getString("GROUP", "");
        int number = sharedPref.getInt("NUMBER", 0);
        String movie = sharedPref.getString("MOVIE", "");


        etGroup.setText(group);
        etNumber.setText(number > 0 ? String.valueOf(number) : "");
        etMovie.setText(movie);
    }
}