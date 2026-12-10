package ca.umanitoba.comp3350.cashyy.business;

import ca.umanitoba.comp3350.cashyy.business.exceptions.CategoryAlreadyExistsException;
import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.persistence.CategoryPersistence;

import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/**
 * Validates category changes through the injected category store.
 */
public final class CategoryService {

    private final CategoryPersistence categoryPersistence;

    /**
     * Creates a service using the supplied category store.
     */
    public CategoryService(CategoryPersistence categoryPersistence) {
        Objects.requireNonNull(categoryPersistence, "Category persistence must not be null.");

        this.categoryPersistence = categoryPersistence;
    }

    /**
     * Returns the current category choices from storage.
     */
    public List<Category> getCategories() {
        return categoryPersistence.fetchCategories();
    }

    /**
     * Finds the first stored category whose name matches, ignoring case and
     * surrounding spaces.
     *
     * @param name the category name to match
     * @return the matching category, or {@code null} when no name matches
     * @throws NullPointerException if {@code name} is null
     */
    public Category fetchCategoryByName(String name) {
        Objects.requireNonNull(name, "Category name must not be null.");

        String requestedName = name.trim();
        Category matchingCategory = null;
        Iterator<Category> categoryIterator = categoryPersistence.fetchCategories().iterator();
        while (categoryIterator.hasNext() && matchingCategory == null) {
            Category candidate = categoryIterator.next();
            if (candidate.getName().trim().equalsIgnoreCase(requestedName)) {
                matchingCategory = candidate;
            }
        }

        return matchingCategory;
    }

    /**
     * Removes a category choice and its budget allocations while preserving
     * existing expenses.
     *
     * @param id the category's storage ID
     * @return {@code true} if the category was removed, or {@code false} if the
     * ID is absent
     */
    public boolean deleteCategory(long id) {
        return categoryPersistence.deleteCategory(id);
    }

    /**
     * Checks for name conflicts before updating the category by ID. The
     * comparison ignores case and surrounding spaces.
     *
     * @param category the replacement category
     * @return {@code true} if the category was updated, or {@code false} if the
     * ID is absent
     * @throws CategoryAlreadyExistsException if another category uses the
     * requested name
     */
    public boolean updateCategory(Category category) {
        Objects.requireNonNull(category, "Category must not be null.");

        String requestedName = category.getName().trim();
        for (Category storedCategory : categoryPersistence.fetchCategories()) {
            if (storedCategory.getId() != category.getId() && storedCategory.getName().trim().equalsIgnoreCase(requestedName)) {
                throw new CategoryAlreadyExistsException();
            }
        }
        return categoryPersistence.updateCategory(category);
    }

    /**
     * Saves a category after checking for a name conflict, ignoring case and
     * surrounding spaces.
     *
     * @param category the category to store
     * @return the supplied category with its storage ID
     * @throws CategoryAlreadyExistsException if a stored category uses the
     * requested name
     */
    public Category addCategory(Category category) {
        Objects.requireNonNull(category, "Category must not be null.");

        if (fetchCategoryByName(category.getName()) != null) {
            throw new CategoryAlreadyExistsException();
        }

        categoryPersistence.addCategory(category);
        return category;
    }
}
