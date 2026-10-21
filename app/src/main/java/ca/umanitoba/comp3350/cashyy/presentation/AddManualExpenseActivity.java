package ca.umanitoba.comp3350.cashyy.presentation;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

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

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_home, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        return super.onOptionsItemSelected(item);
    }

    private void setUpCategorySpinner() {
        Spinner categorySpinner = findViewById(R.id.categorySpinner);
        ArrayAdapter<ExpenseCategory> categoryAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                ExpenseCategory.values());

        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(categoryAdapter);
    }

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

    @RequiresApi(api = Build.VERSION_CODES.O)
    public void buttonSaveManualExpense(View v) {
        Expense expense = createExpenseFromEditText();
        // This will further connect to database to store the expense.
    }

    public void buttonReturnHomeActivity(View v) {
        Intent mainActivityIntent = new Intent(AddManualExpenseActivity.this, MainActivity.class);
        AddManualExpenseActivity.this.startActivity(mainActivityIntent);
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public Expense createExpenseFromEditText() {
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
        } catch (InvalidMerchantNameException ime) { // BASE EXCEPTION !!!
            Messages.expenseAddFailure(this, "Merchant name can not be empty.");
        } catch (InvalidAmountException iae) {
            Messages.expenseAddFailure(this, "Given amount is invalid.");
        } catch (InvalidDateException ide) {
            Messages.expenseAddFailure(this, "Please select a date.");
        } catch (InvalidCategoryException ice) {
            Messages.expenseAddFailure(this, "Invalid category.");
        }

        return expense;
    }
}