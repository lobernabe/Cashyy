package ca.umanitoba.comp3350.cashyy.objects;

import static org.junit.Assert.*;

import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidCategoryNameException;

import org.junit.Test;

/**
 * Category builder validation and storage identity, independently of Android.
 */
public class CategoryTest {

    /**
     * Invalid supplied names fail before an object can be built.
     */
    @Test
    public void testInvalidNames_WhenBuildingOrRenaming_ThenRejectsImmediately() {
        Category category = new Category.CategoryBuilder().name("eBooks").build();
        for (String name : new String[]{null, "", " "}) {
            assertThrows(InvalidCategoryNameException.class, () -> new Category.CategoryBuilder().name(name));
            assertThrows(InvalidCategoryNameException.class, () -> category.toBuilder().name(name));
        }
        assertThrows(InvalidCategoryNameException.class, new Category.CategoryBuilder().id(12)::build);
        assertEquals("eBooks", category.getName());
    }

    /**
     * Renaming a copy preserves its identity and the original category
     * snapshot.
     */
    @Test
    public void testSavedCategory_WhenCopiedAndRenamed_ThenKeepsIdAndOriginalName() {
        Category original = new Category.CategoryBuilder().name("Travel").id(12).build();

        Category copy = original.toBuilder().build();
        Category renamed = original.toBuilder().name("  Holidays  ").build();

        assertEquals(original.getId(), renamed.getId());
        assertEquals(original.getName(), copy.getName());
        assertEquals("Travel", original.getName());
        assertEquals("  Holidays  ", renamed.getName());
    }

    /**
     * IDs identify stored categories; spelling and object equality do not
     * allocate identity.
     */
    @Test
    public void testStorageIdentity_WhenAssigned_ThenCannotBeReassigned() {
        Category category = new Category.CategoryBuilder().name("eBooks").build();
        assertThrows(IllegalStateException.class, () -> category.assignId(0));
        assertEquals(0, category.getId());
        category.assignId(12);
        assertEquals(12, category.getId());
        assertThrows(IllegalStateException.class, () -> category.assignId(13));
        assertThrows(
                IllegalArgumentException.class,
                () -> new Category.CategoryBuilder().name("Travel").id(-1));
        assertEquals(12, new Category.CategoryBuilder().name("Books").id(12).build().getId());
    }
}
