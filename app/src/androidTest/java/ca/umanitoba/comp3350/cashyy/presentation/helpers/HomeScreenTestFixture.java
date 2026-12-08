package ca.umanitoba.comp3350.cashyy.presentation.helpers;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.platform.app.InstrumentationRegistry;

import ca.umanitoba.comp3350.cashyy.TestApplication;
import ca.umanitoba.comp3350.cashyy.presentation.MainActivity;
import ca.umanitoba.comp3350.cashyy.presentation.ViewExpensesActivity;

import org.junit.rules.ExternalResource;

/**
 * Starts at Home with an isolated store for tests that exercise real
 * navigation.
 */
public final class HomeScreenTestFixture extends ExternalResource {

    private TestApplication testApplication;
    private ActivityScenario<ViewExpensesActivity> homeScenario;

    /**
     * Opens a fresh store before launching Home.
     */
    @Override
    protected void before() {
        testApplication = ApplicationProvider.getApplicationContext();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(testApplication::resetStore);
        homeScenario = ActivityScenario.launch(ViewExpensesActivity.class);
    }

    /**
     * Closes the activity and releases the test store.
     */
    @Override
    protected void after() {
        try {
            homeScenario.close();
        } finally {
            InstrumentationRegistry.getInstrumentation().runOnMainSync(testApplication::closeStore);
        }
    }

    /**
     * Provides the isolated app for seeding data and simulating storage
     * failures.
     */
    public TestApplication getApplication() {
        return testApplication;
    }

    /**
     * Recreates Home while keeping the existing test store.
     */
    public void recreate() {
        homeScenario.recreate();
    }
}
