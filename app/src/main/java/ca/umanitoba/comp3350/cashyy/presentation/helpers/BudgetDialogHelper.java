package ca.umanitoba.comp3350.cashyy.presentation.helpers;

import android.app.Activity;
import android.app.AlertDialog;
import android.text.InputType;
import android.widget.EditText;
import android.widget.Toast;

import java.math.BigDecimal;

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

        new AlertDialog.Builder(activity)
                .setTitle(title)
                .setView(amountInput)
                .setPositiveButton("Save", (dialog, which) ->
                        saveAmount(amountInput, onSave)
                )
                .setNegativeButton("Cancel", null)
                .show();
    }

    private EditText createAmountInput(BigDecimal currentBudget) {
        EditText amountInput = new EditText(activity);
        amountInput.setInputType(
                InputType.TYPE_CLASS_NUMBER
                        | InputType.TYPE_NUMBER_FLAG_DECIMAL
        );
        amountInput.setHint("Enter amount");

        if (currentBudget != null) {
            amountInput.setText(currentBudget.toPlainString());
        }

        return amountInput;
    }

    private void saveAmount(
            EditText amountInput,
            BudgetSaveAction onSave
    ) {
        try {
            String input = amountInput.getText().toString().trim();
            if (input.isEmpty()) {
                throw new IllegalArgumentException("Enter a budget amount.");
            }

            BigDecimal amount = new BigDecimal(input);
            onSave.save(amount);

        } catch (NumberFormatException exception) {
            showToast("Enter a valid amount.", Toast.LENGTH_SHORT);
        } catch (RuntimeException exception) {
            String message = exception.getMessage() == null
                    ? "Unable to save budget."
                    : exception.getMessage();
            showToast(message, Toast.LENGTH_LONG);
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
