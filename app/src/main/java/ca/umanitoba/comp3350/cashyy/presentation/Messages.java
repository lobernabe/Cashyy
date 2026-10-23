package ca.umanitoba.comp3350.cashyy.presentation;

import android.app.Activity;
import android.app.AlertDialog;

import ca.umanitoba.comp3350.cashyy.R;

/**
 * Shows messages when saving an expense succeeds or fails.
 */
public final class Messages {
    /**
     * This class only provides static methods.
     */
    private Messages() {
    }

    /**
     * Shows a success message and closes the screen when the dialog is dismissed.
     *
     * @param owner   the screen that saved the expense
     * @param message the message to show
     */
    public static void expenseAddedSuccess(final Activity owner, String message) {
        AlertDialog dialog = new AlertDialog.Builder(owner)
                .setTitle(R.string.expense_added)
                .setMessage(message)
                .setPositiveButton(R.string.ok, (messageDialog, which) -> owner.finish())
                .create();
        dialog.setOnCancelListener(messageDialog -> owner.finish());
        dialog.show();
    }

    /**
     * Shows an error and keeps the form open so the user can correct it.
     *
     * @param owner   the screen showing the form
     * @param message the message to show
     */
    public static void expenseAddFailure(final Activity owner, String message) {
        new AlertDialog.Builder(owner)
                .setTitle(R.string.expense_add_failed)
                .setMessage(message)
                .setPositiveButton(R.string.ok, (dialog, which) -> dialog.dismiss())
                .show();
    }
}
