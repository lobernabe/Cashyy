package ca.umanitoba.comp3350.cashyy.persistence;

import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.DuplicateEntryException;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.StorageException;

import java.util.List;

/**
 * Defines how category choices are stored and retrieved.
 */
public interface CategoryPersistence {

    /**
     * Adds a category and assigns its storage ID if it does not have one yet.
     *
     * @param category the category to store
     * @throws NullPointerException if {@code category} is null
     * @throws DuplicateEntryException if its ID is already stored
     * @throws StorageException if the insert fails
     */
    void addCategory(Category category);

    /**
     * Reads the available category choices.
     *
     * @return a snapshot of stored category choices ordered by ID
     * @throws StorageException if the store cannot be read
     */
    List<Category> fetchCategories();

    /**
     * Looks up a stored category by ID.
     *
     * @param id the category's storage ID
     * @return the category, or {@code null} if the ID is absent
     * @throws StorageException if the store cannot be read
     */
    Category fetchCategory(long id);

    /**
     * Removes a category choice and its budget allocations while preserving
     * existing expenses.
     *
     * @param id the category's storage ID
     * @return {@code true} if the category was removed, or {@code false} if the
     * ID is absent
     * @throws StorageException if the deletion fails
     */
    boolean deleteCategory(long id);

    /**
     * Replaces a stored category's name using the replacement's ID.
     *
     * @param category the replacement category
     * @return {@code true} if the category was updated, or {@code false} if the
     * ID is absent
     * @throws NullPointerException if {@code category} is null
     * @throws StorageException if the update fails
     */
    boolean updateCategory(Category category);
}
