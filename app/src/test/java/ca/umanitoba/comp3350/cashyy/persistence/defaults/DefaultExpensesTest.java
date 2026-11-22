package ca.umanitoba.comp3350.cashyy.persistence.defaults;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import ca.umanitoba.comp3350.cashyy.objects.Category;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests the requirements for creating sample expenses.
 */
public class DefaultExpensesTest {

    /**
     * Reports the required name when a sample expense has no seeded category.
     */
    @Test
    public void testRequiredCategory_WhenMissingFromSeedData_ThenReportsItsName() {
        List<Category> categories = new ArrayList<>(DefaultCategories.create());
        categories.removeIf(category -> category.getName().equals("Books Expenses"));

        IllegalStateException failure = assertThrows(
                IllegalStateException.class, () -> DefaultExpenses.create(categories));

        assertEquals("Missing default category: Books Expenses", failure.getMessage());
    }
}
