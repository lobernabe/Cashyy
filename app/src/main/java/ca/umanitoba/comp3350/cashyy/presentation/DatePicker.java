package ca.umanitoba.comp3350.cashyy.presentation;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.widget.EditText;

import java.time.LocalDate;

public class DatePicker {
    /**
     * Opens the date picker and fills in the selected date.
     */
    public static void setUpDatePicker(Activity activity, EditText dateInput) {
        dateInput.setOnClickListener(view -> {
            LocalDate today = LocalDate.now();
            // DatePicker months start at zero; LocalDate months start at one.
            DatePickerDialog dialog = new DatePickerDialog(activity,
                    (picker, year, month, day) -> dateInput.setText(
                            LocalDate.of(year, month + 1, day).toString()),
                    today.getYear(), today.getMonthValue() - 1, today.getDayOfMonth());
            dialog.show();
        });
    }
}
