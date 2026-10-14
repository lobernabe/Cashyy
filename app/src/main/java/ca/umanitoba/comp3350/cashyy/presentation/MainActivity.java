package ca.umanitoba.comp3350.cashyy.presentation;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.view.View;
import android.view.Menu;
import android.view.MenuItem;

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

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_home, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        return super.onOptionsItemSelected(item);
    }

    public void buttonAddManualExpense(View v) {
        Intent addManualExpenseIntent = new Intent(MainActivity.this, AddManualExpenseActivity.class);
        MainActivity.this.startActivity(addManualExpenseIntent);
    }


    public void buttonScanReceipt(View v) {
        Intent scanReceiptIntent = new Intent(MainActivity.this, ScanReceiptActivity.class);
        MainActivity.this.startActivity(scanReceiptIntent);
    }


    public void buttonViewExpenses(View v) {
        Intent viewExpensesIntent = new Intent(MainActivity.this, ViewExpensesActivity.class);
        MainActivity.this.startActivity(viewExpensesIntent);
    }
}