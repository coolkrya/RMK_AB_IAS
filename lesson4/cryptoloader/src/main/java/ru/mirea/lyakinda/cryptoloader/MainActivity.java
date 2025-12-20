package ru.mirea.lyakinda.cryptoloader;


import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.loader.app.LoaderManager;
import androidx.loader.content.Loader;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;
import javax.crypto.SecretKey;
import com.google.android.material.snackbar.Snackbar;

import ru.mirea.lyakinda.cryptoloader.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity implements
        LoaderManager.LoaderCallbacks<String> {

    private ActivityMainBinding binding;
    public final String TAG = this.getClass().getSimpleName();
    private final int LoaderID = 1234;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onClickButton(v);
            }
        });
    }

    public void onClickButton(View view) {
        String phrase = binding.editText.getText().toString();
        if (phrase.isEmpty()) {
            Toast.makeText(this, "Введите фразу для шифрования", Toast.LENGTH_SHORT).show();
            return;
        }

        // Генерация ключа и шифрование
        SecretKey secretKey = AESUtils.generateKey();
        byte[] encryptedText = AESUtils.encryptMsg(phrase, secretKey);

        // Отправка данных в Loader через Bundle
        Bundle bundle = new Bundle();
        bundle.putByteArray(MyLoader.ARG_WORD, encryptedText);
        bundle.putByteArray(MyLoader.ARG_KEY, secretKey.getEncoded());

        LoaderManager.getInstance(this).initLoader(LoaderID, bundle, this);

        Toast.makeText(this, "Загрузчик запущен (5 сек)", Toast.LENGTH_SHORT).show();
    }

    @NonNull
    @Override
    public Loader<String> onCreateLoader(int i, @Nullable Bundle bundle) {
        if (i == LoaderID) {
            Toast.makeText(this, "onCreateLoader: " + i, Toast.LENGTH_SHORT).show();
            return new MyLoader(this, bundle);
        }
        throw new IllegalArgumentException("Invalid loader id");
    }

    @Override
    public void onLoadFinished(@NonNull Loader<String> loader, String s) {
        if (loader.getId() == LoaderID) {
            Log.d(TAG, "onLoadFinished: " + s);

            // Показываем результат через Snackbar
            Snackbar.make(binding.getRoot(),
                    "Дешифрованная фраза: " + s,
                    Snackbar.LENGTH_LONG).show();

            // Или через Toast
            Toast.makeText(this, "Результат: " + s, Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onLoaderReset(@NonNull Loader<String> loader) {
        Log.d(TAG, "onLoaderReset");
    }
}