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

/**
 * Presents expense, category, and storage feedback as dialogs.
 */
public final class Messages {

    /**
     * This class only provides static methods.
     */
    private Messages() {
    }

    /**
     * Shows a success message and closes the screen when the dialog is
     * dismissed.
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
        saved(owner, R.string.success, owner.getString(R.string.expense_updated));
    }

    /**
     * Shows delete confirmation and closes the edit screen on dismissal.
     */
    public static void expenseDeletedSuccess(Activity owner) {
        new AlertDialog.Builder(owner)
                .setTitle(R.string.success)
                .setMessage(R.string.expense_deleted)
                .setPositiveButton(R.string.ok, null)
                .show();
    }

    /**
     * Shows delete confirmation and closes the edit screen on dismissal.
     */
    public static void expenseDeleteFailed(Activity owner) {
        new AlertDialog.Builder(owner)
                .setTitle(R.string.fail)
                .setMessage(R.string.expense_delete_failed)
                .setPositiveButton(R.string.ok, null)
                .show();
    }

    /**
     * Reports a missing record and closes its screen on dismissal.
     */
    public static void missingExpense(Activity owner) {
        saved(owner, R.string.expense_not_found, owner.getString(R.string.expense_not_found));
    }

    /**
     * Reports a storage failure while keeping the current screen open for
     * retry.
     */
    public static void storageOperationFailure(Activity owner, StorageException exception) {
        storageFailure(owner, exception, false);
    }

    /**
     * Reports a failed load and closes the screen when the message is
     * dismissed.
     */
    public static void storageLoadFailure(Activity owner, StorageException exception) {
        storageFailure(owner, exception, true);
    }

    /**
     * Logs diagnostic details and shows localized storage feedback with
     * optional screen closure.
     */
    private static void storageFailure(
            Activity owner, StorageException exception, boolean closeScreen) {
        Log.e("Cashyy", exception.getMessage(), exception);
        AlertDialog dialog
                = new AlertDialog.Builder(owner)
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
     * Shows a confirmation dialog and closes the owning form when it is
     * dismissed.
     */
    private static void saved(Activity owner, int title, String message) {
        AlertDialog dialog
                = new AlertDialog.Builder(owner)
                        .setTitle(title)
                        .setMessage(message)
                        .setPositiveButton(R.string.ok, (messageDialog, which) -> owner.finish())
                        .create();
        dialog.setOnCancelListener(messageDialog -> owner.finish());
        dialog.show();
    }

    /**
     * Maps a domain validation failure to a localized string resource.
     *
     * @param exception the validation failure to display
     * @return the specific message resource, or the generic validation message
     * for an unknown subtype
     */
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
        expenseFormFailure(owner, R.string.expense_add_failed, message);
    }

    /**
     * Shows an editing error while leaving the form open.
     *
     * @param owner the screen showing the form
     * @param message the message to show
     */
    public static void expenseUpdateFailure(final Activity owner, String message) {
        expenseFormFailure(owner, R.string.expense_update_failed, message);
    }

    /**
     * Reports a successful category write followed by a failed reload.
     */
    public static void categoryRefreshFailure(Activity owner, StorageException exception) {
        Log.e("Cashyy", exception.getMessage(), exception);
        expenseFormFailure(owner, R.string.storage_operation_failed,
                owner.getString(R.string.category_refresh_failed));
    }

    /**
     * Shows a failure dialog whose dismissal leaves the underlying screen open.
     */
    private static void expenseFormFailure(Activity owner, int title, String message) {
        new AlertDialog.Builder(owner)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(R.string.ok, null)
                .show();
    }

    /**
     * Shows a category availability message and leaves the current form open.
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
     * Shows a category creation confirmation.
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
     * Shows a category creation error so the user can return to the form and
     * correct the input.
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

    public static void filterDatesFailure(final Activity owner, String message) {
        new AlertDialog.Builder(owner)
                .setTitle(R.string.invalid_filter_dates)
                .setMessage(message)
                .setPositiveButton(R.string.ok, (dialog, which) -> {
                    dialog.dismiss();
                })
                .show();
    }
}
