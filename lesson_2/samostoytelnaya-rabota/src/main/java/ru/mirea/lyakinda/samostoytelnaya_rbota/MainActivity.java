package ru.mirea.lyakinda.samostoytelnaya_rbota;



import android.os.Bundle;

import android.widget.Toast;


import androidx.appcompat.app.AppCompatActivity;

import android.view.View;
import android.widget.TextView;



public class MainActivity extends AppCompatActivity {

    private TextView tvResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvResult = findViewById(R.id.tvResult);
    }



    public void onClickShowTimeDialog(View view) {
        MyTimeDialogFragment timeDialog = new MyTimeDialogFragment();
        timeDialog.show(getSupportFragmentManager(), "timePicker");
    }

    public void onClickShowDateDialog(View view) {
        MyDateDialogFragment dateDialog = new MyDateDialogFragment();
        dateDialog.show(getSupportFragmentManager(), "datePicker");
    }

    public void onClickShowProgressDialog(View view) {
        MyProgressDialogFragment progressDialog = new MyProgressDialogFragment();
        progressDialog.show(getSupportFragmentManager(), "progressDialog");
    }



    public void onTimeResult(String time) {
        tvResult.setText("Выбранное время: " + time);
    }

    public void onDateResult(String date) {
        tvResult.setText("Выбранная дата: " + date);
    }

    public void onProgressComplete() {
        Toast.makeText(this, "Загрузка завершена!", Toast.LENGTH_SHORT).show();
        tvResult.setText("Прогресс: 100% завершено");
    }
}