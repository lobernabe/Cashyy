package ca.umanitoba.comp3350.cashyy.presentation;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.application.CashyyApplication;
import ca.umanitoba.comp3350.cashyy.business.ExpenseService;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.StorageException;
import ca.umanitoba.comp3350.cashyy.presentation.helpers.Messages;
import ca.umanitoba.comp3350.cashyy.presentation.helpers.ReceiptImages;

import java.util.List;

/**
 * Shows saved expenses and lets the user view, edit, or delete them.
 */
public class ViewExpensesActivity extends BaseActivity {

    private ExpenseService expenseService;
    private LinearLayout expenseList;
    private Expense selectedExpense;
    private TextView selectedExpenseView;
    private Button selectedViewButton;
    private TextView totalSpent;
    private TextView emptyExpenses;
    private Button editButton;
    private Button deleteButton;

    /**
     * Sets up the expense list and its buttons.
     *
     * @param savedInstanceState previous activity state, or null on first
     * creation
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setScreen(R.layout.activity_view_expenses, R.id.main);
        View main = findViewById(R.id.main);
        expenseList = findViewById(R.id.expenseList);
        totalSpent = findViewById(R.id.totalSpent);
        emptyExpenses = findViewById(R.id.emptyExpenses);
        editButton = findViewById(R.id.editButton);
        deleteButton = findViewById(R.id.deleteButton);
        expenseService = ((CashyyApplication) getApplication()).getExpenseService();
        clearExpenseSelection();
        main.setOnClickListener(view -> clearExpenseSelection());
        findViewById(R.id.expensesHeader).setOnClickListener(view -> clearExpenseSelection());
        totalSpent.setOnClickListener(view -> clearExpenseSelection());
        findViewById(R.id.expenseScrollView).setOnClickListener(view -> clearExpenseSelection());
        expenseList.setClickable(true);
        expenseList.setOnClickListener(view -> clearExpenseSelection());
        findViewById(R.id.backToMainButton).setOnClickListener(this::buttonBackToMain);
        deleteButton.setOnClickListener(this::buttonDeleteExpense);
        editButton.setOnClickListener(this::buttonEditExpense);
    }

    /**
     * Refreshes expenses and their total whenever the activity resumes.
     */
    @Override
    protected void onResume() {
        super.onResume();
        displayExpenses();
    }

    /**
     * Refreshes the list and total, clearing the current selection.
     */
    private void displayExpenses() {
        clearExpenseSelection();
        expenseList.removeAllViews();
        emptyExpenses.setVisibility(View.GONE);
        try {
            List<Expense> expenses = expenseService.getExpenses();
            totalSpent.setText(
                    getString(R.string.total_spent_format, expenseService.getTotalSpent(expenses)));
            emptyExpenses.setVisibility(expenses.isEmpty() ? View.VISIBLE : View.GONE);
            for (Expense expense : expenses) {
                expenseList.addView(createExpenseRow(expense));
            }
        } catch (StorageException exception) {
            totalSpent.setText(R.string.total_spent_unavailable);
            Messages.storageLoadFailure(this, exception);
        }
    }

    /**
     * Creates an expense row with a button to view its details.
     *
     * @param expense the expense to show
     * @return the expense row
     */
    private View createExpenseRow(Expense expense) {
        View row = getLayoutInflater().inflate(R.layout.item_expense, expenseList, false);
        TextView expenseView = row.findViewById(R.id.expenseRowText);
        Button viewButton = row.findViewById(R.id.viewExpenseButton);
        expenseView.setText(
                getString(R.string.expense_row, expense.getMerchantName(), expense.getAmount()));
        expenseView.setOnClickListener(view -> selectExpense(expense, expenseView, viewButton));
        viewButton.setOnClickListener(view -> openExpenseDetails(expense));
        return row;
    }

    /**
     * Selects a row and enables its edit and delete buttons.
     *
     * @param expense the selected expense
     * @param expenseView the selected row's text
     * @param viewButton the selected row's View button
     */
    private void selectExpense(Expense expense, TextView expenseView, Button viewButton) {
        clearExpenseSelection();
        selectedExpense = expense;
        selectedExpenseView = expenseView;
        selectedViewButton = viewButton;
        expenseView.setSelected(true);
        viewButton.setVisibility(View.VISIBLE);
        editButton.setEnabled(true);
        deleteButton.setEnabled(true);
    }

    /**
     * Clears the selected row and disables edit and delete.
     */
    private void clearExpenseSelection() {
        if (selectedExpenseView != null) {
            selectedExpenseView.setSelected(false);
            selectedViewButton.setVisibility(View.GONE);
        }
        selectedExpense = null;
        selectedExpenseView = null;
        selectedViewButton = null;
        editButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    /**
     * Opens the expense details.
     *
     * @param expense the expense to view
     */
    private void openExpenseDetails(Expense expense) {
        Intent intent = new Intent(this, ViewExpenseDetailsActivity.class);
        intent.putExtra(ViewExpenseDetailsActivity.EXPENSE_ID, expense.getId());
        startActivity(intent);
    }

    /**
     * Deletes the selected expense by ID, removes its app-owned receipt copy on
     * success, and refreshes the list after the store responds.
     *
     * @param view the delete button
     */
    public void buttonDeleteExpense(View view) {
        if (selectedExpense == null) {
            Toast.makeText(this, R.string.expense_selection_required, Toast.LENGTH_SHORT).show();
        } else {
            try {
                boolean deleted = expenseService.deleteExpense(selectedExpense.getId());
                if (deleted) {
                    ReceiptImages.deleteCopy(this, selectedExpense.getReceiptUriString());
                }
                int message = deleted ? R.string.expense_deleted : R.string.expense_delete_failed;
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                displayExpenses();
            } catch (StorageException exception) {
                Messages.storageOperationFailure(this, exception);
            }
        }
    }

    /**
     * Opens the selected expense's edit form, or displays a selection prompt.
     *
     * @param view the edit button
     */
    public void buttonEditExpense(View view) {
        if (selectedExpense == null) {
            Toast.makeText(this, R.string.expense_selection_required, Toast.LENGTH_SHORT).show();
        } else {
            Intent intent = new Intent(this, EditExpenseActivity.class);
            intent.putExtra(ViewExpenseDetailsActivity.EXPENSE_ID, selectedExpense.getId());
            startActivity(intent);
        }
    }

    /**
     * Returns to the previous screen.
     *
     * @param view the back button
     */
    public void buttonBackToMain(View view) {
        finish();
    }
}
