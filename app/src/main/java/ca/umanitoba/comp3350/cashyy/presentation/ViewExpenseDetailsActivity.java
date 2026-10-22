
package ca.umanitoba.comp3350.cashyy.presentation;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.business.ExpenseDBService;
import ca.umanitoba.comp3350.cashyy.objects.Expense;

public class ViewExpenseDetailsActivity extends AppCompatActivity {

    private ExpenseDBService expenseDBService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_expense_details);

        expenseDBService = new ExpenseDBService();

        long expenseId = getIntent().getLongExtra("expense_id", -1);

        Expense expense = findExpenseById(expenseId);

        if (expense == null) {
            Toast.makeText(
                    this,
                    "Expense could not be found.",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        ((TextView) findViewById(R.id.detailExpenseId))
                .setText("Expense ID: " + expense.getID());

        ((TextView) findViewById(R.id.detailMerchant))
                .setText("Merchant: " + expense.getMerchantName());

        ((TextView) findViewById(R.id.detailAmount))
                .setText(String.format(
                        Locale.getDefault(),
                        "Amount: $%.2f",
                        expense.getAmount()
                ));

        ((TextView) findViewById(R.id.detailDate))
                .setText("Purchase Date: " + expense.getPurchaseDate());

        ((TextView) findViewById(R.id.detailCategory))
                .setText("Category: " + expense.getCategory());

        String notes = expense.getNotes();

        ((TextView) findViewById(R.id.detailNotes))
                .setText("Notes: " +
                        (notes == null || notes.trim().isEmpty()
                                ? "None"
                                : notes));

        findViewById(R.id.detailsBackButton).setOnClickListener(
                v -> finish()
        );
    }

    private Expense findExpenseById(long id) {
        ArrayList<Expense> expenses = expenseDBService.getExpenses();

        if (expenses == null) {
            return null;
        }

        for (Expense expense : expenses) {
            if (expense.getID() == id) {
                return expense;
            }
        }

        return null;
    }
}

