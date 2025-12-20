package ru.mirea.lyakinda.samostoytelnaya_rbota;

import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.os.Handler;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;

public class MyProgressDialogFragment extends DialogFragment {

    private ProgressDialog progressDialog;
    private Handler handler;
    private Runnable runnable;
    private int progressStatus = 0;

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {

        progressDialog = new ProgressDialog(getActivity());
        progressDialog.setTitle("Загрузка");
        progressDialog.setMessage("Пожалуйста, подождите...");
        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        progressDialog.setMax(100);
        progressDialog.setCancelable(false);


        progressDialog.setButton(DialogInterface.BUTTON_NEGATIVE, "Отмена",
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (handler != null && runnable != null) {
                            handler.removeCallbacks(runnable);
                        }
                        dialog.dismiss();
                    }
                });


        startProgress();

        return progressDialog;
    }

    private void startProgress() {
        handler = new Handler();
        runnable = new Runnable() {
            @Override
            public void run() {
                if (progressStatus < 100) {
                    progressStatus += 2;
                    progressDialog.setProgress(progressStatus);
                    handler.postDelayed(this, 100); // Обновляем каждые 100 мс
                } else {
                    progressDialog.dismiss();
                    if (getActivity() instanceof MainActivity) {
                        ((MainActivity) getActivity()).onProgressComplete();
                    }
                }
            }
        };

        handler.postDelayed(runnable, 100);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        // Очищаем ресурсы
        if (handler != null && runnable != null) {
            handler.removeCallbacks(runnable);
        }
    }
}
