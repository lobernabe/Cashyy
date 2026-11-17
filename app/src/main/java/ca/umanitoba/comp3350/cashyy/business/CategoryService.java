package ca.umanitoba.comp3350.cashyy.business;

import java.util.List;

import ca.umanitoba.comp3350.cashyy.business.exceptions.CategoryAlreadyExistsException;
import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidCategoryNameException;
import ca.umanitoba.comp3350.cashyy.persistence.CategoryPersistence;

public class CategoryService {
    private final CategoryPersistence persistence;

    public CategoryService(CategoryPersistence persistence) {
        this.persistence = persistence;
    }

    public List<Category> getCategories() {
        return this.persistence.fetchCategories();
    }

    public List<Category> getCustomCategories() {
        return this.persistence.fetchCustomCategories();
    }

    /**
     * Finds if a category with given name exists.
     *
     * @param name      name of the category to be found.
     * @return          true if category found, false otherwise.
     */
    public boolean findCategory(String name) {
        return persistence.findCategory(name);
    }

    /**
     * Fetch a category from database given a category's name
     * @param name  name of the category to be fetched.
     * @return      category object
     */
    public Category fetchCategory(String name) {
        return persistence.fetchCategory(name);
    }

    /**
     * Deletes the category with the matching name.
     *
     * @return true if the category was removed, or false if it was not found
     * @throws NullPointerException if category is null
     */
    public boolean deleteCategory(Category category) {
        // REAL DATABASE SHOULD ALSO UPDATE THE EXPENSE WITH THIS CATEGORY
        return persistence.deleteCategory(category);
    }

    /**
     * Deletes the category with the matching name.
     *
     * @return true if the category was removed, or false if it was not found
     * @throws NullPointerException if category is null
     */
    public boolean updateCategory(Category selectedCategory, String name) {
        // REAL DATABASE SHOULD ALSO UPDATE THE EXPENSE WITH THIS CATEGORY
        if (persistence.findCategory(name)) {
            throw new CategoryAlreadyExistsException();
        }
        if (name.trim().isEmpty()) {
            throw new InvalidCategoryNameException();
        }
        return persistence.updateCategory(selectedCategory, name);
    }

    /**
     * Creates a new Category object using the given name for a custom category.
     *
     * @param categoryName  name of new category
     * @return              new Category object created
     */
    public Category createCustomCategory(String categoryName) throws CategoryAlreadyExistsException {
        if (persistence.findCategory(categoryName)) {
            throw new CategoryAlreadyExistsException();
        }
        Category.CategoryBuilder builder = new Category.CategoryBuilder(categoryName);
        builder = builder.isCustom(true);
        Category category = builder.build();
        persistence.addCategory(category);
        return category;
    }
}
