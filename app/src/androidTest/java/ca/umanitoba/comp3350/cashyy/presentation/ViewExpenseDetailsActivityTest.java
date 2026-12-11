package ca.umanitoba.comp3350.cashyy.presentation;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static org.hamcrest.Matchers.allOf;

import android.app.Activity;

import androidx.core.content.FileProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry;
import androidx.test.runner.lifecycle.Stage;

import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.presentation.helpers.HomeScreenTestFixture;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;

/**
 * Checks displayed expense fields and receipt feedback.
 */
@RunWith(AndroidJUnit4.class)
public class ViewExpenseDetailsActivityTest {

    @Rule
    public final HomeScreenTestFixture homeScreenFixture = new HomeScreenTestFixture();

    /**
     * Acceptance test for #14. Open a saved purchase and return to the list.
     */
    @Test
    public void testSavedExpense_WhenViewingDetails_ThenShowsFieldsAndReturnsToList() {
        saveExpense("Test Cafe", "12.67", null);
        onView(withText("Test Cafe")).perform(scrollTo(), click());
        onView(allOf(withText(R.string.view_expense), isDisplayed())).perform(scrollTo(), click());
        onView(withId(R.id.detailMerchant)).check(matches(withText("Test Cafe")));
        onView(withId(R.id.detailAmount)).check(matches(withText("12.67")));
        onView(withId(R.id.detailCategory)).check(matches(withText("Food")));
        onView(withId(R.id.detailDate)).check(matches(withText("2026-10-09")));
        onView(withId(R.id.detailsBackButton)).perform(click());
        onView(withText("Test Cafe")).check(matches(isDisplayed()));
    }

    /**
     * An expense with no attachment displays a message and keeps its details
     * available.
     */
    @Test
    public void testReceiptAbsent_WhenViewing_ThenShowsFeedbackWithoutLosingExpense() {
        onView(withText("Campus Cafe")).perform(scrollTo(), click());
        onView(allOf(withText(R.string.view_expense), isDisplayed())).perform(scrollTo(), click());
        onView(withId(R.id.view_receipt_button)).perform(click());
        onView(withText(R.string.receipt_not_attached)).check(matches(isDisplayed()));
        onView(withText(R.string.back)).perform(click());
        onView(withId(R.id.detailMerchant)).check(matches(withText("Campus Cafe")));
    }

    /**
     * An unreadable receipt URI displays the unavailable-image message and
     * keeps the expense details open.
     */
    @Test
    public void testReceiptMissing_WhenViewing_ThenReportsUnavailableImageAndKeepsExpense() {
        File missing = new File(homeScreenFixture.getApplication().getCacheDir(), "test-receipts/missing.png");
        String reference = FileProvider.getUriForFile(
                        homeScreenFixture.getApplication(),
                        homeScreenFixture.getApplication().getPackageName()
                                + ".test.receipts",
                        missing)
                .toString();
        saveExpense("Missing image", "1.00", reference);
        onView(withText("Missing image")).perform(scrollTo(), click());
        onView(allOf(withText(R.string.view_expense), isDisplayed())).perform(scrollTo(), click());
        onView(withId(R.id.view_receipt_button)).perform(click());
        onView(withText(R.string.receipt_image_missing)).check(matches(isDisplayed()));
        onView(withText(R.string.back)).perform(click());
        onView(withId(R.id.detailMerchant)).check(matches(withText("Missing image")));
    }

    /**
     * Seeds an expense through the same builder and save operation used by the
     * entry screens.
     */
    private void saveExpense(String merchant, String amount, String receiptReference) {
        InstrumentationRegistry.getInstrumentation()
                .runOnMainSync(
                        () -> {
                            Expense expense
                                    = new Expense.ExpenseBuilder()
                                    .merchant(merchant)
                                    .amount(amount)
                                    .purchaseDate("2026-10-09")
                                    .category(
                                            homeScreenFixture
                                                    .getApplication()
                                                    .getCategoryService()
                                                    .fetchCategoryByName("Food"))
                                    .receiptReference(receiptReference)
                                    .build();
                            homeScreenFixture
                                    .getApplication()
                                    .getExpenseService()
                                    .addExpense(expense);
                            for (Activity activity : ActivityLifecycleMonitorRegistry.getInstance()
                                    .getActivitiesInStage(Stage.RESUMED)) {
                                if (activity instanceof ViewExpensesActivity) {
                                    ((ViewExpensesActivity) activity).displayExpenses();
                                }
                            }
                        });
    }
}
