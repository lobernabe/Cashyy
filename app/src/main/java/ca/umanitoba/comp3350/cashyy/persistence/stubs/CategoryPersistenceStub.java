package ca.umanitoba.comp3350.cashyy.persistence.stubs;

import java.util.ArrayList;
import java.util.List;

import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.persistence.CategoryPersistence;

public class CategoryPersistenceStub implements CategoryPersistence {
    private final List<Category> categories = new ArrayList<>();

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

    public void addCategory(Category category) {

    }

    public List<Category> fetchCategories() {
        return categories;
    }

    public boolean deleteCategory(Category category) {
        return true;
    }

    public boolean updateCategory(Category category) {
        return true;
    }
}
