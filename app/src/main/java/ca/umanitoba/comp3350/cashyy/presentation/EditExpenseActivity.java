
package ca.umanitoba.comp3350.cashyy.presentation;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.time.LocalDate;
import java.util.ArrayList;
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

public class EditExpenseActivity extends AppCompatActivity {

    private ExpenseDBService expenseDBService;
    private ManualExpenseService expenseService;
    private Expense originalExpense;

    private EditText merchantInput;
    private EditText amountInput;
    private EditText dateInput;
    private EditText notesInput;
    private Spinner categorySpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_expense);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main),
                (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);
                    return insets;
                });

        expenseDBService = new ExpenseDBService();
        expenseService = new ManualExpenseService();

        merchantInput = findViewById(R.id.merchantInput);
        amountInput = findViewById(R.id.amountInput);
        dateInput = findViewById(R.id.dateInput);
        notesInput = findViewById(R.id.notesInput);
        categorySpinner = findViewById(R.id.categorySpinner);

        setUpCategorySpinner();
        setUpDatePicker();

        long expenseID = getIntent().getLongExtra("expense_id", -1L);
        ArrayList<Expense> expenses = expenseDBService.getExpenses();

        if (expenses != null) {
            for (Expense expense : expenses) {
                if (expense.getID() == expenseID) {
                    originalExpense = expense;
                }
            }
        }

        if (originalExpense == null) {
            Toast.makeText(this, "Expense could not be found.",
                    Toast.LENGTH_LONG).show();
            finish();
        }
        else{
            populateFields();
        }
    }

    private void setUpCategorySpinner() {
        ArrayAdapter<ExpenseCategory> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                ExpenseCategory.values());

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(adapter);
    }

    private void populateFields() {
        merchantInput.setText(originalExpense.getMerchantName());
        amountInput.setText(String.format(Locale.US, "%s",
                Double.toString(originalExpense.getAmount())));
        dateInput.setText(originalExpense.getPurchaseDate().toString());
        notesInput.setText(originalExpense.getNotes());

        int categoryPosition = ((ArrayAdapter<ExpenseCategory>)
                categorySpinner.getAdapter())
                .getPosition(originalExpense.getCategory());

        categorySpinner.setSelection(categoryPosition);
    }

    private void setUpDatePicker() {
        dateInput.setOnClickListener(v -> {
            LocalDate currentDate;

            try {
                currentDate = LocalDate.parse(dateInput.getText().toString());
            } catch (Exception e) {
                currentDate = LocalDate.now();
            }

            DatePickerDialog dialog = new DatePickerDialog(
                    this,
                    (view, year, month, dayOfMonth) -> {
                        LocalDate selectedDate =
                                LocalDate.of(year, month + 1, dayOfMonth);
                        dateInput.setText(selectedDate.toString());
                    },
                    currentDate.getYear(),
                    currentDate.getMonthValue() - 1,
                    currentDate.getDayOfMonth());

            dialog.show();
        });
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public void buttonSaveEditedExpense(View view) {
        Expense replacementExpense = createReplacementExpense();

        if (replacementExpense != null && replaceOriginalExpense(replacementExpense)) {
            showSaveSuccess();
        }
    }

    private Expense createReplacementExpense() {
        String message = "";
        String[] expenseInputs = {
                merchantInput.getText().toString().trim(),
                amountInput.getText().toString().trim(),
                dateInput.getText().toString().trim(),
                categorySpinner.getSelectedItem().toString(),
                notesInput.getText().toString()
        };
        Expense replacementExpense = null;

        try {
            replacementExpense = expenseService.createExpense(expenseInputs);
        } catch (InvalidCategoryException e) {
            message = "Invalid Category Recieved";
        } catch (InvalidDateException e) {
            message = "Invalid Date Recieved";
        } catch (InvalidAmountException e) {
            message = "Invalid Expense total Recieved";
        }

        if(!message.isEmpty()){
            showError(message);
            restoreOriginalExpense();
        }

        return replacementExpense;
    }

    private boolean replaceOriginalExpense(Expense replacementExpense) {
        boolean success = false;
        if (!deleteOriginalExpense()) {
            return success;
        }
        else{
            expenseDBService.addExpense(replacementExpense);
            success = true;
        }

        return success;
    }

    private boolean deleteOriginalExpense() {
        boolean deleted = expenseDBService.deleteExpense(originalExpense);

        if (!deleted) {
            showError("Could not replace the original expense.");
        }

        return deleted;
    }

    private void restoreOriginalExpense() {
        expenseDBService.addExpense(originalExpense);
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private void showSaveSuccess() {
        Toast.makeText(
                this,
                "Expense updated successfully.",
                Toast.LENGTH_SHORT
        ).show();

        finish();
    }

    public void buttonCancelEditExpense(View view) {
        finish();
    }
}

