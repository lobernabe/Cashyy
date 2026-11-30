package ca.umanitoba.comp3350.cashyy.presentation;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.os.Build;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AlertDialog;

import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.application.CashyyApplication;
import ca.umanitoba.comp3350.cashyy.presentation.helpers.ReceiptPhotoInstaller;

import java.io.IOException;

/**
 * Shows the home screen and expense options.
 */
public class MainActivity extends BaseActivity {

    /**
     * Sets up the home screen and leaves room for system bars.
     *
     * @param savedInstanceState previous activity state, or null on first
     * creation
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setScreen(R.layout.activity_main, R.id.main);

        CashyyApplication application = (CashyyApplication) getApplication();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && application.shouldInstallSampleReceipts()) {
            installImages(application);
        }
    }

    /**
     * Opens the manual expense form.
     *
     * @param view the button that was clicked
     */
    public void buttonAddManualExpense(View view) {
        startActivity(new Intent(this, AddManualExpenseActivity.class));
    }

    /**
     * Publishes demonstration photos and reports a failed installation. The
     * caller checks whether publication is enabled.
     *
     * @param application the app context used to read assets and access the
     * photo library
     */
    @RequiresApi(Build.VERSION_CODES.Q)
    private void installImages(CashyyApplication application) {
        try {
            ReceiptPhotoInstaller.install(application);
        } catch (IOException | SecurityException _exception) {
            // catch exception if no corresponding images are found in assets folder
            new AlertDialog.Builder(this)
                    .setMessage(R.string.sample_receipts_unavailable)
                    .setPositiveButton(android.R.string.ok, null)
                    .show();
        }
    }

    /**
     * Opens the receipt scanner.
     *
     * @param view the button that was clicked
     */
    public void buttonScanReceipt(View view) {
        startActivity(new Intent(this, ScanReceiptActivity.class));
    }

    /**
     * Opens the expense list.
     *
     * @param view the button that was clicked
     */
    public void buttonViewExpenses(View view) {
        startActivity(new Intent(this, ViewExpensesActivity.class));
    }

    /**
     * Opens the spending insights page.
     *
     * @param view the button that was clicked
     */
    public void buttonViewInsights(View view) {
        startActivity(new Intent(this, ViewInsightsActivity.class));
    }
}
