package ca.umanitoba.comp3350.cashyy.persistence;

import java.util.List;

import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.DuplicateEntryException;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.NullCategoryException;

public interface CategoryPersistence {
    /**
     * Adds an expense category to the store.
     *
     * @throws NullCategoryException    if category is null
     * @throws DuplicateEntryException if a category with the same name is already stored
     */
    void addCategory(Category category);

    /**
     * Returns a list of all categories.
     */
    List<Category> fetchCategories();

    /**
     * Returns a list of all custom categories.
     */
    List<Category> fetchCustomCategories();

    /**
     * Returns a category given its name.
     */
    Category fetchCategory(String name);

    /**
     * Deletes the category with the matching name.
     *
     * @return true if the category was removed, or false if it was not found
     * @throws NullPointerException if category is null
     */
    boolean deleteCategory(Category category);

    /**
     * Updates the category with the matching name.
     *
     * @return true if the category was updated, or false if it was not found
     * @throws DuplicateEntryException if the new name is same matches an existing category name
     * @throws NullPointerException if expense is null
     */
    boolean updateCategory(Category category, String name);

    /**
     * Finds if a category exists given a name.
     *
     * @param name  name of the category to be found.
     * @return      true if exists, false otherwise.
     */
    boolean findCategory(String name);
}
