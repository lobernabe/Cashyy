package ca.umanitoba.comp3350.cashyy;

import androidx.sqlite.db.SupportSQLiteOpenHelper;

import ca.umanitoba.comp3350.cashyy.application.CashyyApplication;
import ca.umanitoba.comp3350.cashyy.persistence.sqlite.CashyyDatabaseFactory;

/**
 * Wires the Android test app to an isolated in-memory SQLite database.
 */
public class TestApplication extends CashyyApplication {

    private SupportSQLiteOpenHelper testDatabaseHelper;

    /**
     * Disables publication of demonstration photos during instrumentation
     * tests.
     */
    @Override
    public boolean shouldInstallSampleReceipts() {
        return false;
    }

    /**
     * Creates and records the helper for a fresh in-memory test database.
     */
    @Override
    protected SupportSQLiteOpenHelper createDatabaseHelper() {
        testDatabaseHelper = CashyyDatabaseFactory.create(this, null);
        return testDatabaseHelper;
    }

    /**
     * Controls query-only mode on the test connection to exercise write-failure
     * handling.
     *
     * @param allowed whether the test connection should accept writes
     */
    public void setWritesAllowed(boolean allowed) {
        testDatabaseHelper
                .getWritableDatabase()
                .execSQL("PRAGMA query_only = " + (allowed ? "OFF" : "ON"));
    }

    /**
     * Removes the isolated expense table to exercise read-failure handling.
     */
    public void makeStoreUnreadable() {
        testDatabaseHelper.getWritableDatabase().execSQL("DROP TABLE expenses");
    }

    /**
     * Closes the previous test database and wires fresh isolated services.
     */
    public void resetStore() {
        closeStore();
        setUpServices(createDatabaseHelper());
    }

    /**
     * Closes the in-memory database shared by the test stores.
     */
    public void closeStore() {
        if (testDatabaseHelper != null) {
            testDatabaseHelper.close();
            testDatabaseHelper = null;
        }
    }
}
