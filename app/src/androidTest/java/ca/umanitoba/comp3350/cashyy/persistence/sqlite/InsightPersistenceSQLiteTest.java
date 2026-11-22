package ca.umanitoba.comp3350.cashyy.persistence.sqlite;

import static org.junit.Assert.assertEquals;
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
        String databaseName = "insight-summary-" + UUID.randomUUID() + ".db";

        try {
            try (SupportSQLiteOpenHelper databaseHelper =
                         CashyyDatabaseFactory.create(context, databaseName)) {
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
                        new InsightService(expenseService, CLOCK).getSummary();

                assertEquals(new BigDecimal("30.00"), summary.getCurrentTotal());
                assertEquals(new BigDecimal("20.00"), summary.getPreviousTotal());
                assertEquals(new BigDecimal("10.00"), summary.getDifference());
                assertEquals(YearMonth.of(2026, 11), summary.getCurrentMonth());
                assertEquals(YearMonth.of(2026, 10), summary.getPreviousMonth());
                assertEquals(new BigDecimal("30.00"),
                        summary.getCurrentCategoryTotals().get("SHOPPING"));
                assertEquals(new BigDecimal("20.00"),
                        summary.getPreviousCategoryTotals().get("SHOPPING"));
                assertEquals(0, new BigDecimal("50.0").compareTo(
                        summary.getCategoryPercentageChanges().get("SHOPPING")));
            }
        } finally {
            context.deleteDatabase(databaseName);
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
                InsightService reopenedInsights =
                        new InsightService(reopenedExpenses, CLOCK);
                SpendingSummary summary = reopenedInsights.getSummary();

                assertEquals(expenseId, reopenedExpenses.getExpenses()
                        .get(reopenedExpenses.getExpenses().size() - 1).getId());
                assertEquals(new BigDecimal("25.00"), summary.getCurrentTotal());
                assertEquals(new BigDecimal("25.00"),
                        summary.getCurrentCategoryTotals().get("PET SUPPLIES"));
                assertEquals(new BigDecimal("0.00"), summary.getPreviousTotal());
                assertNull(summary.getCategoryPercentageChanges().get("PET SUPPLIES"));
            }
        } finally {
            context.deleteDatabase(databaseName);
        }
    }

    /**
     * Keeps a deleted category label in the historical expense summary.
     */
    @Test
    public void testDeletedCategory_WhenSummarizingStoredExpense_ThenUsesHistoricalName() {
        Context context = ApplicationProvider.getApplicationContext();
        String databaseName = "insight-deleted-category-" + UUID.randomUUID() + ".db";

        try {
            try (SupportSQLiteOpenHelper databaseHelper =
                         CashyyDatabaseFactory.create(context, databaseName)) {
                ExpenseService expenseService =
                        new ExpenseService(new ExpensePersistenceSQLite(databaseHelper));
                CategoryService categoryService =
                        new CategoryService(new CategoryPersistenceSQLite(databaseHelper));
                Category temporary = categoryService.addCategory(
                        new Category.CategoryBuilder().name("Temporary").build());

                expenseService.addExpense(expense(
                        "Current Purchase", "12.50", "2026-11-08", temporary));
                assertTrue(categoryService.deleteCategory(temporary.getId()));

                SpendingSummary summary =
                        new InsightService(expenseService, CLOCK).getSummary();

                assertEquals(new BigDecimal("12.50"),
                        summary.getCurrentCategoryTotals().get("TEMPORARY"));
            }
        } finally {
            context.deleteDatabase(databaseName);
        }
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
