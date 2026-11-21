package ca.umanitoba.comp3350.cashyy.presentation;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Spinner;

import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.application.CashyyApplication;
import ca.umanitoba.comp3350.cashyy.business.ExpenseService;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidExpenseException;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.StorageException;
import ca.umanitoba.comp3350.cashyy.presentation.helpers.CategoryHelper;
import ca.umanitoba.comp3350.cashyy.presentation.helpers.CategorySpinner;
import ca.umanitoba.comp3350.cashyy.presentation.helpers.DatePicker;
import ca.umanitoba.comp3350.cashyy.presentation.helpers.Messages;

/** Lets the user enter an expense manually. */
public class AddManualExpenseActivity extends BaseActivity {
    private ExpenseService expenseService;

    /**
     * Sets up the expense form and its controls.
     *
     * @param savedInstanceState previous activity state, or null on first creation
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setScreen(R.layout.activity_add_manual_expense, R.id.main);
        expenseService = ((CashyyApplication) getApplication()).getExpenseService();
        DatePicker.setUpDatePicker(this, findViewById(R.id.dateInput));
        try {
            setUpCategorySpinner();
        } catch (StorageException exception) {
            findViewById(R.id.saveExpenseInput).setEnabled(false);
            Messages.storageLoadFailure(this, exception);
        }
    }

    /** Adds the expense categories to the dropdown. */
    private void setUpCategorySpinner() {
        Spinner categorySpinner = findViewById(R.id.categorySpinner);
        CategorySpinner.setUpCategorySpinner(
                categorySpinner,
                ((CashyyApplication) getApplication()).getCategoryService().getCategories());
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
        try {
            Expense expense =
                    new Expense.ExpenseBuilder()
                            .merchant(merchantInput.getText().toString())
                            .amount(amountInput.getText().toString())
                            .purchaseDate(dateInput.getText().toString())
                            .category(CategorySpinner.selectedCategory(categorySpinner))
                            .notes(notesInput.getText().toString())
                            .build();
            expenseService.addExpense(expense);
            Messages.expenseAddedSuccess(this, getString(R.string.expense_saved_success));
        } catch (InvalidExpenseException exception) {
            Messages.expenseAddFailure(this, getString(Messages.validationMessage(exception)));
        } catch (StorageException exception) {
            Messages.storageOperationFailure(this, exception);
        }
    }

    /**
     * Opens category creation for the manual-entry spinner.
     *
     * @param view the add category button
     */
    @SuppressLint("InflateParams")
    public void buttonAddCategoryManualExpense(View view) {
        View dialogView = getLayoutInflater().inflate(R.layout.category_form, null);
        CategoryHelper.showCategoryDialog(
                this,
                dialogView,
                findViewById(R.id.categorySpinner),
                ((CashyyApplication) getApplication()).getCategoryService());
    }

    /**
     * Opens rename/delete actions for the manual-entry spinner.
     *
     * @param view the edit categories list button
     */
    @SuppressLint("InflateParams")
    public void buttonEditCategoriesManualExpense(View view) {
        View dialogView = getLayoutInflater().inflate(R.layout.category_form, null);
        CategoryHelper.buttonEditCategoriesInternal(
                this,
                view,
                dialogView,
                ((CashyyApplication) getApplication()).getCategoryService(),
                findViewById(R.id.categorySpinner));
    }
}
