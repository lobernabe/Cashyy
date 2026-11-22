package ca.umanitoba.comp3350.cashyy.business;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import ca.umanitoba.comp3350.cashyy.business.exceptions.CategoryAlreadyExistsException;
import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.persistence.CategoryPersistence;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.StorageException;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Business name rules use category snapshots; persistence identifies records by
 * ID.
 */
public class CategoryServiceTest {

    /**
     * Domain names keep their supplied capitalization and spacing.
     */
    @Test
    public void testName_WhenCreating_ThenPreservesSuppliedText() {
        CategoryPersistence mockCategoryPersistence = mock(CategoryPersistence.class);
        Category draft = new Category.CategoryBuilder().name("  eBooks  ").build();

        Category category = new CategoryService(mockCategoryPersistence).addCategory(draft);

        assertSame(draft, category);
        assertEquals("  eBooks  ", category.getName());
        verify(mockCategoryPersistence).addCategory(category);
    }

    /**
     * Name conflicts are rejected by business before writes, including
     * names that differ only in case or surrounding spaces.
     */
    @Test
    public void testDuplicateName_WhenCreatingOrRenaming_ThenNeverWrites() {
        CategoryPersistence mockCategoryPersistence = mock(CategoryPersistence.class);
        Category food = new Category.CategoryBuilder().name("Food").id(1).build();
        when(mockCategoryPersistence.fetchCategories()).thenReturn(Collections.singletonList(food));
        CategoryService categoryService = new CategoryService(mockCategoryPersistence);
        assertThrows(
                CategoryAlreadyExistsException.class,
                () -> categoryService.addCategory(new Category.CategoryBuilder().name(" food ").build()));
        assertThrows(
                CategoryAlreadyExistsException.class,
                ()
                -> categoryService.updateCategory(
                        new Category.CategoryBuilder().name(" FOOD ").id(2).build()));
        verify(mockCategoryPersistence, never()).addCategory(any());
        verify(mockCategoryPersistence, never()).updateCategory(any());
    }

    /**
     * Renaming the same stored identity does not conflict with itself.
     */
    @Test
    public void testSameIdentity_WhenRenamingCapitalization_ThenAllowsUpdate() {
        CategoryPersistence mockCategoryPersistence = mock(CategoryPersistence.class);
        Category saved = new Category.CategoryBuilder().name("eBooks").id(5).build();
        Category renamed = saved.toBuilder().name("EBooks").build();
        Category other = new Category.CategoryBuilder().name("Travel").id(6).build();
        when(mockCategoryPersistence.fetchCategories())
                .thenReturn(Arrays.asList(saved, other));
        when(mockCategoryPersistence.updateCategory(renamed)).thenReturn(true);
        assertTrue(new CategoryService(mockCategoryPersistence).updateCategory(renamed));
    }

    /**
     * Every other identity participates in duplicate validation, even if the
     * first match is self.
     */
    @Test
    public void testOtherIdentityWithSameName_WhenRenaming_ThenRejectsConflict() {
        CategoryPersistence mockCategoryPersistence = mock(CategoryPersistence.class);
        Category first = new Category.CategoryBuilder().name("Travel").id(5).build();
        Category second = new Category.CategoryBuilder().name("Travel").id(6).build();
        when(mockCategoryPersistence.fetchCategories()).thenReturn(Arrays.asList(first, second));
        assertThrows(
                CategoryAlreadyExistsException.class,
                () -> new CategoryService(mockCategoryPersistence).updateCategory(first.toBuilder().build()));
        verify(mockCategoryPersistence, never()).updateCategory(any());
    }

    /**
     * Reads category choices in store order, looks up names, and deletes by ID.
     */
    @Test
    public void testStoredResults_WhenReadingAndDeleting_ThenPreservesFoundAndMissingResults() {
        CategoryPersistence mockCategoryPersistence = mock(CategoryPersistence.class);
        Category saved = new Category.CategoryBuilder().name("Travel").id(5).build();
        Category other = new Category.CategoryBuilder().name("Books").id(6).build();
        List<Category> storedChoices = Arrays.asList(saved, other);
        when(mockCategoryPersistence.fetchCategories()).thenReturn(storedChoices);
        when(mockCategoryPersistence.deleteCategory(saved.getId())).thenReturn(true, false);
        CategoryService categoryService = new CategoryService(mockCategoryPersistence);
        assertEquals(storedChoices, categoryService.getCategories());
        assertSame(saved, categoryService.fetchCategoryByName(" travel "));
        assertNull(categoryService.fetchCategoryByName("Missing"));
        assertTrue(categoryService.deleteCategory(saved.getId()));
        assertFalse(categoryService.deleteCategory(saved.getId()));
    }

    /**
     * Store failures pass through directly with their diagnostic cause.
     */
    @Test
    public void testUnavailableStore_WhenReading_ThenPreservesDiagnosticFailure() {
        CategoryPersistence mockCategoryPersistence = mock(CategoryPersistence.class);
        StorageException failure
                = new StorageException("Cannot read categories", null);
        when(mockCategoryPersistence.fetchCategories()).thenThrow(failure);
        assertSame(
                failure,
                assertThrows(
                        StorageException.class,
                        () -> new CategoryService(mockCategoryPersistence).getCategories()));
    }

    /**
     * Null collaborators and records violate public method preconditions.
     */
    @Test
    public void testNullDependencyOrRecord_WhenCallingService_ThenRejectsProgrammingError() {
        assertThrows(NullPointerException.class, () -> new CategoryService(null));
        CategoryService categoryService = new CategoryService(mock(CategoryPersistence.class));
        assertThrows(NullPointerException.class, () -> categoryService.fetchCategoryByName(null));
        assertThrows(NullPointerException.class, () -> categoryService.updateCategory(null));
        assertThrows(NullPointerException.class, () -> categoryService.addCategory(null));
    }
}
