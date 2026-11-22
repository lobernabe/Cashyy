package ca.umanitoba.comp3350.cashyy.presentation;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.presentation.helpers.HomeScreenTestFixture;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Checks Home navigation and recreation with an isolated database.
 */
@RunWith(AndroidJUnit4.class)
public class MainActivityTest {

    @Rule
    public final HomeScreenTestFixture homeScreenFixture = new HomeScreenTestFixture();

    /**
     * The scanner back button returns to Home.
     */
    @Test
    public void testHomeNavigation_WhenOpeningAndLeavingScanner_ThenReturnsToHome() {
        onView(withId(R.id.scanReceiptInput)).perform(scrollTo(), click());
        onView(withId(R.id.btnSelectImage)).check(matches(isDisplayed()));
        onView(withId(R.id.detailsBackButton2)).perform(scrollTo(), click());
        onView(withId(R.id.addManualExpenseInput)).check(matches(isDisplayed()));
        onView(withId(R.id.viewExpensesInput)).perform(scrollTo(), click());
        onView(withId(R.id.backToMainButton)).perform(click());
        onView(withId(R.id.scanReceiptInput)).check(matches(isDisplayed()));
    }

    /**
     * Recreating Home leaves the isolated database available to the expense
     * list.
     */
    @Test
    public void testScreenRecreation_WhenViewingExpenses_ThenKeepsStoredData() {
        onView(withId(R.id.viewExpensesInput)).perform(scrollTo(), click());
        onView(withId(R.id.totalSpent)).check(matches(withText("Total Spent: $37.05")));
        pressBack();
        homeScreenFixture.recreate();
        onView(withId(R.id.viewExpensesInput)).perform(scrollTo(), click());
        onView(withText("Campus Cafe - $8.50")).check(matches(isDisplayed()));
        onView(withId(R.id.totalSpent)).check(matches(withText("Total Spent: $37.05")));
    }
}
