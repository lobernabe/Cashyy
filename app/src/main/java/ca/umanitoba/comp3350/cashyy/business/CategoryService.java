package ca.umanitoba.comp3350.cashyy.business;

import java.util.List;

import ca.umanitoba.comp3350.cashyy.business.exceptions.CategoryAlreadyExistsException;
import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.persistence.CategoryPersistence;

public class CategoryService {
    private final CategoryPersistence persistence;

    public CategoryService(CategoryPersistence persistence) {
        this.persistence = persistence;
    }

    public List<Category> getCategories() {
        return this.persistence.fetchCategories();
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
        Category category = builder.build();
        persistence.addCategory(category);
        return category;
    }
}
