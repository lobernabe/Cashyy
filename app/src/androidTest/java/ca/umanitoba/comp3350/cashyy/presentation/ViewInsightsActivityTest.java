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
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.time.LocalDate;
import java.time.YearMonth;

import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.presentation.helpers.HomeScreenTestFixture;

/**
 * Checks the spending insights screen against real isolated SQLite storage.
 */
@RunWith(AndroidJUnit4.class)
public class ViewInsightsActivityTest {

    @Rule
    public final HomeScreenTestFixture homeScreenFixture = new HomeScreenTestFixture();

    /**
     * Empty storage displays the no-expenses state and zero totals.
     */
    @Test
    public void testEmptyStore_WhenOpeningInsights_ThenShowsEmptyState() {
        clearExpenses();

        onView(withId(R.id.viewInsightsInput)).perform(scrollTo(), click());
        onView(withId(R.id.currentTotalText))
                .check(matches(withText("Current month: $0.00")));
        onView(withId(R.id.previousTotalText))
                .check(matches(withText("Previous month: $0.00")));
        onView(withId(R.id.differenceText))
                .check(matches(withText("Difference: $0.00")));
        onView(withId(R.id.emptyMessage)).check(matches(isDisplayed()));
    }

    /**
     * Stored current and previous month expenses produce totals and category rows.
     */
    @Test
    public void testStoredExpenses_WhenOpeningInsights_ThenDisplaysSummaries() {
        clearExpenses();
        addMonthlyExpenses();

        onView(withId(R.id.viewInsightsInput)).perform(scrollTo(), click());
        onView(withId(R.id.currentTotalText))
                .check(matches(withText("Current month: $45.00")));
        onView(withId(R.id.previousTotalText))
                .check(matches(withText("Previous month: $20.00")));
        onView(withId(R.id.differenceText))
                .check(matches(withText("Difference: $25.00")));
        onView(withText("SHOPPING: Current $30.00 | Previous $20.00 (↑ +50.0%)"))
                .check(matches(isDisplayed()));
        onView(withText("HEALTH: Current $15.00 | Previous $0.00 (New spending)"))
                .check(matches(isDisplayed()));
    }

    /**
     * The insights back control returns to the Home activity.
     */
    @Test
    public void testBackControl_WhenLeavingInsights_ThenReturnsToHome() {
        onView(withId(R.id.viewInsightsInput)).perform(scrollTo(), click());
        onView(withId(R.id.backToMainButton)).perform(click());
        onView(withId(R.id.viewInsightsInput)).check(matches(isDisplayed()));
        onView(withId(R.id.viewExpensesInput)).check(matches(isDisplayed()));
    }

    /**
     * Pressing Android Back also leaves the insights screen.
     */
    @Test
    public void testAndroidBack_WhenLeavingInsights_ThenReturnsToHome() {
        onView(withId(R.id.viewInsightsInput)).perform(scrollTo(), click());
        pressBack();
        onView(withId(R.id.viewInsightsInput)).check(matches(isDisplayed()));
    }

    /**
     * Deletes seeded expenses from the isolated store.
     */
    private void clearExpenses() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() ->
                homeScreenFixture.getApplication().getExpenseService().getExpenses()
                        .forEach(expense -> homeScreenFixture.getApplication()
                                .getExpenseService()
                                .deleteExpense(expense.getId())));
    }

    /**
     * Adds current and previous month purchases to the isolated store.
     */
    private void addMonthlyExpenses() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            YearMonth currentMonth = YearMonth.now();
            YearMonth previousMonth = currentMonth.minusMonths(1);
            Category shopping = homeScreenFixture.getApplication()
                    .getCategoryService().fetchCategoryByName("Shopping");
            Category health = homeScreenFixture.getApplication()
                    .getCategoryService().fetchCategoryByName("Health");

            addExpense("Previous Shopping", "20.00",
                    previousMonth.atDay(10), shopping);
            addExpense("Current Shopping", "30.00",
                    currentMonth.atDay(15), shopping);
            addExpense("Current Health", "15.00",
                    currentMonth.atDay(18), health);
        });
    }

    /**
     * Adds one valid expense through the application service.
     */
    private void addExpense(String merchant, String amount,
                            LocalDate purchaseDate, Category category) {
        homeScreenFixture.getApplication().getExpenseService().addExpense(
                new Expense.ExpenseBuilder()
                        .merchant(merchant)
                        .amount(amount)
                        .purchaseDate(purchaseDate.toString())
                        .category(category)
                        .notes("")
                        .build());
    }
}
