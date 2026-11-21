package ca.umanitoba.comp3350.cashyy.presentation.helpers;

import android.app.Activity;
import android.app.AlertDialog;
import android.util.Log;

import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidAmountException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidCategoryException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidCategoryNameException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidDateException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidExpenseException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidMerchantNameException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidNoteException;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.StorageException;

/** Shows messages when saving an expense succeeds or fails. */
public final class Messages {
    /** This class only provides static methods. */
    private Messages() {}

    /**
     * Shows a success message and closes the screen when the dialog is dismissed.
     *
     * @param owner the screen that saved the expense
     * @param message the message to show
     */
    public static void expenseAddedSuccess(final Activity owner, String message) {
        saved(owner, R.string.expense_added, message);
    }

    /**
     * Shows update confirmation and closes the edit screen on dismissal.
     */
    public static void expenseUpdatedSuccess(Activity owner) {
        saved(owner, R.string.expense_updated, owner.getString(R.string.expense_updated));
    }

    /**
     * Reports a missing record and closes its screen on dismissal.
     */
    public static void missingExpense(Activity owner) {
        saved(owner, R.string.expense_not_found, owner.getString(R.string.expense_not_found));
    }

    /** Reports an unsuccessful write and preserves the form or selection for retry. */
    public static void storageOperationFailure(Activity owner, StorageException exception) {
        storageFailure(owner, exception, false);
    }

    /** Closes a screen whose data could not be loaded, allowing it to be opened again. */
    public static void storageLoadFailure(Activity owner, StorageException exception) {
        storageFailure(owner, exception, true);
    }

    /**
     * Logs diagnostic details and shows localized storage feedback with optional screen closure.
     */
    private static void storageFailure(
            Activity owner, StorageException exception, boolean closeScreen) {
        Log.e("Cashyy", exception.getMessage(), exception);
        AlertDialog dialog =
                new AlertDialog.Builder(owner)
                        .setTitle(R.string.storage_operation_failed)
                        .setMessage(R.string.storage_unavailable)
                        .setPositiveButton(
                                R.string.ok,
                                (messageDialog, which) -> {
                                    if (closeScreen) {
                                        owner.finish();
                                    }
                                })
                        .create();
        dialog.setOnCancelListener(
                messageDialog -> {
                    if (closeScreen) {
                        owner.finish();
                    }
                });
        dialog.show();
    }

    /**
     * Shows a confirmation dialog and closes the owning form when it is dismissed.
     */
    private static void saved(Activity owner, int title, String message) {
        AlertDialog dialog =
                new AlertDialog.Builder(owner)
                        .setTitle(title)
                        .setMessage(message)
                        .setPositiveButton(R.string.ok, (messageDialog, which) -> owner.finish())
                        .create();
        dialog.setOnCancelListener(messageDialog -> owner.finish());
        dialog.show();
    }

    /** Maps all expense validation failures in one place, without Android in domain types. */
    public static int validationMessage(InvalidExpenseException exception) {
        int message = R.string.invalid_expense;
        if (exception instanceof InvalidCategoryNameException) {
            message = R.string.category_name_invalid;
        } else if (exception instanceof InvalidMerchantNameException) {
            message = R.string.invalid_merchant;
        } else if (exception instanceof InvalidAmountException) {
            message = R.string.invalid_amount;
        } else if (exception instanceof InvalidDateException) {
            message = R.string.invalid_date;
        } else if (exception instanceof InvalidCategoryException) {
            message = R.string.invalid_category;
        } else if (exception instanceof InvalidNoteException) {
            message = R.string.invalid_notes;
        }
        return message;
    }

    /**
     * Shows an error and keeps the form open so the user can correct it.
     *
     * @param owner the screen showing the form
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
     * @param owner the screen showing the form
     * @param message the message to show
     */
    public static void expenseUpdateFailure(final Activity owner, String message) {
        new AlertDialog.Builder(owner)
                .setMessage(message)
                .setPositiveButton(R.string.ok, (dialog, which) -> dialog.dismiss())
                .show();
    }

    /**
     * Shows alert message for no categories.
     *
     * @param owner the screen showing the form
     * @param message the message to show
     */
    public static void noCategories(final Activity owner, String message) {
        new AlertDialog.Builder(owner)
                .setMessage(message)
                .setPositiveButton(R.string.ok, (dialog, which) -> dialog.dismiss())
                .show();
    }

    /**
     * Shows a success message and closes the add category dialog when dismissed.
     *
     * @param owner the screen showing the form
     * @param message the message to be shown
     */
    public static void categoryAddSuccess(final Activity owner, String message) {
        new AlertDialog.Builder(owner)
                .setTitle(R.string.category_add_success)
                .setMessage(message)
                .setPositiveButton(R.string.ok, (dialog, which) -> dialog.dismiss())
                .show();
    }

    /**
     * Shows a success message when a category is deleted.
     *
     * @param owner the screen showing the form
     * @param message the message to be shown
     */
    public static void categoryDeleted(final Activity owner, String message) {
        new AlertDialog.Builder(owner)
                .setMessage(message)
                .setPositiveButton(R.string.ok, (dialog, which) -> dialog.dismiss())
                .show();
    }

    /**
     * Shows an error message and keeps the add category form open so the user can correct
     * error.
     *
     * @param owner the screen showing the form
     * @param message the message to be shown
     */
    public static void categoryAddFailure(final Activity owner, String message) {
        new AlertDialog.Builder(owner)
                .setTitle(R.string.category_add_failure)
                .setMessage(message)
                .setPositiveButton(
                        R.string.ok,
                        (dialog, which) -> {
                            dialog.dismiss();
                        })
                .show();
    }
}
