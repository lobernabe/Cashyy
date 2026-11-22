package ca.umanitoba.comp3350.cashyy.presentation;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.isSelected;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.not;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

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
        onView(withId(R.id.viewExpensesInput)).perform(scrollTo(), click());
        onView(withText("Campus Cafe - $8.50")).perform(scrollTo(), click());
        InstrumentationRegistry.getInstrumentation()
                .runOnMainSync(() -> homeScreenFixture.getApplication().setWritesAllowed(false));
        onView(withId(R.id.deleteButton)).perform(click());
        onView(withText(R.string.storage_unavailable))
                .inRoot(isDialog()).check(matches(isDisplayed()));
        onView(withText(R.string.ok)).inRoot(isDialog()).perform(click());
        onView(withText("Campus Cafe - $8.50")).check(matches(isDisplayed()));
        onView(withId(R.id.totalSpent)).check(matches(withText("Total Spent: $37.05")));
        InstrumentationRegistry.getInstrumentation()
                .runOnMainSync(() -> homeScreenFixture.getApplication().setWritesAllowed(true));
        onView(withId(R.id.deleteButton)).perform(click());
        onView(withText("Campus Cafe - $8.50")).check(doesNotExist());
        onView(withId(R.id.totalSpent)).check(matches(withText("Total Spent: $28.55")));
    }

    /**
     * A failed list load displays a storage message and returns to Home after
     * acknowledgement.
     */
    @Test
    public void testUnavailableStore_WhenOpeningList_ThenShowsErrorAndReturnsHome() {
        InstrumentationRegistry.getInstrumentation()
                .runOnMainSync(homeScreenFixture.getApplication()::makeStoreUnreadable);
        onView(withId(R.id.viewExpensesInput)).perform(scrollTo(), click());
        onView(withText(R.string.storage_unavailable))
                .inRoot(isDialog()).check(matches(isDisplayed()));
        onView(withText(R.string.ok)).inRoot(isDialog()).perform(click());
        onView(withId(R.id.viewExpensesInput)).check(matches(isDisplayed()));
    }

    /**
     * Both edit and delete are disabled after the last expense is removed and
     * the total is zero.
     */
    @Test
    public void
            testRowSelection_WhenSwitchingAndDeletingAll_ThenShowsEmptyStateAndDisablesActions() {
        onView(withId(R.id.viewExpensesInput)).perform(scrollTo(), click());
        onView(withText("Campus Cafe - $8.50")).perform(scrollTo(), click());
        onView(withText("Campus Cafe - $8.50")).check(matches(isSelected()));
        onView(withText("Winnipeg Transit - $3.60")).perform(scrollTo(), click());
        onView(withText("Campus Cafe - $8.50")).check(matches(not(isSelected())));
        onView(withText("Winnipeg Transit - $3.60")).check(matches(isSelected()));
        onView(withId(R.id.expensesHeader)).perform(click());
        onView(withId(R.id.deleteButton)).check(matches(not(isEnabled())));
        for (String merchant
                : new String[]{
                    "Campus Cafe - $8.50", "Winnipeg Transit - $3.60", "Campus Bookstore - $24.95"
                }) {
            onView(withText(merchant)).perform(scrollTo(), click());
            onView(withId(R.id.deleteButton)).perform(click());
        }
        onView(withId(R.id.emptyExpenses))
                .check(matches(allOf(isDisplayed(), withText(R.string.no_expenses))));
        onView(withId(R.id.totalSpent)).check(matches(withText("Total Spent: $0.00")));
        onView(withId(R.id.editButton)).check(matches(not(isEnabled())));
        onView(withId(R.id.deleteButton)).check(matches(not(isEnabled())));
    }
}
