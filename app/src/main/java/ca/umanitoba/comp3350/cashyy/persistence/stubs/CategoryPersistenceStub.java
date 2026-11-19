package ca.umanitoba.comp3350.cashyy.persistence.stubs;

import java.util.ArrayList;
import java.util.List;

import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.persistence.CategoryPersistence;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.DuplicateEntryException;

public class CategoryPersistenceStub implements CategoryPersistence {
    private final List<Category> categories = new ArrayList<>();

    /**
     * Constructor for database stub and adds standard categories
     */
    public CategoryPersistenceStub() {
        this.categories.add(new Category.CategoryBuilder("FOOD").build());
        this.categories.add(new Category.CategoryBuilder("TRANSPORTATION").build());
        this.categories.add(new Category.CategoryBuilder("SHOPPING").build());
        this.categories.add(new Category.CategoryBuilder("ENTERTAINMENT").build());
        this.categories.add(new Category.CategoryBuilder("BILLS").build());
        this.categories.add(new Category.CategoryBuilder("HEALTH").build());
        this.categories.add(new Category.CategoryBuilder("EDUCATION").build());
        this.categories.add(new Category.CategoryBuilder("OTHER").build());
    }

    /**
     * Add a category if it does not exist
     * @param category  category object
     */
    public void addCategory(Category category) {
        if (!findCategory(category.getName())) {
            this.categories.add(category);
        } else {
            throw new DuplicateEntryException();
        }
    }

    /**
     * Get all categories from database
     * @return  list of category objects
     */
    public List<Category> fetchCategories() {
        return categories;
    }

    /**
     * Get all custom categories from database
     * @return  list of custom category objects
     */
    public List<Category> fetchCustomCategories() {
        List<Category> customCategories = new ArrayList<>();

        for (Category category : categories) {
            if (category.isCustom()) {
                customCategories.add(category);
            }
        }
        return customCategories;
    }

    /**
     * Fetch a category given its name.
     * @param name  name of the category to be fetched.
     * @return      category object fetched, null if it does not exist.
     */
    public Category fetchCategory(String name) {
        Category found = null;

        for (Category category : this.categories) {
            if (category.getName().equalsIgnoreCase(name)) {
                found = category;
            }
        }
        return found;
    }

    public boolean deleteCategory(Category category) {
        categories.remove(category);
        return !categories.contains(category);
    }

    public boolean updateCategory(Category selectedCategory, String newName) {
        categories.get(categories.indexOf(selectedCategory)).setName(newName);
        return true;
    }

    /**
     * Find if a category with a given name exists.
     * @param name  name of the category to be found.
     * @return      true if category found, false otherwise.
     */
    public boolean findCategory(String name) {
        boolean found = false;
        for (Category category : this.categories) {
            if (category.getName().equalsIgnoreCase(name)) {
                found = true;
                break;
            }
        }
        return found;
    }
}
