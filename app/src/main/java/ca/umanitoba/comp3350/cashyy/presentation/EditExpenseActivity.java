package ca.umanitoba.comp3350.cashyy.presentation;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

import ca.umanitoba.comp3350.cashyy.CashyyApplication;
import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.business.CategoryService;
import ca.umanitoba.comp3350.cashyy.business.ManualExpenseService;
import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.objects.ExpenseCategory;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidAmountException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidCategoryException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidDateException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidMerchantNameException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidNoteException;

/**
 * Lets the user edit a saved expense.
 */
public class EditExpenseActivity extends AppCompatActivity {
    private ManualExpenseService expenseService;
    private CategoryService categoryService;
    private ArrayList<Category> categories;
    private Expense originalExpense;
    private EditText merchantInput;
    private EditText amountInput;
    private EditText dateInput;
    private EditText notesInput;
    private Spinner categorySpinner;

    /**
     * Loads the expense into the form, or closes the screen if it cannot be found.
     *
     * @param savedInstanceState previous activity state, or null on first creation
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_expense);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        CashyyApplication application = (CashyyApplication) getApplication();
        expenseService = application.getManualExpenseService();
        categoryService = application.getCategoryService();
        this.categories = (ArrayList<Category>) categoryService.getCategories();

        merchantInput = findViewById(R.id.merchantInput);
        amountInput = findViewById(R.id.amountInput);
        dateInput = findViewById(R.id.dateInput);
        notesInput = findViewById(R.id.notesInput);
        categorySpinner = findViewById(R.id.categorySpinner);

        CategorySpinner.setUpCategorySpinner(this, categorySpinner, categories);
        DatePicker.setUpDatePicker(this, dateInput);

        long expenseId = getIntent().getLongExtra(ViewExpenseDetailsActivity.EXPENSE_ID,
                ViewExpenseDetailsActivity.MISSING_EXPENSE_ID);
        originalExpense = application.getExpenseDBService().getExpense(expenseId);
        if (originalExpense == null) {
            Messages.expenseUpdateFailure(this, String.valueOf(R.string.expense_not_found));
            finish();
        } else {
            populateFields();
        }
    }

    /**
     * Fills the form with the saved expense details.
     */
    @SuppressLint("SetTextI18n")
    // Keep a decimal point so the form can read the amount back without changing it.
    private void populateFields() {
        merchantInput.setText(originalExpense.getMerchantName());
        amountInput.setText(Double.toString(originalExpense.getAmount()));
        dateInput.setText(originalExpense.getPurchaseDate().toString());
        notesInput.setText(originalExpense.getNotes());
        categorySpinner.setSelection(categories.indexOf(categoryService.fetchCategory(originalExpense.getCategory().getName())));
    }

    /**
     * Saves the changes, keeping the form open if any input is invalid.
     *
     * @param view the save button
     */
    public void buttonSaveEditedExpense(View view) {
        String[] inputs = {
                merchantInput.getText().toString(),
                amountInput.getText().toString(),
                dateInput.getText().toString(),
                categorySpinner.getSelectedItem().toString(),
                notesInput.getText().toString()
        };
        int errorMessage = 0;
        try {
            Expense updatedExpense = expenseService.updateExpense(originalExpense.getId(), inputs);
            if (updatedExpense == null) {
                errorMessage = R.string.expense_not_found;
            }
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
            Messages.expenseAddedSuccess(this, String.valueOf(R.string.expense_updated));
            finish();
        } else {
            Messages.expenseUpdateFailure(this, String.valueOf(R.string.expense_not_updated));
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

    /**
     * Calls the method that presents the custom category add dialog.
     *
     * @param view the add custom category button
     */
    public void buttonAddCategoryEditExpense(View view) {
        View dialogView = getLayoutInflater().inflate(R.layout.add_custom_category, null);
        CustomCategoryHelper.showCustomCategoryDialog(this, dialogView, findViewById(R.id.categorySpinner), categoryService);
    }

    /**
     * Calls the method that shows rename or delete options, which allows further modification of custom categories.
     * @param view  the edit categories list button
     */
    public void buttonEditCategoriesEditExpense(View view) {
        View dialogView = getLayoutInflater().inflate(R.layout.add_custom_category, null);
        CustomCategoryHelper.buttonEditCategoriesInternal(this, view, dialogView, categoryService, findViewById(R.id.categorySpinner));
    }
}
