package ca.umanitoba.comp3350.cashyy.presentation;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.business.ManualExpenseService;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidAmountException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidCategoryException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidDateException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidMerchantNameException;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.objects.ExpenseCategory;

public class AddManualExpenseActivity extends AppCompatActivity {

    private ManualExpenseService expenseService;

    // create app activity view/state
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_manual_expense);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        expenseService = new ManualExpenseService();

        setUpCategorySpinner();
        setUpDatePicker();
    }

    // defines the functionality for spinner
    private void setUpCategorySpinner() {
        Spinner categorySpinner = findViewById(R.id.categorySpinner);
        ArrayAdapter<ExpenseCategory> categoryAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                ExpenseCategory.values());

        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(categoryAdapter);
    }

    // defines the functionality for date picker
    private void setUpDatePicker() {
        EditText datePicker = findViewById(R.id.dateInput);

        datePicker.setOnClickListener(v -> {
            Calendar today = Calendar.getInstance();

            DatePickerDialog pickerDialog = new DatePickerDialog(
                    this,
                    (view, year, month, dayOfMonth) -> {
                        Calendar selectedDate = Calendar.getInstance();
                        selectedDate.set(year, month, dayOfMonth);

                        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.CANADA);
                        datePicker.setText(dateFormat.format(selectedDate.getTime()));
                    },
                    today.get(Calendar.YEAR),
                    today.get(Calendar.MONTH),
                    today.get(Calendar.DAY_OF_MONTH)
                    );

            pickerDialog.show();
        });
    }

    // process OnClick - Save Expense Button
    @RequiresApi(api = Build.VERSION_CODES.O)
    public void buttonSaveManualExpense(View v) {
        createExpenseFromEditText();
    }

    // Process OnClick - BACK Button
    public void buttonReturnHomeActivity(View v) {
        Intent mainActivityIntent = new Intent(AddManualExpenseActivity.this, MainActivity.class);
        AddManualExpenseActivity.this.startActivity(mainActivityIntent);
    }

    // Retrieve the inputs to generate a string[], pass it to logic layer
    // where the Expense Object gets created and saved to DB as well
    @RequiresApi(api = Build.VERSION_CODES.O)
    public void createExpenseFromEditText() {
        EditText editMerchant = findViewById(R.id.merchantInput);
        EditText editAmount = findViewById(R.id.amountInput);
        EditText editPurchaseDate = findViewById(R.id.dateInput);
        Spinner spinnerCategory = findViewById(R.id.categorySpinner);
        EditText editNotes = findViewById(R.id.notesInput);

        /*
         * expenseInputs use the format:
         * [merchantInput, amountInput, dateInput, categoryInput, notesInput]
         */
        String[]  expenseInputs = new String[5];
        expenseInputs[0] = editMerchant.getText().toString();
        expenseInputs[1] = editAmount.getText().toString();
        expenseInputs[2] = editPurchaseDate.getText().toString();
        expenseInputs[3] = spinnerCategory.getSelectedItem().toString();
        expenseInputs[4] = editNotes.getText().toString();

        Expense expense = null;
        try {
             expense = expenseService.createExpense(expenseInputs);
             if (expense != null) {
                 Messages.expenseAddedSuccess(this, "Success!");
             } else { // handling any internal issues, not from the user, but internal NULL object being passed around somehow
                 Messages.expenseAddFailure(this, "Trouble adding expense at this time. Try again later!");
             }
        } catch (InvalidMerchantNameException | InvalidAmountException | InvalidCategoryException | InvalidDateException ie) { // BASE EXCEPTION !!!
            Messages.expenseAddFailure(this, ie.getMessage());
        }
    }
}