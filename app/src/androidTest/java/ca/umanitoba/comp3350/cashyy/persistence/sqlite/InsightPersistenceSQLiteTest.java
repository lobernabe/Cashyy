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
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.YearMonth;
import java.util.UUID;

import ca.umanitoba.comp3350.cashyy.business.CategoryService;
import ca.umanitoba.comp3350.cashyy.business.ExpenseService;
import ca.umanitoba.comp3350.cashyy.business.InsightService;
import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.objects.SpendingSummary;
import ca.umanitoba.comp3350.cashyy.objects.SpendingSummary.CategorySpending;

/**
 * Exercises spending insights with real SQLite storage.
 */
@RunWith(AndroidJUnit4.class)
public class InsightPersistenceSQLiteTest {
    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-11-18T12:00:00Z"), ZoneOffset.UTC);

    /**
     * Summarizes two calendar months from expenses stored in SQLite.
     */
    @Test
    public void testStoredExpenses_WhenSummarized_ThenTotalsAndCategoryChangesMatch() {
        Context context = ApplicationProvider.getApplicationContext();
        try (SupportSQLiteOpenHelper databaseHelper = CashyyDatabaseFactory.create(context, null)) {
            ExpenseService expenseService =
                    new ExpenseService(new ExpensePersistenceSQLite(databaseHelper));
            CategoryService categoryService =
                    new CategoryService(new CategoryPersistenceSQLite(databaseHelper));
            Category shopping = categoryService.fetchCategoryByName("Shopping");

            clearExpenses(expenseService);
            expenseService.addExpense(expense("October Shopping", "20.00",
                    "2026-10-10", shopping));
            expenseService.addExpense(expense("November Shopping", "30.00",
                    "2026-11-15", shopping));
            expenseService.addExpense(expense("Outside Range", "100.00",
                    "2026-09-30", shopping));

            SpendingSummary summary =
                    new InsightService(expenseService, categoryService, CLOCK).getSummary();

            assertEquals(new BigDecimal("30.00"), summary.getCurrentTotal());
            assertEquals(new BigDecimal("20.00"), summary.getPreviousTotal());
            assertEquals(new BigDecimal("10.00"), summary.getDifference());
            assertEquals(YearMonth.of(2026, 11), summary.getCurrentMonth());
            assertEquals(YearMonth.of(2026, 10), summary.getPreviousMonth());
            CategorySpending spending = spendingFor(summary, shopping);
            assertEquals("Shopping", spending.name());
            assertEquals(new BigDecimal("30.00"), spending.currentTotal());
            assertEquals(new BigDecimal("20.00"), spending.previousTotal());
            assertEquals(0, new BigDecimal("50.0").compareTo(spending.percentageChange()));
        }
    }

    /**
     * Reports new spending as a null percentage and includes custom categories.
     */
    @Test
    public void testCustomCategory_WhenSummarizedAfterReopening_ThenPreservesNameAndChange() {
        Context context = ApplicationProvider.getApplicationContext();
        String databaseName = "insight-reopen-" + UUID.randomUUID() + ".db";
        long expenseId;

        try {
            try (SupportSQLiteOpenHelper databaseHelper =
                         CashyyDatabaseFactory.create(context, databaseName)) {
                ExpenseService expenseService =
                        new ExpenseService(new ExpensePersistenceSQLite(databaseHelper));
                CategoryService categoryService =
                        new CategoryService(new CategoryPersistenceSQLite(databaseHelper));
                Category petSupplies = categoryService.addCategory(
                        new Category.CategoryBuilder().name("Pet Supplies").build());

                clearExpenses(expenseService);

                Expense stored = expenseService.addExpense(expense(
                        "Pet Store", "25.00", "2026-11-05", petSupplies));
                expenseId = stored.getId();
            }

            try (SupportSQLiteOpenHelper databaseHelper =
                         CashyyDatabaseFactory.create(context, databaseName)) {
                ExpenseService reopenedExpenses =
                        new ExpenseService(new ExpensePersistenceSQLite(databaseHelper));
                CategoryService reopenedCategories =
                        new CategoryService(new CategoryPersistenceSQLite(databaseHelper));
                InsightService reopenedInsights =
                        new InsightService(reopenedExpenses, reopenedCategories, CLOCK);
                SpendingSummary summary = reopenedInsights.getSummary();

                Expense stored = reopenedExpenses.getExpense(expenseId);
                CategorySpending spending = spendingFor(summary, stored.getCategory());
                assertEquals(new BigDecimal("25.00"), summary.getCurrentTotal());
                assertEquals("Pet Supplies", spending.name());
                assertEquals(new BigDecimal("25.00"), spending.currentTotal());
                assertEquals(new BigDecimal("0.00"), summary.getPreviousTotal());
                assertNull(spending.percentageChange());
            }
        } finally {
            context.deleteDatabase(databaseName);
        }
    }

