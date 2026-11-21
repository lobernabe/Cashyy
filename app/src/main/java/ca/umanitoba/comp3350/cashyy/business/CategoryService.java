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
     * Finds a category name for form input; storage identity remains the
     * category ID.
     */
    public Category fetchCategoryByName(String name) {
        Objects.requireNonNull(name, "Category name must not be null.");

        Category matchingCategory = null;
        Iterator<Category> categoryIterator = categoryPersistence.fetchCategories().iterator();
        while (categoryIterator.hasNext() && matchingCategory == null) {
            Category candidate = categoryIterator.next();
            if (candidate.getName().equalsIgnoreCase(name)) {
                matchingCategory = candidate;
            }
        }

        return matchingCategory;
    }

    /**
     * Removes a stored category choice without deleting historical purchases.
     */
    public boolean deleteCategory(Category category) {
        Objects.requireNonNull(category, "Category must not be null.");

        return categoryPersistence.deleteCategory(category);
    }

    /**
     * Persists the replacement category by ID after checking name conflicts.
     */
    public boolean updateCategory(Category category) {
        Objects.requireNonNull(category, "Category must not be null.");

        for (Category storedCategory : categoryPersistence.fetchCategories()) {
            if (storedCategory.getId() != category.getId() && storedCategory.getName().equalsIgnoreCase(category.getName())) {
                throw new CategoryAlreadyExistsException();
            }
        }
        return categoryPersistence.updateCategory(category);
    }

    /**
     * Saves a built category and returns it with its storage identity.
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
