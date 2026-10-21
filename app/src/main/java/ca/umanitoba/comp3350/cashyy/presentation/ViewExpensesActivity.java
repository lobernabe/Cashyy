package ca.umanitoba.comp3350.cashyy.presentation;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Locale;

import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.business.ExpenseDBService;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import android.content.Intent;
import android.widget.Button;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

public class ViewExpensesActivity extends AppCompatActivity {

    private ExpenseDBService expenseDBService;
    private LinearLayout expenseList;
    private Expense selectedExpense;
    private TextView totalSpent;
    private Button deleteButton;
    private Button editButton;
    private ActivityResultLauncher<Intent> editExpenseLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_expenses);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {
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
                }
        );

        expenseList = findViewById(R.id.expenseList);
        totalSpent = findViewById(R.id.totalSpent);
        expenseDBService = new ExpenseDBService();
        editButton = findViewById(R.id.editButton);
        editButton.setEnabled(false);
        editExpenseLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> displayExpenses()
        );

        Button deleteButton = findViewById(R.id.deleteButton);

        deleteButton.setOnClickListener(v -> {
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

                selectedExpense = null;
                displayExpenses();
            } else {
                Toast.makeText(
                        this,
                        "Failed to delete expense.",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        displayExpenses();
    }


    private void displayExpenses() {
        ArrayList<Expense> expenses = expenseDBService.getExpenses();

        expenseList.removeAllViews();
        selectedExpense = null;

        double total = calculateTotal(expenses);
        updateTotalSpent(total);

        if (expenses == null || expenses.isEmpty()) {
            displayEmptyMessage();
            return;
        }

        for (Expense expense : expenses) {
            expenseList.addView(createExpenseView(expense));
        }
    }

    private void displayEmptyMessage() {
        TextView emptyMessage = new TextView(this);
        emptyMessage.setText("No expenses found.");
        emptyMessage.setTextSize(18);

        expenseList.addView(emptyMessage);
    }

    private double calculateTotal(ArrayList<Expense> expenses) {
        double total = 0.0;

        if (expenses == null || expenses.isEmpty()) {
            return total;
        }

        for (Expense expense : expenses) {
            total += expense.getAmount();
        }

        return total;
    }

    private void updateTotalSpent(double total) {
        totalSpent.setText(
                String.format(
                        Locale.getDefault(),
                        "Total Spent: $%.2f",
                        total
                )
        );
    }

    private TextView createExpenseView(Expense expense) {
        TextView expenseView = new TextView(this);

        expenseView.setText(
                String.format(
                        Locale.getDefault(),
                        "%s - $%.2f",
                        expense.getMerchantName(),
                        expense.getAmount()
                )
        );

        expenseView.setTextSize(18);
        expenseView.setPadding(16, 24, 16, 24);
        expenseView.setBackgroundColor(android.graphics.Color.WHITE);

        expenseView.setOnClickListener(v -> selectExpense(expense, expenseView));

        return expenseView;
    }

    private void selectExpense(Expense expense, TextView expenseView) {
        clearExpenseSelection();

        selectedExpense = expense;
        expenseView.setBackgroundColor(android.graphics.Color.LTGRAY);

        editButton.setEnabled(true);
    }

    private void clearExpenseSelection() {
        for (int i = 0; i < expenseList.getChildCount(); i++) {
            View child = expenseList.getChildAt(i);
            child.setBackgroundColor(android.graphics.Color.WHITE);
        }

        selectedExpense = null;

        if (editButton != null) {
            editButton.setEnabled(false);
        }
    }

    public void buttonEditExpense(View view) {
        if (selectedExpense == null) {
            Toast.makeText(this, "Select an expense first.", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(ViewExpensesActivity.this, EditExpenseActivity.class);
        intent.putExtra("expense_id", selectedExpense.getID());
        editExpenseLauncher.launch(intent);
    }

    public void buttonBackToMain(View view) {
        Intent intent = new Intent(ViewExpensesActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }

}