    /**
     * A newly added category appears before the first expense uses it.
     */
    @Test
    public void testNewCategoryWithoutExpenses_WhenSummarized_ThenShowsZeroSpending() {
        Context context = ApplicationProvider.getApplicationContext();
        try (SupportSQLiteOpenHelper databaseHelper = CashyyDatabaseFactory.create(context, null)) {
            ExpenseService expenseService =
                    new ExpenseService(new ExpensePersistenceSQLite(databaseHelper));
            CategoryService categoryService =
                    new CategoryService(new CategoryPersistenceSQLite(databaseHelper));
            InsightService insights = new InsightService(expenseService, categoryService, CLOCK);
            int initialCount = insights.getSummary().getSpendingByCategory().size();
            Category transport = categoryService.addCategory(
                    new Category.CategoryBuilder().name("Bike parts").build());

            SpendingSummary summary = insights.getSummary();

            assertEquals(initialCount + 1, summary.getSpendingByCategory().size());

            assertTrue("The new category should appear without expenses",
                    summary.getSpendingByCategory().stream()
                            .anyMatch(row -> row.categoryId() == transport.getId()));
            CategorySpending spending = spendingFor(summary, transport);
            assertEquals(new BigDecimal("0.00"), spending.currentTotal());
            assertEquals(new BigDecimal("0.00"), spending.previousTotal());
        }
    }

    /**
     * A category deletion updates the breakdown while retaining the expense and its total.
     */
    @Test
    public void testDeletedCategory_WhenSummarizingStoredExpense_ThenOmitsRowAndKeepsTotal() {
        Context context = ApplicationProvider.getApplicationContext();
        try (SupportSQLiteOpenHelper databaseHelper = CashyyDatabaseFactory.create(context, null)) {
            ExpenseService expenseService =
                    new ExpenseService(new ExpensePersistenceSQLite(databaseHelper));
            CategoryService categoryService =
                    new CategoryService(new CategoryPersistenceSQLite(databaseHelper));
            Category temporary = categoryService.addCategory(
                    new Category.CategoryBuilder().name("Temporary").build());

            Expense stored = expenseService.addExpense(expense(
                    "Current Purchase", "12.50", "2026-11-08", temporary));
            InsightService insights = new InsightService(expenseService, categoryService, CLOCK);
            assertEquals(new BigDecimal("12.50"), spendingFor(insights.getSummary(), temporary).currentTotal());
            assertTrue(categoryService.deleteCategory(temporary.getId()));

            SpendingSummary summary = insights.getSummary();

            assertFalse("The deleted category should disappear from Insights",
                    summary.getSpendingByCategory().stream()
                            .anyMatch(row -> row.categoryId() == temporary.getId()));
            assertEquals(new BigDecimal("12.50"), summary.getCurrentTotal());
            assertEquals("Temporary", expenseService.getExpense(stored.getId()).getCategory().getName());
        }
    }

    /**
     * Finds spending for a stored category by its ID.
     */
    private CategorySpending spendingFor(SpendingSummary summary, Category category) {
        return summary.getSpendingByCategory().stream()
                .filter(row -> row.categoryId() == category.getId())
                .findFirst()
                .orElseThrow();
    }

    /**
     * Removes seeded purchases before isolated summary tests.
     */
    private void clearExpenses(ExpenseService expenseService) {
        for (Expense expense : expenseService.getExpenses()) {
            expenseService.deleteExpense(expense.getId());
        }
    }

    /**
     * Builds a valid purchase for a stored category.
     */
    private Expense expense(String merchant, String amount,
                            String purchaseDate, Category category) {
        return new Expense.ExpenseBuilder()
                .merchant(merchant)
                .amount(amount)
                .purchaseDate(purchaseDate)
                .category(category)
                .notes("")
                .build();
    }
}
