package ca.umanitoba.comp3350.cashyy.presentation;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import ca.umanitoba.comp3350.cashyy.R;

/**
 * Shows the home screen and expense options.
 */
public class MainActivity extends AppCompatActivity {
    /**
     * Sets up the home screen and leaves room for system bars.
     *
     * @param savedInstanceState previous activity state, or null on first creation
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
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
}
