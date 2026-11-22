package ca.umanitoba.comp3350.cashyy;

import android.app.Application;
import android.content.Context;

import androidx.test.runner.AndroidJUnitRunner;

/**
 * Injects isolated SQLite into the app before any activity is created.
 */
public class TestRunner extends AndroidJUnitRunner {

    /**
     * Uses the test application class so activities run with isolated SQLite.
     */
    @Override
    public Application newApplication(ClassLoader loader, String className, Context context)
            throws InstantiationException, IllegalAccessException, ClassNotFoundException {
        return super.newApplication(loader, TestApplication.class.getName(), context);
    }
}
