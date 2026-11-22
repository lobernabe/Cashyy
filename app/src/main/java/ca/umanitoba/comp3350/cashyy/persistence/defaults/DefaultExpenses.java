package ca.umanitoba.comp3350.cashyy.persistence.defaults;

import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.objects.Expense;

import java.util.Arrays;
import java.util.List;

/**
 * Fresh default records shared by real and fake storage.
 */
public final class DefaultExpenses {

    /**
     * Utility class providing fresh seed purchases for new stores.
     */
    private DefaultExpenses() {
    }

    /**
     * Creates the sample purchases using the categories already seeded in the
     * store.
     */
    public static List<Expense> create(List<Category> categories) {
        return Arrays.asList(
                new Expense.ExpenseBuilder()
                        .merchant("Campus Cafe")
                        .amount("8.50")
                        .purchaseDate("2026-10-01")
                        .category(findCategory(categories, "Uni Expenses"))
                        .notes("Sample lunch")
                        .build(),
                new Expense.ExpenseBuilder()
                        .merchant("Winnipeg Transit")
                        .amount("3.60")
                        .purchaseDate("2026-10-02")
                        .category(findCategory(categories, "Bus Expenses"))
                        .notes("Sample bus fare")
                        .build(),
                new Expense.ExpenseBuilder()
                        .merchant("Campus Bookstore")
                        .amount("24.95")
                        .purchaseDate("2026-10-03")
                        .category(findCategory(categories, "Books Expenses"))
                        .notes("Sample course supplies")
                        .build()
        );
    }

    /**
     * Resolves a sample purchase's category from the shared seed list.
     */
    private static Category findCategory(List<Category> categories, String name) {
        return categories.stream()
                .filter(category -> category.getName().equals(name))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing default category: " + name));
    }
}
