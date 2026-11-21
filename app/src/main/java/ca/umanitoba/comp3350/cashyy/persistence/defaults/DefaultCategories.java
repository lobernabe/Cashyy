package ca.umanitoba.comp3350.cashyy.persistence.defaults;

import ca.umanitoba.comp3350.cashyy.objects.Category;

import java.util.Arrays;
import java.util.List;

/**
 * Initial data, used only when creating a store; never a fixed UI catalogue.
 */
public final class DefaultCategories {

    /**
     * Utility class providing initial choices for new stores.
     */
    private DefaultCategories() {
    }

    /**
     * Returns fresh initial values; call only while creating a store.
     */
    public static List<Category> create() {
        return Arrays.asList(
                new Category.CategoryBuilder().name("Food").build(),
                new Category.CategoryBuilder().name("Transportation").build(),
                new Category.CategoryBuilder().name("Shopping").build(),
                new Category.CategoryBuilder().name("Entertainment").build(),
                new Category.CategoryBuilder().name("Bills").build(),
                new Category.CategoryBuilder().name("Health").build(),
                new Category.CategoryBuilder().name("Education").build(),
                new Category.CategoryBuilder().name("Other").build(),
                new Category.CategoryBuilder().name("Uni Expenses").build(),
                new Category.CategoryBuilder().name("Bus Expenses").build(),
                new Category.CategoryBuilder().name("Books Expenses").build()
        );
    }
}
