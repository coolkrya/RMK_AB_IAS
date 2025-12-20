package ru.mirea.lyakinda.samostoytelnaya_rbota;

import android.app.Dialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;

import java.util.Calendar;

public class MyTimeDialogFragment extends DialogFragment
        implements TimePickerDialog.OnTimeSetListener {

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {

        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);


        return new TimePickerDialog(getActivity(), this, hour, minute, true);
    }

    @Override
    public void onTimeSet(TimePicker view, int hourOfDay, int minute) {

        String time = String.format("%02d:%02d", hourOfDay, minute);


        Toast.makeText(getActivity(),
                "Вы выбрали время: " + time,
                Toast.LENGTH_SHORT).show();


        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).onTimeResult(time);
        }
    }
}
