package ca.umanitoba.comp3350.cashyy.presentation;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Spinner;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import java.util.ArrayList;
import ca.umanitoba.comp3350.cashyy.CashyyApplication;
import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.business.CategoryService;
import ca.umanitoba.comp3350.cashyy.business.ManualExpenseService;
import ca.umanitoba.comp3350.cashyy.objects.Category;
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
    private CategoryService categoryService;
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
        categoryService = ((CashyyApplication) getApplication()).getCategoryService();

        this.categories = (ArrayList<Category>) categoryService.getCategories();
        CategorySpinner.setUpCategorySpinner(this, findViewById(R.id.categorySpinner), categories);

        DatePicker.setUpDatePicker(this, findViewById(R.id.dateInput));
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
    public void buttonAddCategoryManualExpense(View view) {
        View dialogView = getLayoutInflater().inflate(R.layout.add_custom_category, null);
        CustomCategoryHelper.showCustomCategoryDialog(this, dialogView, findViewById(R.id.categorySpinner), categoryService);
    }

    /**
     * Calls the method that shows rename or delete options, which allows further modification of custom categories.
     * @param view  the edit categories list button
     */
    public void buttonEditCategoriesManualExpense(View view) {
        View dialogView = getLayoutInflater().inflate(R.layout.add_custom_category, null);
        CustomCategoryHelper.buttonEditCategoriesInternal(this, view, dialogView, categoryService, findViewById(R.id.categorySpinner));
    }
}
