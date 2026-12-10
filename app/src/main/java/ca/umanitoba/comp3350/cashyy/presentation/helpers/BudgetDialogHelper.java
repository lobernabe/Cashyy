package ca.umanitoba.comp3350.cashyy.presentation.helpers;

import android.app.Activity;
import android.app.AlertDialog;
import android.text.InputType;
import android.widget.EditText;
import android.widget.Toast;

import java.math.BigDecimal;

import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidAmountException;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.StorageException;

/**
 * Builds the budget amount and category-budget removal dialogs.
 *
 * The caller supplies the operations to run after the user confirms a dialog.
 */
public final class BudgetDialogHelper {

    public interface BudgetSaveAction {
        void save(BigDecimal amount);
    }

    public interface ConfirmedAction {
        void run();
    }

    private final Activity activity;

    public BudgetDialogHelper(Activity activity) {
        this.activity = activity;
    }

    public void showAmountDialog(
            String title,
            BigDecimal currentBudget,
            BudgetSaveAction onSave
    ) {
        EditText amountInput = createAmountInput(currentBudget);

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(title)
                .setView(amountInput)
                .setPositiveButton(R.string.budget_save, null)
                .setNegativeButton(R.string.cancel, null)
                .create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> saveAmount(dialog, amountInput, onSave));
    }

    private EditText createAmountInput(BigDecimal currentBudget) {
        EditText amountInput = new EditText(activity);
        // Ask for a numeric keyboard and pass pasted text through validation.
        amountInput.setRawInputType(
                InputType.TYPE_CLASS_NUMBER
                        | InputType.TYPE_NUMBER_FLAG_DECIMAL
                        | InputType.TYPE_NUMBER_FLAG_SIGNED
        );
        amountInput.setHint(R.string.budget_amount_hint);

        if (currentBudget != null) {
            amountInput.setText(currentBudget.toPlainString());
        }

        return amountInput;
    }

    private void saveAmount(
            AlertDialog dialog,
            EditText amountInput,
            BudgetSaveAction onSave
    ) {
        try {
            BigDecimal amount = new BigDecimal(amountInput.getText().toString().trim());
            onSave.save(amount);
            dialog.dismiss();
        } catch (NumberFormatException | InvalidAmountException exception) {
            amountInput.setError(activity.getString(R.string.invalid_amount));
        } catch (IllegalArgumentException exception) {
            amountInput.setError(exception.getMessage());
        } catch (StorageException exception) {
            Messages.storageOperationFailure(activity, exception);
        }
    }

    public void confirmRemoval(
            String categoryName,
            ConfirmedAction onConfirm
    ) {
        new AlertDialog.Builder(activity)
                .setTitle("Remove Category Budget")
                .setMessage("Remove the budget for " + categoryName + "?")
                .setPositiveButton("Remove", (dialog, which) -> {
                    try {
                        onConfirm.run();
                    } catch (RuntimeException exception) {
                        showToast(
                                "Unable to remove budget.",
                                Toast.LENGTH_SHORT
                        );
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showToast(String message, int duration) {
        Toast.makeText(activity, message, duration).show();
    }
}
