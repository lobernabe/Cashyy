package ca.umanitoba.comp3350.cashyy.presentation;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.view.View;

import ca.umanitoba.comp3350.cashyy.R;

public class MainActivity extends AppCompatActivity {

    /**
     * Initializes the activity when created, setting up the layout and UI components needed.
     * @param savedInstanceState If the activity is being re-initialized after
     *     previously being shut down then this Bundle contains the data it most
     *     recently supplied in {@link #onSaveInstanceState}.  <b><i>Note: Otherwise it is null.</i></b>
     *
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    /**
     * Called when activity is being destroyed to perform final cleanup.
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

    /**
     * Opens the manual expense input activity when the associated button is clicked.
     * @param v - the view that triggered the button click.
     */
    public void buttonAddManualExpense(View v) {
        Intent addManualExpenseIntent = new Intent(MainActivity.this, AddManualExpenseActivity.class);
        MainActivity.this.startActivity(addManualExpenseIntent);
    }

    /**
     * Opens the scan receipt activity when the associated button is clicked.
     * @param v - the view that triggered the button click.
     */
    public void buttonScanReceipt(View v) {
        Intent scanReceiptIntent = new Intent(MainActivity.this, ScanReceiptActivity.class);
        MainActivity.this.startActivity(scanReceiptIntent);
    }

    /**
     * Opens the view expenses activity when the associated button is clicked.
     * @param v - the view that triggered the button click.
     */
    public void buttonViewExpenses(View v) {
        Intent viewExpensesIntent = new Intent(MainActivity.this, ViewExpensesActivity.class);
        MainActivity.this.startActivity(viewExpensesIntent);
    }
}