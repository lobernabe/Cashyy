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

/**
 * Lets the user edit a saved expense.
 */
public class EditExpenseActivity extends BaseActivity {

    private ExpenseService expenseService;
    private Expense originalExpense;
    private EditText merchantInput;
    private EditText amountInput;
    private EditText dateInput;
    private EditText notesInput;
    private Spinner categorySpinner;

    /**
     * Loads the selected expense into the form. A missing expense or storage
     * failure disables saving and closes the screen when the message is
     * dismissed.
     *
     * @param savedInstanceState previous activity state, or null on first
     * creation
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setScreen(R.layout.activity_edit_expense, R.id.main);
        CashyyApplication application = (CashyyApplication) getApplication();
        expenseService = application.getExpenseService();
        merchantInput = findViewById(R.id.merchantInput);
        amountInput = findViewById(R.id.amountInput);
        dateInput = findViewById(R.id.dateInput);
        notesInput = findViewById(R.id.notesInput);
        categorySpinner = findViewById(R.id.categorySpinner);
        DatePicker.setUpDatePicker(this, findViewById(R.id.dateInput));
        long expenseId = getIntent().getLongExtra(ViewExpenseDetailsActivity.EXPENSE_ID, ViewExpenseDetailsActivity.MISSING_EXPENSE_ID);
        try {
            originalExpense = expenseService.getExpense(expenseId);
            if (originalExpense == null) {
                findViewById(R.id.saveEditedExpense).setEnabled(false);
                Messages.missingExpense(this);
            } else {
                new CategoryHelper(this, categorySpinner, application.getCategoryService(),
                        originalExpense.getCategory())
                        .bind(findViewById(R.id.addCategoryButton), findViewById(R.id.manageCategoriesButton));
                populateFields();
            }
        } catch (StorageException exception) {
            findViewById(R.id.saveEditedExpense).setEnabled(false);
            Messages.storageLoadFailure(this, exception);
        }
    }

    /**
     * Displays saved values with decimal text the builder can parse.
     */
    @SuppressLint("SetTextI18n")
    private void populateFields() {
        merchantInput.setText(originalExpense.getMerchantName());
        amountInput.setText(originalExpense.getAmount().toPlainString());
        dateInput.setText(originalExpense.getPurchaseDate().toString());
        notesInput.setText(originalExpense.getNotes());
        CategorySpinner.select(categorySpinner, originalExpense.getCategory());
    }

    /**
     * Saves the changes, keeping the form open if any input is invalid.
     *
     * @param view the save button
     */
    public void buttonSaveEditedExpense(View view) {
        try {
            Expense edited
                    = originalExpense.toBuilder()
                            .merchant(merchantInput.getText().toString())
                            .amount(amountInput.getText().toString())
                            .purchaseDate(dateInput.getText().toString())
                            .category(CategorySpinner.selectedCategory(categorySpinner))
                            .notes(notesInput.getText().toString())
                            .build();
            if (expenseService.updateExpense(edited)) {
                Messages.expenseUpdatedSuccess(this);
            } else {
                Messages.missingExpense(this);
            }
        } catch (InvalidExpenseException exception) {
            Messages.expenseUpdateFailure(this, getString(Messages.validationMessage(exception)));
        } catch (StorageException exception) {
            Messages.storageOperationFailure(this, exception);
        }
    }

    /**
     * Closes the form without applying edits.
     *
     * @param view the cancel button
     */
    public void buttonCancelEditExpense(View view) {
        finish();
    }

}
