package ca.umanitoba.comp3350.cashyy.persistence.sqlite;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.sqlite.db.SupportSQLiteOpenHelper;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.UUID;

import ca.umanitoba.comp3350.cashyy.business.BudgetService;
import ca.umanitoba.comp3350.cashyy.business.CategoryService;
import ca.umanitoba.comp3350.cashyy.business.ExpenseService;
import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.persistence.CashyySQL;

@RunWith(AndroidJUnit4.class)
public class BudgetPersistenceSQLiteTest {

    @Test
    public void testBudgets_WhenReopened_ThenKeepsExactAmountsAndSeparatesMonths() {
        Context context = ApplicationProvider.getApplicationContext();
        String databaseName = "budget-reopen-" + UUID.randomUUID() + ".db";
        YearMonth december = YearMonth.of(2026, 12);
        YearMonth january = december.plusMonths(1);
        BigDecimal decemberOverall = new BigDecimal("100.01");
        BigDecimal januaryOverall = new BigDecimal("95.00");
        BigDecimal decemberFood = new BigDecimal("33.07");
        BigDecimal januaryFood = new BigDecimal("22.05");
        
        long foodId;

        try {
            try (SupportSQLiteOpenHelper helper = CashyyDatabaseFactory.create(context, databaseName)) {
                CategoryService categories = new CategoryService(new CategoryPersistenceSQLite(helper));
                foodId = categories.fetchCategoryByName("Food").getId();
                BudgetService budgets = new BudgetService(new BudgetPersistenceSQLite(helper));

                assertNull(budgets.getOverallBudget(december));
                budgets.setOverallBudget(december, decemberOverall);
                budgets.setCategoryBudget(december, foodId, new BigDecimal("25.00"));
                budgets.setCategoryBudget(december, foodId, decemberFood);
                budgets.setOverallBudget(january, januaryOverall);
                budgets.setCategoryBudget(january, foodId, januaryFood);
            }

            try (SupportSQLiteOpenHelper helper = CashyyDatabaseFactory.create(context, databaseName)) {
                BudgetService budgets = new BudgetService(new BudgetPersistenceSQLite(helper));

                assertEquals(decemberOverall, budgets.getOverallBudget(december));
                assertEquals(januaryOverall, budgets.getOverallBudget(january));
                assertEquals(decemberFood, budgets.getCategoryBudgets(december).get(foodId));
                assertEquals(januaryFood, budgets.getCategoryBudgets(january).get(foodId));

                budgets.removeCategoryBudget(december, foodId);

                assertTrue(budgets.getCategoryBudgets(december).isEmpty());
                assertEquals(decemberOverall, budgets.getOverallBudget(december));
                assertEquals(januaryFood, budgets.getCategoryBudgets(january).get(foodId));
            }
        } finally {
            context.deleteDatabase(databaseName);
        }
    }

    @Test
    public void testCategoryDeletion_WhenBudgeted_ThenFreesAllocationAndPreservesHistory() {
        Context context = ApplicationProvider.getApplicationContext();
        YearMonth month = YearMonth.of(2026, 12);
        try (SupportSQLiteOpenHelper helper = CashyyDatabaseFactory.create(context, null)) {
            CategoryService categories = new CategoryService(new CategoryPersistenceSQLite(helper));
            BudgetService budgets = new BudgetService(new BudgetPersistenceSQLite(helper));
            ExpenseService expenses = new ExpenseService(new ExpensePersistenceSQLite(helper));
            Category food = categories.fetchCategoryByName("Food");
            Category transit = categories.fetchCategoryByName("Bus Expenses");
            Expense purchase = expenses.addExpense(new Expense.ExpenseBuilder()
                    .merchant("Campus Lunch")
                    .purchaseDate("2026-12-02")
                    .amount("8.15")
                    .category(food)
                    .build());
            budgets.setOverallBudget(month, new BigDecimal("100.00"));
            budgets.setCategoryBudget(month, food.getId(), new BigDecimal("70.00"));
            budgets.setCategoryBudget(month, transit.getId(), new BigDecimal("30.00"));

            assertTrue(categories.deleteCategory(food.getId()));
            budgets.setOverallBudget(month, new BigDecimal("30.00"));

            assertFalse(budgets.getCategoryBudgets(month).containsKey(food.getId()));
            assertEquals(new BigDecimal("30.00"), budgets.getCategoryBudgets(month).get(transit.getId()));
            assertEquals(food.getId(), expenses.getExpense(purchase.getId()).getCategory().getId());
            assertEquals("Food", expenses.getExpense(purchase.getId()).getCategory().getName());
        }
    }

    @Test
    public void testPreviouslyDeletedCategory_WhenLegacyBudgetRemains_ThenIgnoresAllocation() {
        Context context = ApplicationProvider.getApplicationContext();
        YearMonth month = YearMonth.of(2026, 12);
        try (SupportSQLiteOpenHelper helper = CashyyDatabaseFactory.create(context, null)) {
            BudgetService budgets = new BudgetService(new BudgetPersistenceSQLite(helper));
            helper.getWritableDatabase().execSQL(
                    "INSERT INTO " + CashyySQL.TABLE_BUDGETS + " (month, category_id, amount) VALUES (?, ?, ?)",
                    new Object[]{month.toString(), Long.MAX_VALUE, "100.00"});

            budgets.setOverallBudget(month, new BigDecimal("30.00"));

            assertTrue(budgets.getCategoryBudgets(month).isEmpty());
            assertEquals(new BigDecimal("30.00"), budgets.getOverallBudget(month));
        }
    }
}
