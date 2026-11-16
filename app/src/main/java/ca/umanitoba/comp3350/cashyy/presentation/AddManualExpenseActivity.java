package ca.umanitoba.comp3350.cashyy.presentation;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.time.LocalDate;
import java.util.ArrayList;

import ca.umanitoba.comp3350.cashyy.CashyyApplication;
import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.business.ManualExpenseService;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidCategoryNameException;
import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.objects.ExpenseCategory;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidAmountException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidCategoryException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidDateException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidMerchantNameException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidNoteException;

/**
 * Lets the user enter an expense manually.
 */
public class AddManualExpenseActivity extends AppCompatActivity {
    private ManualExpenseService expenseService;
    private ArrayList<Category> categories = new ArrayList<>();

    /**
     * Sets up the expense form and its controls.
     *
     * @param savedInstanceState previous activity state, or null on first creation
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_manual_expense);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        expenseService = ((CashyyApplication) getApplication()).getManualExpenseService();

        /**
         * FILL IN CATEGORIES FROM DATABASE - NEXT DEV TASK
         */

        setUpCategorySpinner();
        setUpDatePicker();
    }

    /**
     * Adds the expense categories to the dropdown.
     */
    private void setUpCategorySpinner() {
        Spinner categorySpinner = findViewById(R.id.categorySpinner);
        ArrayAdapter<ExpenseCategory> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, ExpenseCategory.values());
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(adapter);
    }

    /**
     * Opens the date picker and fills in the selected date.
     */
    private void setUpDatePicker() {
        EditText dateInput = findViewById(R.id.dateInput);
        dateInput.setOnClickListener(view -> {
            LocalDate today = LocalDate.now();
            // DatePicker months start at zero; LocalDate months start at one.
            DatePickerDialog dialog = new DatePickerDialog(this,
                    (picker, year, month, day) -> dateInput.setText(
                            LocalDate.of(year, month + 1, day).toString()),
                    today.getYear(), today.getMonthValue() - 1, today.getDayOfMonth());
            dialog.show();
        });
    }

    /**
     * Closes the form without saving it and returns to the previous screen.
     *
     * @param view the back button
     */
    public void buttonReturnHomeActivity(View view) {
        finish();
    }

    /**
     * Saves the entered expense or shows a validation error.
     *
     * @param view the save button
     */
    public void buttonSaveManualExpense(View view) {
        EditText merchantInput = findViewById(R.id.merchantInput);
        EditText amountInput = findViewById(R.id.amountInput);
        EditText dateInput = findViewById(R.id.dateInput);
        Spinner categorySpinner = findViewById(R.id.categorySpinner);
        EditText notesInput = findViewById(R.id.notesInput);
        String[] inputs = {
                merchantInput.getText().toString(),
                amountInput.getText().toString(),
                dateInput.getText().toString(),
                categorySpinner.getSelectedItem().toString(),
                notesInput.getText().toString()
        };
        int errorMessage = 0;
        try {
            expenseService.createExpense(inputs);
        } catch (InvalidMerchantNameException exception) {
            errorMessage = R.string.invalid_merchant;
        } catch (InvalidAmountException exception) {
            errorMessage = R.string.invalid_amount;
        } catch (InvalidDateException exception) {
            errorMessage = R.string.invalid_date;
        } catch (InvalidCategoryException exception) {
            errorMessage = R.string.invalid_category;
        } catch (InvalidNoteException exception) {
            errorMessage = R.string.invalid_notes;
        }
        if (errorMessage == 0) {
            Messages.expenseAddedSuccess(this, getString(R.string.expense_saved_success));
        } else {
            Messages.expenseAddFailure(this, getString(errorMessage));
        }
    }

    /**
     * Calls the method that presents the custom category add dialog.
     *
     * @param view the add custom category button
     */
    public void buttonAddCategory(View view) {
        showCustomCategoryDialog(view);
    }

    /**
     * Displays a Material Alert dialog that allows user to input a name for a custo category
     * they want to add to their application.
     *
     * @param view the add custom category button
     */
    private void showCustomCategoryDialog(View view) {
        View dialogView = getLayoutInflater().inflate(R.layout.add_custom_category, null);
        EditText categoryInput = dialogView.findViewById(R.id.customCategoryInput);

        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this)
                .setView(dialogView)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Add", (dialog, which) -> {
                    String categoryName = categoryInput.getText().toString().trim();
                    try {
                        Category category = expenseService.createCustomCategory(categoryName);
                        if (category != null) {
                            Messages.customCategoryAddSuccess(this, "Success!");
                            categories.add(category);
                            Spinner categorySpinner = findViewById(R.id.categorySpinner);
                            categorySpinner.setSelection(categories.size() - 1);
                        }
                    } catch (InvalidCategoryNameException cce) {
                        Messages.customCategoryAddFailure(this, "Category name cannot be empty.");
                    }
                });

        AlertDialog dialog = builder.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(ContextCompat.getColor(this, R.color.secondary_color));
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(ContextCompat.getColor(this, R.color.secondary_color));
    }
}
