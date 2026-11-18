package ca.umanitoba.comp3350.cashyy.presentation;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import ca.umanitoba.comp3350.cashyy.CashyyApplication;
import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.objects.Expense;

/**
 * Shows the details of a saved expense.
 */
public class ViewExpenseDetailsActivity extends AppCompatActivity {
    public static final String EXPENSE_ID = "expense_id";
    public static final long MISSING_EXPENSE_ID = -1L;

    /**
     * Loads the expense details, or shows an error and closes if it cannot be found.
     *
     * @param savedInstanceState previous activity state, or null on first creation
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_expense_details);
        View main = findViewById(R.id.detailsMain);
        int leftPadding = main.getPaddingLeft();
        int topPadding = main.getPaddingTop();
        int rightPadding = main.getPaddingRight();
        int bottomPadding = main.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(main, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(leftPadding + bars.left, topPadding + bars.top,
                    rightPadding + bars.right, bottomPadding + bars.bottom);
            return insets;
        });
        long expenseId = getIntent().getLongExtra(EXPENSE_ID, MISSING_EXPENSE_ID);
        CashyyApplication application = (CashyyApplication) getApplication();
        Expense expense = application.getExpenseDBService().getExpense(expenseId);
        if (expense == null) {
            Toast.makeText(this, R.string.expense_not_found, Toast.LENGTH_SHORT).show();
            finish();
        } else {
            displayExpense(expense);
            findViewById(R.id.detailsBackButton).setOnClickListener(view -> finish());
        }
    }

    /**
     * Displays the expense details.
     *
     * @param expense the expense to display
     */
    private void displayExpense(Expense expense) {
        ((TextView) findViewById(R.id.detailExpenseId))
                .setText(getString(R.string.detail_id_format, expense.getId()));
        ((TextView) findViewById(R.id.detailMerchant))
                .setText(getString(R.string.detail_merchant_format, expense.getMerchantName()));
        ((TextView) findViewById(R.id.detailAmount))
                .setText(getString(R.string.detail_amount_format, expense.getAmount()));
        ((TextView) findViewById(R.id.detailDate))
                .setText(getString(R.string.detail_date_format, expense.getPurchaseDate().toString()));
        ((TextView) findViewById(R.id.detailCategory))
                .setText(getString(R.string.detail_category_format, expense.getCategory().toString()));
        String notes = expense.getNotes();
        String displayedNotes = notes.trim().isEmpty() ? getString(R.string.no_notes) : notes;
        ((TextView) findViewById(R.id.detailNotes))
                .setText(getString(R.string.detail_notes_format, displayedNotes));

        // renders receipt
        // todo: make this less janky lmao
        String receiptUri = expense.getReceiptUriString();
        ImageView imageView = findViewById(R.id.expenseDetailsIvPreview);
        if (receiptUri != null && !receiptUri.isEmpty()) {
            Uri imageUri = Uri.parse(receiptUri);
            imageView.setImageURI(imageUri);
        }
    }
}
