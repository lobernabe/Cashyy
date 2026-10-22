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
import ca.umanitoba.comp3350.cashyy.business.ExpenseDBService;
import ca.umanitoba.comp3350.cashyy.business.ManualExpenseService;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidAmountException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidCategoryException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidDateException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidMerchantNameException;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.objects.ExpenseCategory;

public class AddManualExpenseActivity extends AppCompatActivity {

    private ManualExpenseService expenseService;
    private ExpenseDBService expenseDBService;

    /**
     * Initializes the activity when created, setting up the layout and UI components needed.
     * @param savedInstanceState If the activity is being re-initialized after
     *     previously being shut down then this Bundle contains the data it most
     *     recently supplied in {@link #onSaveInstanceState}.  <b><i>Note: Otherwise it is null.</i></b>
     *
     */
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
        expenseDBService = new ExpenseDBService();

        setUpCategorySpinner();
        setUpDatePicker();
    }

    /**
     * This method is used to set up the dropdown for expense category selection.
     * Its dropdown has ExpenseCategory enum values.
     */
    private void setUpCategorySpinner() {
        Spinner categorySpinner = findViewById(R.id.categorySpinner);
        ArrayAdapter<ExpenseCategory> categoryAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                ExpenseCategory.values());

        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(categoryAdapter);
    }

    /**
     * This method is used to set up the date picker dialog for input form.
     * It shows a calendar and allows date selection.
     */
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

    /**
     * This method is triggered a result of save expense button from input form.
     * @param v - the view that triggered the button click
     */
    @RequiresApi(api = Build.VERSION_CODES.O)
    public void buttonSaveManualExpense(View v) {
        createExpenseFromEditText();
    }

    /**
     * This method results in returning back to Main Activity page if BACK Button is clicked.
     * @param v - the view that triggered the button click
     */
    public void buttonReturnHomeActivity(View v) {
        Intent mainActivityIntent = new Intent(AddManualExpenseActivity.this, MainActivity.class);
        AddManualExpenseActivity.this.startActivity(mainActivityIntent);
    }

    /**
     * This method gathers the input provided by user and converts it into a string array(one object),
     * which is then passed on to logic layer for creation and persistence of the object.
     */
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

        Expense expense;
        try {
             expense = expenseService.createExpense(expenseInputs);
             if (expense != null) {
                 Messages.expenseAddedSuccess(this, "Success!");
             } else { // handling any internal issues, not from the user, but internal NULL object being passed around somehow
                 Messages.expenseAddFailure(this, "Trouble adding expense at this time. Try again later!");
             }
        } catch (InvalidMerchantNameException ime) { // BASE EXCEPTION !!!
            Messages.expenseAddFailure(this, "Please enter a merchant name.");
        } catch (InvalidAmountException iae) {
            Messages.expenseAddFailure(this, "Please enter a valid amount.");
        } catch (InvalidDateException ide) {
            Messages.expenseAddFailure(this, "Please select a date.");
        } catch (InvalidCategoryException ice) {
            Messages.expenseAddFailure(this, "Invalid category.");
        }
    }
}
