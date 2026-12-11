package ca.umanitoba.comp3350.cashyy.presentation;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.application.CashyyApplication;
import ca.umanitoba.comp3350.cashyy.presentation.helpers.ReceiptPhotoInstaller;

import java.io.IOException;

/**
 * Opens the expense list from the Android launcher.
 */
public class MainActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        CashyyApplication application = (CashyyApplication) getApplication();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && application.shouldInstallSampleReceipts()) {
            try {
                ReceiptPhotoInstaller.install(application);
            } catch (IOException | SecurityException exception) {
                Toast.makeText(application, R.string.sample_receipts_unavailable, Toast.LENGTH_LONG).show();
            }
        }

        startActivity(new Intent(this, ViewExpensesActivity.class));
        finish();
    }
}
