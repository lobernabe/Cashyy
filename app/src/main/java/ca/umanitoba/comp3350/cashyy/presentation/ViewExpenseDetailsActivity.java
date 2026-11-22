package ca.umanitoba.comp3350.cashyy.presentation;

import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.application.CashyyApplication;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.StorageException;
import ca.umanitoba.comp3350.cashyy.presentation.helpers.Messages;

import java.io.IOException;
import java.io.InputStream;

/**
 * Shows the details of a saved expense.
 */
public class ViewExpenseDetailsActivity extends BaseActivity {

    public static final String EXPENSE_ID = "expense_id";
    public static final long MISSING_EXPENSE_ID = -1L;

    /**
     * Loads an expense by ID and binds the receipt button. A missing expense or
     * storage failure closes the screen when the message is dismissed.
     *
     * @param savedInstanceState previous activity state, or null on first
     * creation
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setScreen(R.layout.activity_view_expense_details, R.id.detailsMain);
        long expenseId = getIntent().getLongExtra(EXPENSE_ID, MISSING_EXPENSE_ID);
        CashyyApplication application = (CashyyApplication) getApplication();
        try {
            Expense expense = application.getExpenseService().getExpense(expenseId);
            if (expense == null) {
                Messages.missingExpense(this);
            } else {
                displayExpense(expense);
                findViewById(R.id.view_receipt_button)
                        .setOnClickListener(view -> displayReceipt(expense));
            }
        } catch (StorageException exception) {
            Messages.storageLoadFailure(this, exception);
        }
        findViewById(R.id.detailsBackButton).setOnClickListener(view -> finish());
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
                .setText(
                        getString(
                                R.string.detail_date_format, expense.getPurchaseDate().toString()));
        ((TextView) findViewById(R.id.detailCategory))
                .setText(
                        getString(
                                R.string.detail_category_format, expense.getCategory().getName()));
        String notes = expense.getNotes();
        String displayedNotes = notes.isBlank() ? getString(R.string.no_notes) : notes;
        ((TextView) findViewById(R.id.detailNotes))
                .setText(getString(R.string.detail_notes_format, displayedNotes));
    }

    /**
     * Shows the saved image, or localized feedback when its reference is absent
     * or inaccessible.
     */
    private void displayReceipt(Expense expense) {
        String receiptUri = expense.getReceiptUriString();

        // Case 1: no receipt was uploaded in the first place (expense was manually entered)
        if (receiptUri == null || receiptUri.isEmpty()) {
            // open popup dialogue to show message
            new AlertDialog.Builder(this)
                    .setTitle(R.string.view_receipt_popup_title)
                    .setMessage(R.string.receipt_not_attached)
                    .setPositiveButton(R.string.back, (dialog, which) -> dialog.dismiss())
                    .show();
        } else {
            Uri imageUri = Uri.parse(receiptUri);

            try (InputStream stream = getContentResolver().openInputStream(imageUri)) {
                Drawable receipt = stream == null ? null : Drawable.createFromStream(stream, null);
                if (receipt == null) {
                    throw new IOException("Receipt image could not be decoded.");
                }
                int paddingPx = Math.round(24 * getResources().getDisplayMetrics().density);

                ImageView popupImageView = new ImageView(this);
                popupImageView.setImageDrawable(receipt);
                popupImageView.setContentDescription(getString(R.string.view_receipt_popup_title));
                popupImageView.setAdjustViewBounds(true);
                popupImageView.setPadding(paddingPx, paddingPx, paddingPx, paddingPx);

                // open popup dialogue to show receipt image
                new AlertDialog.Builder(this)
                        .setTitle(R.string.view_receipt_popup_title)
                        .setView(popupImageView)
                        .setPositiveButton(R.string.back, (dialog, which) -> dialog.dismiss())
                        .show();
            } // Case 3: expense had a receipt, but it had been deleted (either user deleted it
            // themselves off the photos app or the file corrupted/became inaccessible
            catch (IOException | SecurityException e) {
                // open popup dialogue to show message
                new AlertDialog.Builder(this)
                        .setTitle(R.string.view_receipt_popup_title)
                        .setMessage(R.string.receipt_image_missing)
                        .setPositiveButton(R.string.back, (dialog, which) -> dialog.dismiss())
                        .show();
            }
        }
    }
}
