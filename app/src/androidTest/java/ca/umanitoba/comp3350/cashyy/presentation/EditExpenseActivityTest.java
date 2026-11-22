package ca.umanitoba.comp3350.cashyy.presentation;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.hasDescendant;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withContentDescription;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.presentation.helpers.HomeScreenTestFixture;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Checks editing a selected expense, including validation and retry.
 */
@RunWith(AndroidJUnit4.class)
public class EditExpenseActivityTest {

    @Rule
    public final HomeScreenTestFixture homeScreenFixture = new HomeScreenTestFixture();

    /**
     * Opens a selected expense for editing and refreshes the list after saving.
     */
    @Test
    public void testSavedExpense_WhenEditingValidAmount_ThenUpdatesRowAndTotal() {
        onView(withId(R.id.viewExpensesInput)).perform(scrollTo(), click());
        onView(withText("Campus Cafe - $8.50")).perform(scrollTo(), click());
        onView(withId(R.id.editButton)).perform(click());
        onView(withId(R.id.merchantInput)).check(matches(withText("Campus Cafe")));
        onView(withId(R.id.amountInput))
                .perform(scrollTo(), replaceText("20.50"), closeSoftKeyboard());
        onView(withId(R.id.saveEditedExpense)).perform(scrollTo(), click());
        onView(withText(R.string.ok)).inRoot(isDialog()).perform(click());

        onView(withText("Campus Cafe - $8.50")).check(doesNotExist());
        onView(withText("Campus Cafe - $20.50")).check(matches(isDisplayed()));
        onView(withId(R.id.totalSpent)).check(matches(withText("Total Spent: $49.05")));
    }

    /**
     * Keeps the expense category selected when another category is renamed or
     * deleted.
     */
    @Test
    public void testOtherCategory_WhenRenamingAndDeleting_ThenKeepsExpenseSelection() {
        onView(withId(R.id.viewExpensesInput)).perform(scrollTo(), click());
        onView(withText("Campus Cafe - $8.50")).perform(scrollTo(), click());
        onView(withId(R.id.editButton)).perform(click());
        onView(withId(R.id.categorySpinner)).check(matches(hasDescendant(withText("Uni Expenses"))));

        onView(withContentDescription(R.string.edit_button_descrp)).perform(scrollTo(), click());
        onView(withText(R.string.popup_rename_category)).perform(click());
        onView(withText("Food")).perform(click());
        onView(withText(R.string.rename)).perform(click());
        onView(withId(R.id.categoryNameInput)).perform(replaceText("Groceries"), closeSoftKeyboard());
        onView(withText(R.string.category_save_action)).perform(click());
        onView(withId(R.id.categorySpinner)).check(matches(hasDescendant(withText("Uni Expenses"))));

        onView(withContentDescription(R.string.edit_button_descrp)).perform(scrollTo(), click());
        onView(withText(R.string.pop_delete_category)).perform(click());
        onView(withText("Groceries")).perform(click());
        onView(withText(R.string.delete)).perform(click());
        onView(withText(R.string.ok)).inRoot(isDialog()).perform(click());
        onView(withId(R.id.categorySpinner)).check(matches(hasDescendant(withText("Uni Expenses"))));
    }

    /**
     * Editing another field preserves a category removed from future choices.
     */
    @Test
    public void testSelectedCategory_WhenDeletedWhileEditing_ThenKeepsHistoricalCategory() {
        onView(withId(R.id.viewExpensesInput)).perform(scrollTo(), click());
        onView(withText("Campus Cafe - $8.50")).perform(scrollTo(), click());
        onView(withId(R.id.editButton)).perform(click());

        onView(withContentDescription(R.string.edit_button_descrp)).perform(scrollTo(), click());
        onView(withText(R.string.pop_delete_category)).perform(click());
        onView(withText("Uni Expenses")).perform(click());
        onView(withText(R.string.delete)).perform(click());
        onView(withText(R.string.ok)).inRoot(isDialog()).perform(click());
        onView(withId(R.id.categorySpinner)).check(matches(hasDescendant(withText("Uni Expenses"))));

        onView(withId(R.id.merchantInput)).perform(scrollTo(), replaceText("Campus Coffee"), closeSoftKeyboard());
        onView(withId(R.id.saveEditedExpense)).perform(scrollTo(), click());
        onView(withText(R.string.ok)).inRoot(isDialog()).perform(click());
        onView(withText("Campus Coffee - $8.50")).perform(scrollTo(), click());
        onView(allOf(withText(R.string.view_expense), isDisplayed())).perform(scrollTo(), click());
        onView(withId(R.id.detailCategory)).check(matches(withText("Category: Uni Expenses")));
    }

    /**
     * An invalid edit leaves the saved expense intact when the user cancels.
     */
    @Test
    public void testInvalidEdit_WhenSaving_ThenDisplaysErrorAndCancelPreservesExpense() {
        onView(withId(R.id.viewExpensesInput)).perform(scrollTo(), click());
        onView(withText("Campus Cafe - $8.50")).perform(scrollTo(), click());
        onView(withId(R.id.editButton)).perform(click());
        onView(withId(R.id.amountInput))
                .perform(scrollTo(), replaceText("1000000000"), closeSoftKeyboard());
        onView(withId(R.id.saveEditedExpense)).perform(scrollTo(), click());
        onView(withText(R.string.invalid_amount))
                .inRoot(isDialog()).check(matches(isDisplayed()));
        onView(withText(R.string.ok)).inRoot(isDialog()).perform(click());
        onView(withId(R.id.cancelEditExpense)).perform(scrollTo(), click());
        onView(withText("Campus Cafe - $8.50")).check(matches(isDisplayed()));
        onView(withId(R.id.totalSpent)).check(matches(withText("Total Spent: $37.05")));
    }

    /**
     * A failed update leaves the edited amount in the form so the user can
     * retry.
     */
    @Test
    public void testStorageFailure_WhenEditing_ThenPreservesInputAndAllowsSuccessfulRetry() {
        onView(withId(R.id.viewExpensesInput)).perform(scrollTo(), click());
        onView(withText("Campus Cafe - $8.50")).perform(scrollTo(), click());
        onView(withId(R.id.editButton)).perform(click());
        onView(withId(R.id.amountInput))
                .perform(scrollTo(), replaceText("20.50"), closeSoftKeyboard());
        InstrumentationRegistry.getInstrumentation()
                .runOnMainSync(() -> homeScreenFixture.getApplication().setWritesAllowed(false));
        onView(withId(R.id.saveEditedExpense)).perform(scrollTo(), click());
        onView(withText(R.string.storage_unavailable))
                .inRoot(isDialog()).check(matches(isDisplayed()));
        onView(withText(R.string.ok)).inRoot(isDialog()).perform(click());
        onView(withId(R.id.amountInput)).check(matches(withText("20.50")));
        InstrumentationRegistry.getInstrumentation()
                .runOnMainSync(() -> homeScreenFixture.getApplication().setWritesAllowed(true));
        onView(withId(R.id.saveEditedExpense)).perform(scrollTo(), click());
        onView(withText(R.string.ok)).inRoot(isDialog()).perform(click());
        onView(withText("Campus Cafe - $20.50")).check(matches(isDisplayed()));
        onView(withId(R.id.totalSpent)).check(matches(withText("Total Spent: $49.05")));
    }
}
