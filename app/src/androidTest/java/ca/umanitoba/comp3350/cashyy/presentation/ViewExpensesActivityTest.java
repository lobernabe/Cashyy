package ca.umanitoba.comp3350.cashyy.presentation;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.hasDescendant;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isSelected;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withParent;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.assertTrue;

import android.app.Activity;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry;
import androidx.test.runner.lifecycle.Stage;

import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.presentation.helpers.HomeScreenTestFixture;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Checks list selection, deletion, totals, and storage feedback.
 */
@RunWith(AndroidJUnit4.class)
public class ViewExpensesActivityTest {

    @Rule
    public final HomeScreenTestFixture homeScreenFixture = new HomeScreenTestFixture();

    /**
     * A failed delete keeps the expense and total until a retry succeeds.
     */
    @Test
    public void testStorageFailure_WhenDeleting_ThenKeepsRowAndAllowsSuccessfulRetry() {
        onView(withText("Campus Cafe")).perform(scrollTo(), click());
        InstrumentationRegistry.getInstrumentation()
                .runOnMainSync(() -> homeScreenFixture.getApplication().setWritesAllowed(false));
        onView(allOf(withId(R.id.deleteExpenseButton), isDisplayed())).perform(click());
        onView(withText(R.string.storage_unavailable))
                .inRoot(isDialog()).check(matches(isDisplayed()));
        onView(withText(R.string.ok)).inRoot(isDialog()).perform(click());
        onView(withText("Campus Cafe")).check(matches(isDisplayed()));
        onView(withId(R.id.totalSpentAmount)).check(matches(withText("$37.05")));
        InstrumentationRegistry.getInstrumentation()
                .runOnMainSync(() -> homeScreenFixture.getApplication().setWritesAllowed(true));
        onView(allOf(withId(R.id.deleteExpenseButton), isDisplayed())).perform(click());
        onView(withText("Campus Cafe")).check(doesNotExist());
        onView(withId(R.id.totalSpentAmount)).check(matches(withText("$28.55")));
    }

    /**
     * A failed list load displays a storage message and returns to Home after
     * acknowledgement.
     */
    @Test
    public void testUnavailableStore_WhenOpeningList_ThenShowsErrorAndReturnsHome() {
        ViewExpensesActivity[] target = new ViewExpensesActivity[1];
        InstrumentationRegistry.getInstrumentation()
                .runOnMainSync(() -> {
                    homeScreenFixture.getApplication().makeStoreUnreadable();
                    for (Activity activity : ActivityLifecycleMonitorRegistry.getInstance()
                            .getActivitiesInStage(Stage.RESUMED)) {
                        if (activity instanceof ViewExpensesActivity) {
                            target[0] = (ViewExpensesActivity) activity;
                            target[0].displayExpenses();
                        }
                    }
                });
        onView(withText(R.string.storage_unavailable))
                .inRoot(isDialog()).check(matches(isDisplayed()));
        onView(withText(R.string.ok)).inRoot(isDialog()).perform(click());
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
        assertTrue(target[0].isFinishing() || target[0].isDestroyed());
    }

    /**
     * Both edit and delete are disabled after the last expense is removed and
     * the total is zero.
     */
    @Test
    public void
    testRowSelection_WhenSwitchingAndDeletingAll_ThenShowsEmptyStateAndDisablesActions() {
        onView(withText("Campus Cafe")).perform(scrollTo(), click());
        onView(allOf(withParent(withId(R.id.expenseList)), hasDescendant(withText("Campus Cafe"))))
                .check(matches(isSelected()));
        onView(withText("Winnipeg Transit")).perform(scrollTo(), click());
        onView(allOf(withParent(withId(R.id.expenseList)), hasDescendant(withText("Campus Cafe"))))
                .check(matches(not(isSelected())));
        onView(allOf(withParent(withId(R.id.expenseList)), hasDescendant(withText("Winnipeg Transit"))))
                .check(matches(isSelected()));
        onView(withId(R.id.expensesHeader)).perform(click());
        onView(allOf(withId(R.id.deleteExpenseButton), isDisplayed())).check(doesNotExist());
        for (String merchant
                : new String[]{
                "Campus Cafe", "Winnipeg Transit", "Campus Bookstore"
        }) {
            onView(withText(merchant)).perform(scrollTo(), click());
            onView(allOf(withId(R.id.deleteExpenseButton), isDisplayed())).perform(click());
        }
        onView(withId(R.id.emptyExpenses))
                .check(matches(allOf(isDisplayed(), withText(R.string.no_expenses_added))));
        onView(withId(R.id.totalSpentAmount)).check(matches(withText("$0.00")));
        onView(withId(R.id.editExpenseButton)).check(doesNotExist());
        onView(withId(R.id.deleteExpenseButton)).check(doesNotExist());
    }
}