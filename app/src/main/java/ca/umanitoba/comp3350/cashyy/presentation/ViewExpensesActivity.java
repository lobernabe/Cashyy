package ca.umanitoba.comp3350.cashyy.presentation;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;

import ca.umanitoba.comp3350.cashyy.CashyyApplication;
import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.business.ExpenseDBService;
import ca.umanitoba.comp3350.cashyy.objects.Expense;

/**
 * Shows saved expenses and lets the user view, edit, or delete them.
 */
public class ViewExpensesActivity extends AppCompatActivity {
    private static final int EXPENSE_TEXT_SIZE_SP = 18;
    private static final int HORIZONTAL_PADDING_DP = 16;
    private static final int VERTICAL_PADDING_DP = 24;
    private static final float EXPENSE_ROW_WEIGHT = 1.0f;

    private ExpenseDBService expenseDBService;
    private LinearLayout expenseList;
    private Expense selectedExpense;
    private TextView selectedExpenseView;
    private Button selectedViewButton;
    private TextView totalSpent;
    private Button editButton;
    private Button deleteButton;

    /**
     * Sets up the expense list and its buttons.
     *
     * @param savedInstanceState previous activity state, or null on first creation
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_expenses);
        View main = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(main, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        expenseList = findViewById(R.id.expenseList);
        totalSpent = findViewById(R.id.totalSpent);
        editButton = findViewById(R.id.editButton);
        deleteButton = findViewById(R.id.deleteButton);
        expenseDBService = ((CashyyApplication) getApplication()).getExpenseDBService();
        clearExpenseSelection();
        main.setOnClickListener(view -> clearExpenseSelection());
        findViewById(R.id.expensesHeader).setOnClickListener(view -> clearExpenseSelection());
        totalSpent.setOnClickListener(view -> clearExpenseSelection());
        findViewById(R.id.expenseScrollView).setOnClickListener(view -> clearExpenseSelection());
        expenseList.setClickable(true);
        expenseList.setOnClickListener(view -> clearExpenseSelection());
        findViewById(R.id.backToMainButton).setOnClickListener(this::buttonBackToMain);
        deleteButton.setOnClickListener(this::buttonDeleteExpense);
    }

    /**
     * Refreshes expenses and their total whenever this screen becomes visible again.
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
        List<Expense> expenses = expenseDBService.getExpenses();
        clearExpenseSelection();
        expenseList.removeAllViews();
        totalSpent.setText(getString(R.string.total_spent_format, expenseDBService.getTotalSpent()));
        if (expenses.isEmpty()) {
            displayEmptyMessage();
        } else {
            for (Expense expense : expenses) {
                expenseList.addView(createExpenseRow(expense));
            }
        }
    }

    /**
     * Creates an expense row with a button to view its details.
     *
     * @param expense the expense to show
     * @return the expense row
     */
    private LinearLayout createExpenseRow(Expense expense) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        TextView expenseView = createExpenseText();
        expenseView.setText(getString(R.string.expense_row,
                expense.getMerchantName(), expense.getAmount()));
        LinearLayout.LayoutParams expenseParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, EXPENSE_ROW_WEIGHT);
        row.addView(expenseView, expenseParams);
        Button viewButton = new Button(this);
        viewButton.setText(R.string.view_expense);
        viewButton.setTextColor(Color.WHITE);
        viewButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.secondary_color)));
        viewButton.setVisibility(View.GONE);
        row.addView(viewButton);
        expenseView.setOnClickListener(view -> selectExpense(expense, expenseView, viewButton));
        viewButton.setOnClickListener(view -> openExpenseDetails(expense));
        return row;
    }

    /**
     * Creates a text view for an expense row or the empty-list message.
     *
     * @return the styled text view
     */
    private TextView createExpenseText() {
        TextView expenseView = new TextView(this);
        expenseView.setTextSize(EXPENSE_TEXT_SIZE_SP);
        int horizontalPadding = toPixels(HORIZONTAL_PADDING_DP);
        int verticalPadding = toPixels(VERTICAL_PADDING_DP);
        expenseView.setPadding(horizontalPadding, verticalPadding, horizontalPadding, verticalPadding);
        expenseView.setBackgroundColor(Color.WHITE);
        return expenseView;
    }

    /**
     * Converts dp to pixels for the current screen.
     *
     * @param densityPixels the size in dp
     * @return the size in pixels
     */
    private int toPixels(int densityPixels) {
        return Math.round(densityPixels * getResources().getDisplayMetrics().density);
    }

    /**
     * Selects a row and enables its edit and delete buttons.
     *
     * @param expense     the selected expense
     * @param expenseView the selected row's text
     * @param viewButton  the selected row's View button
     */
    private void selectExpense(Expense expense, TextView expenseView, Button viewButton) {
        clearExpenseSelection();
        selectedExpense = expense;
        selectedExpenseView = expenseView;
        selectedViewButton = viewButton;
        expenseView.setBackgroundColor(Color.LTGRAY);
        viewButton.setVisibility(View.VISIBLE);
        editButton.setEnabled(true);
        deleteButton.setEnabled(true);
    }

    /**
     * Clears the selected row and disables edit and delete.
     */
    private void clearExpenseSelection() {
        if (selectedExpenseView != null) {
            selectedExpenseView.setBackgroundColor(Color.WHITE);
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
     * Deletes the selected expense and refreshes the list, or reports why deletion failed.
     *
     * @param view the delete button
     */
    public void buttonDeleteExpense(View view) {
        if (selectedExpense == null) {
            Toast.makeText(this, R.string.expense_selection_required, Toast.LENGTH_SHORT).show();
        } else {
            boolean deleted = expenseDBService.deleteExpense(selectedExpense);
            int message = deleted ? R.string.expense_deleted : R.string.expense_delete_failed;
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            displayExpenses();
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

    /**
     * Shows a message when the expense list is empty.
     */
    private void displayEmptyMessage() {
        TextView emptyMessage = createExpenseText();
        emptyMessage.setText(R.string.no_expenses);
        expenseList.addView(emptyMessage);
    }
}
