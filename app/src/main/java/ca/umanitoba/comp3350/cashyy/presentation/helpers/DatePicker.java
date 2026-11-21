package ca.umanitoba.comp3350.cashyy.presentation.helpers;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.widget.EditText;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class DatePicker {
    /** Opens the date picker and fills in the selected date. */
    public static void setUpDatePicker(Activity activity, EditText dateInput) {
        dateInput.setOnClickListener(
                view -> {
                    LocalDate initial;
                    try {
                        initial = LocalDate.parse(dateInput.getText().toString());
                    } catch (DateTimeParseException exception) {
                        initial = LocalDate.now();
                    }
                    // DatePicker months start at zero; LocalDate months start at one.
                    DatePickerDialog dialog =
                            new DatePickerDialog(
                                    activity,
                                    (picker, year, month, day) ->
                                            dateInput.setText(
                                                    LocalDate.of(year, month + 1, day).toString()),
                                    initial.getYear(),
                                    initial.getMonthValue() - 1,
                                    initial.getDayOfMonth());
                    dialog.show();
                });
    }
}
