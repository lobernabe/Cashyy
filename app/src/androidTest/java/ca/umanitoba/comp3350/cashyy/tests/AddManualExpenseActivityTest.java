package ca.umanitoba.comp3350.cashyy.tests;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.closeSoftKeyboard;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.rule.ActivityTestRule;

import org.junit.Rule;
import org.junit.Test;

import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.presentation.MainActivity;

public class AddManualExpenseActivityTest {
    @Rule
    public ActivityTestRule<MainActivity> activityRule = new ActivityTestRule<>(MainActivity.class);

    @Test
    public void testAddManualExpenseActivity1() {
        onView(withId(R.id.addManualExpenseInput)).perform(click());

        // add an expense
        onView(withId(R.id.merchantInput)).perform(typeText("walmart"));
        onView(withId(R.id.amountInput)).perform(typeText("12.67"));
        onView(withId(R.id.dateInput)).perform(click()); // open date picker
        onView(withId(android.R.id.button1)).perform(click()); // select/confirm the current date
        onView(withId(R.id.categorySpinner)).perform(click()); // open category selector/spinner
        onView(withText("FOOD")).perform(click()); // select FOOD from dropdown
        onView(withId(R.id.notesInput)).perform(typeText("Bought eggs and milk."));
        closeSoftKeyboard();

        // check if the expense data was added successfully
        onView(withId(R.id.saveExpenseInput)).perform(click());
        onView(withText(R.string.expense_added)).check(matches(isDisplayed()));
        onView(withText("Success!")).check(matches(isDisplayed()));

        // check the alert dialog's OK button works
        onView(withId(android.R.id.button1)).perform(click());
        onView(withId(R.id.addManualExpenseInput)).check(matches(isDisplayed()));
    }

    // no merchant name input
    @Test
    public void testInvalidMerchant() {
        onView(withId(R.id.addManualExpenseInput)).perform(click());

        // save invalid merchant name
        onView(withId(R.id.merchantInput)).perform(typeText(""));
        onView(withId(R.id.amountInput)).perform(typeText("12.67"));
        onView(withId(R.id.dateInput)).perform(click()); // open date picker
        onView(withId(android.R.id.button1)).perform(click()); // select/confirm the current date
        onView(withId(R.id.categorySpinner)).perform(click()); // open category selector/spinner
        onView(withText("FOOD")).perform(click()); // select FOOD from dropdown
        onView(withId(R.id.saveExpenseInput)).perform(click());
        onView(withText(R.string.expense_add_failed)).check(matches(isDisplayed()));
        onView(withText(R.string.invalid_merchant)).check(matches(isDisplayed()));
        onView(withId(android.R.id.button1)).perform(click());
        onView(withId(R.id.saveExpenseInput)).check(matches(isDisplayed()));
    }

    // no amount input
    @Test
    public void testInvalidAmount() {
        onView(withId(R.id.addManualExpenseInput)).perform(click());

        // save invalid amount
        onView(withId(R.id.merchantInput)).perform(typeText("Walmart"));
        onView(withId(R.id.dateInput)).perform(click()); // open date picker
        onView(withId(android.R.id.button1)).perform(click()); // select/confirm the current date
        onView(withId(R.id.categorySpinner)).perform(click()); // open category selector/spinner
        onView(withText("FOOD")).perform(click()); // select FOOD from dropdown
        onView(withId(R.id.saveExpenseInput)).perform(click());
        onView(withText(R.string.expense_add_failed)).check(matches(isDisplayed()));
        onView(withText(R.string.invalid_amount)).check(matches(isDisplayed()));
        onView(withId(android.R.id.button1)).perform(click());
        onView(withId(R.id.saveExpenseInput)).check(matches(isDisplayed()));
    }

    @Test
    public void testInvalidDate() {
        onView(withId(R.id.addManualExpenseInput)).perform(click());

        // save invalid amount
        onView(withId(R.id.merchantInput)).perform(typeText("Walmart"));
        onView(withId(R.id.amountInput)).perform(typeText("125.67"));
        onView(withId(R.id.saveExpenseInput)).perform(click());
        onView(withText(R.string.expense_add_failed)).check(matches(isDisplayed()));
        onView(withText(R.string.invalid_date)).check(matches(isDisplayed()));
        onView(withId(android.R.id.button1)).perform(click());
        onView(withId(R.id.saveExpenseInput)).check(matches(isDisplayed()));
    }

    // Not testing Category and Note, Category has a default value and Note is Optional
    // UI tests are narrow in scope because of the way UI is designed. Edge Cases are being
    // tested mainly in Model Object and Logic layer tests.
}
