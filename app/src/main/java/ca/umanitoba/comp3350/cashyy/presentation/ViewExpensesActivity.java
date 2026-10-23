
package ca.umanitoba.comp3350.cashyy.presentation;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Locale;

import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.business.ExpenseDBService;
import ca.umanitoba.comp3350.cashyy.objects.Expense;

public class ViewExpensesActivity extends AppCompatActivity {

    private ExpenseDBService expenseDBService;
    private LinearLayout expenseList;
    private Expense selectedExpense;
    private TextView selectedExpenseView;
    private TextView totalSpent;
    private Button editButton;
    private Button deleteButton;
    private ActivityResultLauncher<Intent> editExpenseLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_expenses);

        View main = findViewById(R.id.main);

        ViewCompat.setOnApplyWindowInsetsListener(main, (v, insets) -> {
            Insets systemBars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
            );
            v.setPadding(
                    systemBars.left,
                    systemBars.top,
                    systemBars.right,
                    systemBars.bottom
            );
            return insets;
        });

        expenseList = findViewById(R.id.expenseList);
        totalSpent = findViewById(R.id.totalSpent);
        editButton = findViewById(R.id.editButton);
        deleteButton = findViewById(R.id.deleteButton);
        expenseDBService = new ExpenseDBService();

        editButton.setEnabled(false);

        editExpenseLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> displayExpenses()
        );

        // Clicking empty space clears the current selection.
        main.setOnClickListener(v -> clearExpenseSelection());

        View header = findViewById(R.id.expensesHeader);
        header.setOnClickListener(v -> clearExpenseSelection());

        totalSpent.setOnClickListener(v -> clearExpenseSelection());

        View scrollView = findViewById(R.id.expenseScrollView);
        scrollView.setOnClickListener(v -> clearExpenseSelection());

        expenseList.setClickable(true);
        expenseList.setOnClickListener(v -> clearExpenseSelection());

        View backButton = findViewById(R.id.backToMainButton);
        backButton.setOnClickListener(this::buttonBackToMain);

        deleteButton.setOnClickListener(v -> deleteSelectedExpense());

        displayExpenses();
    }

    private void displayExpenses() {
        ArrayList<Expense> expenses = expenseDBService.getExpenses();

        expenseList.removeAllViews();
        selectedExpense = null;
        selectedExpenseView = null;

        editButton.setEnabled(false);

        updateTotalSpent(calculateTotal(expenses));

        if (expenses == null || expenses.isEmpty()) {
            displayEmptyMessage();
            return;
        }

        for (Expense expense : expenses) {
            expenseList.addView(createExpenseRow(expense));
        }
    }

    private LinearLayout createExpenseRow(Expense expense) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        TextView expenseView = new TextView(this);
        expenseView.setText(String.format(
                Locale.getDefault(),
                "%s - $%.2f",
                expense.getMerchantName(),
                expense.getAmount()
        ));

        expenseView.setTextSize(18);
        expenseView.setPadding(16, 24, 16, 24);
        expenseView.setBackgroundColor(Color.WHITE);

        LinearLayout.LayoutParams expenseParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        row.addView(expenseView, expenseParams);

        Button viewButton = new Button(this);
        viewButton.setText("View");
        viewButton.setTextColor(Color.WHITE);
        viewButton.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(33, 150, 243)
                )
        );
        viewButton.setVisibility(View.GONE);

        row.addView(viewButton);

        expenseView.setOnClickListener(v ->
                selectExpense(expense, expenseView, viewButton)
        );

        viewButton.setOnClickListener(v -> openExpenseDetails(expense));

        return row;
    }

    private void selectExpense(
            Expense expense,
            TextView expenseView,
            Button viewButton
    ) {
        clearExpenseSelection();

        selectedExpense = expense;
        selectedExpenseView = expenseView;

        expenseView.setBackgroundColor(Color.LTGRAY);
        viewButton.setVisibility(View.VISIBLE);

        editButton.setEnabled(true);
    }

    private void clearExpenseSelection() {
        for (int i = 0; i < expenseList.getChildCount(); i++) {
            View child = expenseList.getChildAt(i);

            if (child instanceof LinearLayout) {
                LinearLayout row = (LinearLayout) child;

                if (row.getChildCount() >= 2
                        && row.getChildAt(0) instanceof TextView
                        && row.getChildAt(1) instanceof Button) {

                    TextView expenseView =
                            (TextView) row.getChildAt(0);
                    Button viewButton =
                            (Button) row.getChildAt(1);

                    expenseView.setBackgroundColor(Color.WHITE);
                    viewButton.setVisibility(View.GONE);
                }
            }
        }

        selectedExpense = null;
        selectedExpenseView = null;

        if (editButton != null) {
            editButton.setEnabled(false);
        }
    }

    private void openExpenseDetails(Expense expense) {
        Intent intent = new Intent(
                ViewExpensesActivity.this,
                ViewExpenseDetailsActivity.class
        );

        intent.putExtra("expense_id", expense.getID());
        startActivity(intent);
    }

    private void deleteSelectedExpense() {
        if (selectedExpense == null) {
            Toast.makeText(
                    this,
                    "Select an expense first.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        boolean deleted = expenseDBService.deleteExpense(selectedExpense);

        if (deleted) {
            Toast.makeText(
                    this,
                    "Expense successfully deleted.",
                    Toast.LENGTH_SHORT
            ).show();

            displayExpenses();
        } else {
            Toast.makeText(
                    this,
                    "Failed to delete expense.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    public void buttonEditExpense(View view) {
        if (selectedExpense == null) {
            Toast.makeText(
                    this,
                    "Select an expense first.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        Intent intent = new Intent(
                ViewExpensesActivity.this,
                EditExpenseActivity.class
        );

        intent.putExtra("expense_id", selectedExpense.getID());
        editExpenseLauncher.launch(intent);
    }

    public void buttonBackToMain(View view) {
        Intent intent = new Intent(
                ViewExpensesActivity.this,
                MainActivity.class
        );

        startActivity(intent);
        finish();
    }

    private void displayEmptyMessage() {
        TextView emptyMessage = new TextView(this);
        emptyMessage.setText("No expenses found.");
        emptyMessage.setTextSize(18);
        emptyMessage.setPadding(16, 24, 16, 24);

        expenseList.addView(emptyMessage);
    }

    private double calculateTotal(ArrayList<Expense> expenses) {
        double total = 0.0;

        if (expenses == null) {
            return total;
        }

        for (Expense expense : expenses) {
            total += expense.getAmount();
        }

        return total;
    }

    private void updateTotalSpent(double total) {
        totalSpent.setText(String.format(
                Locale.getDefault(),
                "Total Spent: $%.2f",
                total
        ));
    }
}
