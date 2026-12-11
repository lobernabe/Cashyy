package ca.umanitoba.comp3350.cashyy.persistence.sqlite;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteException;

import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;

import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.persistence.CashyySQL;
import ca.umanitoba.comp3350.cashyy.persistence.CategoryPersistence;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.DuplicateEntryException;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.StorageException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Stores and retrieves category choices in SQLite.
 */
public final class CategoryPersistenceSQLite implements CategoryPersistence {

    private static final String SELECT_CATEGORIES = "SELECT id, name FROM " + CashyySQL.CATEGORIES_TABLE_NAME;

    private final SupportSQLiteOpenHelper databaseHelper;

    /**
     * Uses the database helper shared by both SQLite stores.
     */
    public CategoryPersistenceSQLite(SupportSQLiteOpenHelper databaseHelper) {
        Objects.requireNonNull(databaseHelper, "Database helper must not be null.");

        this.databaseHelper = databaseHelper;
    }

    /**
     * Returns a snapshot of stored category choices.
     */
    @Override
    public List<Category> fetchCategories() {
        List<Category> categories = new ArrayList<>();
        try (Cursor cursor = databaseHelper.getReadableDatabase().query(SELECT_CATEGORIES + " ORDER BY id")) {
            while (cursor.moveToNext()) {
                categories.add(readCategory(cursor));
            }
        } catch (SQLiteException exception) {
            throw new StorageException("Could not read categories.", exception);
        }
        return categories;
    }

    /**
     * Returns the category with the supplied storage ID, or null if it is
     * absent.
     */
    @Override
    public Category fetchCategory(long id) {
        try {
            return findCategory(databaseHelper.getReadableDatabase(), id);
        } catch (SQLiteException exception) {
            throw new StorageException("Could not read category.", exception);
        }
    }

    /**
     * Inserts a category and assigns a storage identity when it is new.
     */
    @Override
    public void addCategory(Category category) {
        Objects.requireNonNull(category, "Category must not be null.");

        try {
            insertCategory(databaseHelper.getWritableDatabase(), category);
        } catch (SQLiteConstraintException exception) {
            if (category.getId() > 0 && fetchCategory(category.getId()) != null) {
                throw new DuplicateEntryException();
            }
            throw new StorageException("Could not insert category.", exception);
        } catch (SQLiteException exception) {
            throw new StorageException("Could not insert category.", exception);
        }
    }

    /**
     * Inserts a record using the database already open during seeding or a
     * normal write.
     */
    static void insertCategory(SupportSQLiteDatabase database, Category category) {
        ContentValues values = categoryValues(category);
        if (category.getId() > 0) {
            values.put("id", category.getId());
        }
        long id = database.insert(CashyySQL.CATEGORIES_TABLE_NAME, SQLiteDatabase.CONFLICT_ABORT, values);
        if (id <= 0) {
            throw new StorageException("Could not insert category.", null);
        }
        if (category.getId() == 0) {
            category.assignId(id);
        }
    }

    /**
     * Replaces a category by ID and updates its purchase history labels
     * atomically.
     */
    @Override
    public boolean updateCategory(Category category) {
        Objects.requireNonNull(category, "Category must not be null.");

        try {
            SupportSQLiteDatabase database = databaseHelper.getWritableDatabase();
            ContentValues values = categoryValues(category);
            String[] categoryIdArgs = {Long.toString(category.getId())};
            database.beginTransaction();
            boolean updated;
            try {
                updated = database.update(
                        CashyySQL.CATEGORIES_TABLE_NAME,
                        SQLiteDatabase.CONFLICT_ABORT,
                        values,
                        "id = ?",
                        categoryIdArgs) > 0;
                if (updated) {
                    ExpensePersistenceSQLite.updateCategoryLabels(database, category);
                }
                database.setTransactionSuccessful();
            } finally {
                database.endTransaction();
            }
            return updated;
        } catch (SQLiteException exception) {
            throw new StorageException("Could not update category.", exception);
        }
    }

    /**
     * Preserves the category's current label on linked expenses before deleting
     * the choice. Both writes run in the same transaction.
     *
     * @param id the category's storage ID
     * @return true if the category was removed, or false if it was not found
     * @throws StorageException if the delete or label update fails
     */
    @Override
    public boolean deleteCategory(long id) {
        try {
            SupportSQLiteDatabase database = databaseHelper.getWritableDatabase();
            database.beginTransaction();
            boolean deleted = false;
            try {
                Category savedCategory = findCategory(database, id);
                if (savedCategory != null) {
                    ExpensePersistenceSQLite.updateCategoryLabels(database, savedCategory);
                    deleted = database.delete(CashyySQL.CATEGORIES_TABLE_NAME, "id = ?",
                            new String[]{Long.toString(id)}) > 0;
                    if (deleted) {
                        database.delete(CashyySQL.TABLE_BUDGETS, "category_id = ?",
                                new String[]{Long.toString(id)});
                    }
                }
                database.setTransactionSuccessful();
            } finally {
                database.endTransaction();
            }
            return deleted;
        } catch (SQLiteException exception) {
            throw new StorageException("Could not delete category.", exception);
        }
    }

    /**
     * Reads a category using the database already open for this operation.
     */
    private Category findCategory(SupportSQLiteDatabase database, long id) {
        Category category = null;
        try (Cursor cursor = database.query(SELECT_CATEGORIES + " WHERE id = ?", new Object[]{id})) {
            if (cursor.moveToFirst()) {
                category = readCategory(cursor);
            }
        }
        return category;
    }

    /**
     * Builds a category from the columns in the shared read query.
     */
    private Category readCategory(Cursor cursor) {
        return new Category.CategoryBuilder()
                .id(cursor.getLong(0))
                .name(cursor.getString(1))
                .build();
    }

    /**
     * Maps the supported category fields for inserts and updates.
     */
    private static ContentValues categoryValues(Category category) {
        ContentValues values = new ContentValues();
        values.put("name", category.getName());
        return values;
    }
}
