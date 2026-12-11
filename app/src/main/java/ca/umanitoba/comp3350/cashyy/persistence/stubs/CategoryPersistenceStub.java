package ca.umanitoba.comp3350.cashyy.persistence.stubs;

import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.persistence.CategoryPersistence;
import ca.umanitoba.comp3350.cashyy.persistence.defaults.DefaultCategories;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.DuplicateEntryException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Instance-owned category store for isolated JVM fixtures.
 */
public final class CategoryPersistenceStub implements CategoryPersistence {

    private final List<Category> categories = new ArrayList<>();
    private final BudgetPersistenceStub budgets;
    private long nextId = 1;

    /**
     * Creates an isolated store with fresh initial categories and a local ID
     * sequence.
     */
    public CategoryPersistenceStub() {
        this(null);
    }

    public CategoryPersistenceStub(BudgetPersistenceStub budgets) {
        this.budgets = budgets;
        for (Category item : DefaultCategories.create()) {
            addCategory(item);
        }
    }

    /**
     * Inserts a category and assigns a storage identity when it is new.
     */
    @Override
    public void addCategory(Category category) {
        Objects.requireNonNull(category, "Category must not be null.");

        if (findCategoryIndex(category.getId()) >= 0) {
            throw new DuplicateEntryException();
        }
        if (category.getId() == 0) {
            category.assignId(nextId);
        }
        nextId = Math.max(nextId, category.getId() + 1);
        categories.add(category);
    }

    /**
     * Returns a snapshot of stored category choices.
     */
    @Override
    public List<Category> fetchCategories() {
        List<Category> snapshot = new ArrayList<>(categories);
        snapshot.sort(Comparator.comparingLong(Category::getId));
        return snapshot;
    }

    /**
     * Returns the category with the supplied storage ID, or null if it is
     * absent.
     */
    @Override
    public Category fetchCategory(long id) {
        int index = findCategoryIndex(id);
        return index >= 0 ? categories.get(index) : null;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean deleteCategory(long id) {
        int index = findCategoryIndex(id);
        boolean removed = index >= 0;
        if (removed) {
            categories.remove(index);
            if (budgets != null) {
                budgets.deleteBudgetsForCategory(id);
            }
        }
        return removed;
    }

    /**
     * Replaces the category with the matching ID and leaves earlier snapshots
     * intact.
     */
    @Override
    public boolean updateCategory(Category category) {
        Objects.requireNonNull(category, "Category must not be null.");

        int index = findCategoryIndex(category.getId());
        boolean updated = index >= 0;
        if (updated) {
            categories.set(index, category);
        }
        return updated;
    }

    /**
     * Finds a stored identity without depending on the caller's potentially
     * stale name.
     */
    private int findCategoryIndex(long id) {
        int index = 0;
        while (index < categories.size() && categories.get(index).getId() != id) {
            index++;
        }
        return index < categories.size() ? index : -1;
    }
}
