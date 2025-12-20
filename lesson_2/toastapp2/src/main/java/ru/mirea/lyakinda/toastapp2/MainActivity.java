package ru.mirea.lyakinda.toastapp2;



import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    private EditText editText;
    private final String STUDENT_NUMBER = "16";
    private final String GROUP_NUMBER = "BISO-01-21";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        editText = findViewById(R.id.editText);
    }

    public void onClickShowToast(View view) {
        String text = editText.getText().toString();
        int charCount = text.length();

        // Формируем сообщение
        String message = "СТУДЕНТ № " + STUDENT_NUMBER +
                " ГРУППА " + GROUP_NUMBER +
                " Количество символов - " + charCount;

        // Создаём и показываем Toast
        Toast toast = Toast.makeText(getApplicationContext(),
                message,
                Toast.LENGTH_SHORT);
        toast.show();
    }
}