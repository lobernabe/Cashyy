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

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

    // Process - OnClick - Add Manual Expense Button
    public void buttonAddManualExpense(View v) {
        Intent addManualExpenseIntent = new Intent(MainActivity.this, AddManualExpenseActivity.class);
        MainActivity.this.startActivity(addManualExpenseIntent);
    }

    // Process - OnClick - Scan Receipt Button
    public void buttonScanReceipt(View v) {
        Intent scanReceiptIntent = new Intent(MainActivity.this, ScanReceiptActivity.class);
        MainActivity.this.startActivity(scanReceiptIntent);
    }

    // Process - OnClick - View Expenses Button
    public void buttonViewExpenses(View v) {
        Intent viewExpensesIntent = new Intent(MainActivity.this, ViewExpensesActivity.class);
        MainActivity.this.startActivity(viewExpensesIntent);
    }
}