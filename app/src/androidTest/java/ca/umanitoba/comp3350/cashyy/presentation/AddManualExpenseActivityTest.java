package ca.umanitoba.comp3350.cashyy.presentation;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.hasDescendant;
import static androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom;
import static androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withContentDescription;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static org.hamcrest.Matchers.allOf;

import android.view.View;
import android.widget.DatePicker;

import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.presentation.helpers.HomeScreenTestFixture;

import org.hamcrest.Matcher;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Checks manual forms, category selection, and save feedback.
 */
@RunWith(AndroidJUnit4.class)
public class AddManualExpenseActivityTest {

    @Rule
    public final HomeScreenTestFixture homeScreenFixture = new HomeScreenTestFixture();

    /**
     * Acceptance test for #17. A manual entry with the default category
     * appears in the expense list after saving.
     */
    @Test
    public void testValidManualEntry_WhenSaving_ThenAppearsInExpenseList() {
        onView(withId(R.id.goToManualExpenseButton)).perform(click());
        fillManualForm("Test Cafe", "12.67");
        onView(withId(R.id.categorySpinner))
                .check(matches(hasDescendant(withText(R.string.category_food))));
        onView(withId(R.id.saveExpenseInput)).perform(click());
        onView(withText(R.string.expense_saved_success))
                .inRoot(isDialog()).check(matches(isDisplayed()));
        onView(withText(R.string.ok)).inRoot(isDialog()).perform(click());

        onView(allOf(
                withId(R.id.expenseRowMerchant),
                withText("Test Cafe"),
                isDescendantOfA(hasDescendant(allOf(
                        withId(R.id.expenseRowAmount),
                        withText("$12.67")
                )))
        )).check(matches(isDisplayed()));
        onView(withId(R.id.totalSpentAmount)).check(matches(withText("$49.72")));
        onView(allOf(
                withId(R.id.expenseRowMerchant),
                withText("Test Cafe"),
                isDescendantOfA(hasDescendant(allOf(
                        withId(R.id.expenseRowAmount),
                        withText("$12.67")
                )))
        )).perform(scrollTo(), click());
        onView(allOf(withId(R.id.viewExpenseButton), isDisplayed())).perform(click());
        onView(withId(R.id.detailCategory)).check(matches(withText("Food")));
    }

    /**
     * An oversized amount shows the validation limit and leaves the form open
     * for correction.
     */
    @Test
    public void testOversizedAmount_WhenAdding_ThenShowsLimitAndKeepsFormForCorrection() {
        onView(withId(R.id.goToManualExpenseButton)).perform(click());
        fillManualForm("Too large", "99999999999999999.99");
        onView(withId(R.id.saveExpenseInput)).perform(click());
        onView(withText(R.string.invalid_amount))
                .inRoot(isDialog()).check(matches(isDisplayed()));
        onView(withText(R.string.ok)).inRoot(isDialog()).perform(click());
        onView(withId(R.id.merchantInput)).check(matches(withText("Too large")));
        pressBack();
        onView(withId(R.id.totalSpentAmount)).check(matches(withText("$37.05")));
    }

    /**
     * A read-only database leaves the input intact so the same expense can be
     * saved after writes resume.
     */
    @Test
    public void testStorageFailure_WhenAdding_ThenPreservesFormAndAllowsSuccessfulRetry() {
        onView(withId(R.id.goToManualExpenseButton)).perform(click());
        fillManualForm("Retry Cafe", "12.67");
        InstrumentationRegistry.getInstrumentation()
                .runOnMainSync(() -> homeScreenFixture.getApplication().setWritesAllowed(false));
        onView(withId(R.id.saveExpenseInput)).perform(click());
        onView(withText(R.string.storage_unavailable))
                .inRoot(isDialog()).check(matches(isDisplayed()));
        onView(withText(R.string.ok)).inRoot(isDialog()).perform(click());
        onView(withId(R.id.merchantInput)).check(matches(withText("Retry Cafe")));
        onView(withId(R.id.amountInput)).check(matches(withText("12.67")));
        InstrumentationRegistry.getInstrumentation()
                .runOnMainSync(() -> homeScreenFixture.getApplication().setWritesAllowed(true));
        onView(withId(R.id.saveExpenseInput)).perform(click());
        onView(withText(R.string.expense_saved_success))
                .inRoot(isDialog()).check(matches(isDisplayed()));
        onView(withText(R.string.ok)).inRoot(isDialog()).perform(click());
        onView(allOf(
                withId(R.id.expenseRowMerchant),
                withText("Retry Cafe"),
                isDescendantOfA(hasDescendant(allOf(
                        withId(R.id.expenseRowAmount),
                        withText("$12.67")
                )))
        )).check(matches(isDisplayed()));
        onView(withId(R.id.totalSpentAmount)).check(matches(withText("$49.72")));
    }

    /**
     * Acceptance test for #39. A user-created category is selectable and
     * keeps its entered capitalization on the saved expense.
     */
    @Test
    public void testCategory_WhenCreatingInManualForm_ThenUsesExactNameInSavedExpense() {
        onView(withId(R.id.goToManualExpenseButton)).perform(click());
        onView(withContentDescription(R.string.add_category_button)).perform(scrollTo(), click());
        onView(withId(R.id.categoryNameInput)).perform(replaceText("eBooks"), closeSoftKeyboard());
        onView(withText(R.string.category_add_action)).perform(click());
        onView(withId(R.id.categorySpinner)).check(matches(hasDescendant(withText("eBooks"))));
        fillManualForm("Book shop", "12.25");
        onView(withId(R.id.saveExpenseInput)).perform(click());
        onView(withText(R.string.expense_saved_success))
                .inRoot(isDialog()).check(matches(isDisplayed()));
        onView(withText(R.string.ok)).inRoot(isDialog()).perform(click());
        onView(allOf(
                withId(R.id.expenseRowMerchant),
                withText("Book shop"),
                isDescendantOfA(hasDescendant(allOf(
                        withId(R.id.expenseRowAmount),
                        withText("$12.25")
                )))
        )).perform(scrollTo(), click());
        onView(allOf(withId(R.id.viewExpenseButton), isDisplayed())).perform(click());
        onView(withId(R.id.detailCategory)).check(matches(withText("eBooks")));
    }

    /**
     * Fills the merchant and amount fields and chooses a fixed purchase date in
     * the calendar.
     *
     * @param merchant the merchant text to enter
     * @param amount the amount text to enter
     */
    private void fillManualForm(String merchant, String amount) {
        onView(withId(R.id.merchantInput))
                .perform(scrollTo(), replaceText(merchant), closeSoftKeyboard());
        onView(withId(R.id.amountInput))
                .perform(scrollTo(), replaceText(amount), closeSoftKeyboard());
        onView(withId(R.id.dateInput)).perform(scrollTo(), click());
        onView(isAssignableFrom(DatePicker.class))
                .perform(new ViewAction() {
                    /**
                     * Limits the action to Android calendar picker views.
                     */
                    @Override
                    public Matcher<View> getConstraints() {
                        return isAssignableFrom(DatePicker.class);
                    }

                    /**
                     * Names the date-selection action in Espresso diagnostics.
                     */
                    @Override
                    public String getDescription() {
                        return "Choose October 9, 2026";
                    }

                    /**
                     * Sets the calendar to October 9, 2026.
                     */
                    @Override
                    public void perform(UiController controller, View view) {
                        ((DatePicker) view).updateDate(2026, 9, 9);
                    }
                });
        onView(withId(android.R.id.button1)).perform(click());
    }
}
