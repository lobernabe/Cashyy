package ca.umanitoba.comp3350.cashyy.presentation;

import android.app.Activity;
import android.app.AlertDialog;

import ca.umanitoba.comp3350.cashyy.R;

public class Messages {
    public static void expenseAddedSuccess(final Activity owner, String message) {
        AlertDialog alertDialog = new AlertDialog.Builder(owner).create();

        alertDialog.setTitle(owner.getString(R.string.expense_added));
        alertDialog.setMessage(message);

        alertDialog.setButton(
                AlertDialog.BUTTON_POSITIVE,
                owner.getString(R.string.ok),
                (dialog, which) -> owner.finish()
        );
//        alertDialog.setOnCancelListener(dialog -> owner.finish());

        alertDialog.show();
    }

    public static void expenseAddFailure(final Activity owner, String message) {
        AlertDialog alertDialog = new AlertDialog.Builder(owner).create();

        alertDialog.setTitle(owner.getString(R.string.expense_add_failed));
        alertDialog.setMessage(message);

        alertDialog.setButton(
                AlertDialog.BUTTON_POSITIVE,
                owner.getString(R.string.ok),
                (dialog, which) ->dialog.dismiss()
        );

        alertDialog.show();
    }
}
