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
    final static int MERCHANT_INPUT_OPTION = 0;
    final static int AMOUNT_INPUT_OPTION = 1;
    final static int DATE_INPUT_OPTION = 2;
    final static int CATEGORY_INPUT_OPTION = 3;
    final static int NOTES_INPUT_OPTION = 4;

    /** constructor **/
    private ExpenseDBService dbService;
    public ManualExpenseService() {
        dbService = new ExpenseDBService();
    }

    /**
     * expenseInputs use the format:
     * [merchantInput, amountInput, dateInput, categoryInput, notesInput]
     * **/
    @RequiresApi(api = Build.VERSION_CODES.O)
    public Expense createExpense(String[] expenseInputs) throws InvalidMerchantNameException, InvalidAmountException, InvalidDateException, InvalidCategoryException {
        double amountInput;
        LocalDate dateInput;
        ExpenseCategory categoryInput;

        if (expenseInputs[MERCHANT_INPUT_OPTION].isEmpty()) {
            throw new InvalidMerchantNameException();
        }

        try {
            amountInput = Double.parseDouble(expenseInputs[AMOUNT_INPUT_OPTION]);
        } catch (NumberFormatException nfe) {
            throw new InvalidAmountException();
        }

        try {
            dateInput = LocalDate.parse(expenseInputs[DATE_INPUT_OPTION]);
        } catch (DateTimeParseException | NullPointerException de) {
            throw new InvalidDateException();
        }

        try {
            categoryInput = ExpenseCategory.valueOf(expenseInputs[CATEGORY_INPUT_OPTION]);
        } catch (IllegalArgumentException iae) {
            throw new InvalidCategoryException();
        }

        Expense expense = new Expense(expenseInputs[MERCHANT_INPUT_OPTION],
                amountInput, dateInput, categoryInput, expenseInputs[NOTES_INPUT_OPTION]);

//        UNCOMMENT THS ONCE DB IS READY
//        dbService.addExpense(expense);

        return expense;
    }
}
