package ca.umanitoba.comp3350.cashyy.business;

import android.os.Build;

import androidx.annotation.RequiresApi;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidAmountException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidCategoryException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidDateException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidMerchantNameException;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.objects.ExpenseCategory;

public class ManualExpenseService {
    final static int merchantInputOption = 0;
    final static int amountInputOption = 1;
    final static int dateInputOption = 2;
    final static int categoryInputOption = 3;
    final static int notesInputOption = 4;

    public ManualExpenseService() { }

    /**
     * expenseInputs use the format:
     * [merchantInput, amountInput, dateInput, categoryInput, notesInput]
     * **/
    @RequiresApi(api = Build.VERSION_CODES.O)
    public Expense createExpense(String[] expenseInputs) throws InvalidMerchantNameException, InvalidAmountException, InvalidDateException, InvalidCategoryException {
        double amountInput;
        LocalDate dateInput;
        ExpenseCategory categoryInput;

        if (expenseInputs[merchantInputOption] == null || expenseInputs[merchantInputOption].isBlank()) {
            throw new InvalidMerchantNameException("Please enter a merchant name.");
        }

        try {
            amountInput = Double.parseDouble(expenseInputs[amountInputOption]);
        } catch (NumberFormatException nfe) {
            throw new InvalidAmountException("Please enter a valid amount.");
        }

        try {
            dateInput = LocalDate.parse(expenseInputs[dateInputOption]);
        } catch (DateTimeParseException | NullPointerException de) {
            throw new InvalidDateException("Please select a date.");
        }

        try {
            categoryInput = ExpenseCategory.valueOf(expenseInputs[categoryInputOption]);
        } catch (IllegalArgumentException | NullPointerException iae) {
            throw new InvalidCategoryException("Invalid category: " + expenseInputs[categoryInputOption]);
        }

        Expense expense = new Expense(expenseInputs[merchantInputOption],
                amountInput, dateInput, categoryInput, expenseInputs[notesInputOption]);

        // SAVE expense to DB

        return expense;
    }
}
