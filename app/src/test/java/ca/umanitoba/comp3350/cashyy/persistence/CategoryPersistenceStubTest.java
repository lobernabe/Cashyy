package ca.umanitoba.comp3350.cashyy.persistence;

import static org.junit.Assert.*;

import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.DuplicateEntryException;
import ca.umanitoba.comp3350.cashyy.persistence.stubs.CategoryPersistenceStub;

import org.junit.Test;

import java.util.List;

/**
 * Category persistence identifies records only by ID; business owns name
 * conflicts.
 */
public class CategoryPersistenceStubTest {

    /**
     * A rename keeps the same ID available for lookup and deletion.
     */
    @Test
    public void testRenamedCategory_WhenDeletingById_ThenRemovesStoredRecord() {
        CategoryPersistenceStub store = new CategoryPersistenceStub();
        Category saved = new Category.CategoryBuilder().name("Travel").build();
        store.addCategory(saved);
        Category renamed = saved.toBuilder().name("Holidays").build();
        assertTrue(store.updateCategory(renamed));
        assertSame(renamed, store.fetchCategory(saved.getId()));
        assertEquals("Travel", saved.getName());
        assertTrue(store.deleteCategory(saved.getId()));
        assertNull(store.fetchCategory(saved.getId()));
        assertFalse(store.updateCategory(renamed));
        assertFalse(store.deleteCategory(saved.getId()));
    }

    /**
     * Explicit IDs advance the sequence, and snapshots are ordered by ID.
     */
    @Test
    public void testExplicitCategoryIds_WhenAddingOutOfOrder_ThenKeepsOrderAndAdvancesSequence() {
        CategoryPersistenceStub store = new CategoryPersistenceStub();
        List<Category> defaults = store.fetchCategories();
        long lastDefaultId = defaults.get(defaults.size() - 1).getId();
        Category later = new Category.CategoryBuilder().name("Later").id(lastDefaultId + 10).build();
        Category earlier = new Category.CategoryBuilder().name("Earlier").id(lastDefaultId + 5).build();
        Category generated = new Category.CategoryBuilder().name("Generated").build();

        store.addCategory(later);
        store.addCategory(earlier);
        store.addCategory(generated);

        assertEquals(later.getId() + 1, generated.getId());
        List<Category> snapshot = store.fetchCategories();
        assertEquals(List.of(earlier, later, generated), snapshot.subList(snapshot.size() - 3, snapshot.size()));
        snapshot.clear();
        assertSame(generated, store.fetchCategory(generated.getId()));
    }

    /**
     * Same-name records may be added or renamed independently at this storage
     * boundary.
     */
    @Test
    public void testSameName_WhenAddingOrRenaming_ThenKeepsDistinctIds() {
        CategoryPersistenceStub store = new CategoryPersistenceStub();
        Category first = new Category.CategoryBuilder().name("Travel").build();
        Category second = new Category.CategoryBuilder().name("Travel").build();
        store.addCategory(first);
        store.addCategory(second);
        assertNotEquals(first.getId(), second.getId());
        assertTrue(store.updateCategory(second.toBuilder().name("Food").build()));
        assertEquals("Travel", store.fetchCategory(first.getId()).getName());
        assertEquals("Food", store.fetchCategory(second.getId()).getName());
        assertThrows(
                DuplicateEntryException.class,
                ()
                -> store.addCategory(
                        new Category.CategoryBuilder().name("Different name")
                                .id(first.getId())
                                .build()));
    }
}
