package ru.mirea.lyakinda.cryptoloader;

import android.content.Context;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.loader.content.AsyncTaskLoader;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

public class MyLoader extends AsyncTaskLoader<String> {
    public static final String ARG_WORD = "word";
    public static final String ARG_KEY = "key";
    private byte[] encryptedText;
    private byte[] keyBytes;

    public MyLoader(@NonNull Context context, Bundle args) {
        super(context);
        if (args != null) {
            encryptedText = args.getByteArray(ARG_WORD);
            keyBytes = args.getByteArray(ARG_KEY);
        }
    }

    @Override
    protected void onStartLoading() {
        super.onStartLoading();
        forceLoad();
    }

    @Override
    public String loadInBackground() {
        // Имитация долгой операции (как в файле стр. 27)
        SystemClock.sleep(5000);

        // Дешифровка (как в файле стр. 29)
        if (encryptedText != null && keyBytes != null) {
            try {
                SecretKey originalKey = new SecretKeySpec(keyBytes, 0, keyBytes.length, "AES");
                String decrypted = AESUtils.decryptMsg(encryptedText, originalKey);
                Log.d("MyLoader", "Текст дешифрован: " + decrypted);
                return decrypted;
            } catch (Exception e) {
                Log.e("MyLoader", "Ошибка дешифровки", e);
                return "Ошибка дешифровки";
            }
        }
        return "Нет данных для дешифровки";
    }
}