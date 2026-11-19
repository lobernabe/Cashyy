package ca.umanitoba.comp3350.cashyy.presentation;

import android.app.Activity;
import android.app.AlertDialog;

import androidx.core.content.ContextCompat;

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

    /**
     * Shows an error when a selected expense not found.
     *
     * @param owner   the screen showing the form
     * @param message the message to show
     */
    public static void expenseUpdateFailure(final Activity owner, String message) {
        new AlertDialog.Builder(owner)
                .setMessage(message)
                .setPositiveButton(R.string.ok, (dialog, which) -> dialog.dismiss())
                .show();
    }

    /**
     * Shows alert message for no custom categories.
     *
     * @param owner   the screen showing the form
     * @param message the message to show
     */
    public static void noCustomCategories(final Activity owner, String message) {
        new AlertDialog.Builder(owner)
                .setMessage(message)
                .setPositiveButton(R.string.ok, (dialog, which) -> dialog.dismiss())
                .show();
    }

    /**
     * Shows a success message and closes the add custom category dialog when dismissed.
     * @param owner     the screen showing the form
     * @param message   the message to be shown
     */
    public static void customCategoryAddSuccess(final Activity owner, String message) {
        new AlertDialog.Builder(owner)
                .setTitle(R.string.category_add_success)
                .setMessage(message)
                .setPositiveButton(R.string.ok, (dialog, which) -> dialog.dismiss())
                .show();
    }

    /**
     * Shows a success message when a custom category is deleted.
     * @param owner     the screen showing the form
     * @param message   the message to be shown
     */
    public static void customCategoryDeleted(final Activity owner, String message) {
        new AlertDialog.Builder(owner)
                .setMessage(message)
                .setPositiveButton(R.string.ok, (dialog, which) -> dialog.dismiss())
                .show();
    }

    /**
     * Shows an error message and keeps the add custom category form open so the user can correct error.
     * @param owner     the screen showing the form
     * @param message   the message to be shown
     */
    public static void customCategoryAddFailure(final Activity owner, String message) {
        new AlertDialog.Builder(owner)
                .setTitle(R.string.category_add_failure)
                .setMessage(message)
                .setPositiveButton(R.string.ok, (dialog, which) -> {dialog.dismiss();})
                .show();
    }
}
