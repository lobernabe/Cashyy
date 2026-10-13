package ca.umanitoba.comp3350.cashyy.presentation;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.view.View;
import android.widget.EditText;

import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.objects.Expense;

public class AddManualExpenseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_manual_expense);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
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

    public void buttonSaveManualExpense(View v) {
        Expense expense = createExpenseFromEditText();


    }

    public void buttonReturnHomeActivity(View v) {
        Intent mainActivityIntent = new Intent(AddManualExpenseActivity.this, MainActivity.class);
        AddManualExpenseActivity.this.startActivity(mainActivityIntent);
    }

    public Expense createExpenseFromEditText() {
        EditText editMerchant = (EditText)findViewById(R.id.merchantInput);
        String merchantInput = editMerchant.getText().toString();
        EditText editAmount = (EditText)findViewById(R.id.amountInput);
        String amountInput = editAmount.getText().toString();

        // ADD PURCHASE DATE AND CATEGORY INPUT

        EditText editNotes = (EditText)findViewById(R.id.notesInput);
        String notesInput = editNotes.getText().toString();

        return null;
    }
}