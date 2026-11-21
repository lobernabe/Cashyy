package ca.umanitoba.comp3350.cashyy.persistence;

import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.DuplicateEntryException;

import java.util.List;

/** Defines how category choices are stored and retrieved. */
public interface CategoryPersistence {

    /**
     * Adds a category and assigns its storage ID if it does not have one yet.
     *
     * @throws NullPointerException if category is null
     * @throws DuplicateEntryException if a category with the same ID is already
     * stored
     */
    void addCategory(Category category);

    /**
     * Returns a snapshot of stored category choices ordered by ID.
     */
    List<Category> fetchCategories();

    /**
     * Returns the category with this storage ID, or null when it is absent.
     */
    Category fetchCategory(long id);

    /**
     * Deletes the category with the matching storage ID.
     *
     * @return true if the category was removed, or false if it was not found
     * @throws NullPointerException if category is null
     */
    boolean deleteCategory(Category category);

    /**
     * Updates the category with the matching storage ID.
     *
     * @return true if the category was updated, or false if it was not found
     * @throws NullPointerException if category is null
     */
    boolean updateCategory(Category category);
}
