package ca.umanitoba.comp3350.cashyy;

import androidx.sqlite.db.SupportSQLiteOpenHelper;

import ca.umanitoba.comp3350.cashyy.application.CashyyApplication;
import ca.umanitoba.comp3350.cashyy.persistence.sqlite.CashyyDatabaseFactory;

/** Test-only composition: never opens or resets the user's production database. */
public class TestApplication extends CashyyApplication {
    private SupportSQLiteOpenHelper testDatabaseHelper;

    /**
     * Controls demonstration-photo publication; instrumentation overrides this to avoid side effects.
     */
    @Override
    public boolean shouldInstallSampleReceipts() {
        return false;
    }

    /**
     * Creates a fresh memory store without opening the production database.
     */
    @Override
    protected SupportSQLiteOpenHelper createDatabaseHelper() {
        testDatabaseHelper = CashyyDatabaseFactory.create(this, null);
        return testDatabaseHelper;
    }

    /** Failure injection against only this test's in-memory SQLite connection. */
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
