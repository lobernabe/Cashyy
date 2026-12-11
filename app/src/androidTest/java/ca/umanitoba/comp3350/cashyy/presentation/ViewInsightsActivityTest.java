package ca.umanitoba.comp3350.cashyy.presentation;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.hasChildCount;
import static androidx.test.espresso.matcher.ViewMatchers.hasDescendant;
import static androidx.test.espresso.matcher.ViewMatchers.hasErrorText;
import static androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom;
import static androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;

import android.app.Activity;
import android.view.View;
import android.widget.EditText;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry;
import androidx.test.runner.lifecycle.Stage;

import com.google.android.material.card.MaterialCardView;

import org.hamcrest.Matcher;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.time.LocalDate;
import java.time.YearMonth;

import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.business.CategoryService;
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
     * Empty storage displays zero totals and the message for an empty category list.
     */
    @Test
    public void testEmptyStore_WhenOpeningInsights_ThenShowsEmptyState() {
        clearExpenses();
        clearCategories();

        onView(withId(R.id.goToInsightsButton)).perform(click());
        onView(withId(R.id.currentTotalText))
                .check(matches(withText("Current month: $0.00")));
        onView(withId(R.id.previousTotalText))
                .check(matches(withText("Previous month: $0.00")));
        onView(withId(R.id.differenceText))
                .check(matches(withText("Difference: $0.00")));
        onView(withId(R.id.categoryList)).check(matches(hasChildCount(0)));
    }

    /**
     * Acceptance test for #22 and #56. Compare recent monthly totals and
     * see the current month's category rows.
     */
    @Test
    public void testStoredExpenses_WhenOpeningInsights_ThenDisplaysSummaries() {
        clearExpenses();
        addMonthlyExpenses();

        onView(withId(R.id.goToInsightsButton)).perform(click());
        onView(withId(R.id.currentTotalText))
                .check(matches(withText("Current month: $45.00")));
        onView(withId(R.id.previousTotalText))
                .check(matches(withText("Previous month: $20.00")));
        onView(withId(R.id.differenceText))
                .check(matches(withText("Difference: $25.00")));
        onView(withText("Shopping"))
                .perform(scrollTo()).check(matches(isDisplayed()));
        onView(withText("Health"))
                .perform(scrollTo()).check(matches(isDisplayed()));
        onView(withText("Previous month: $20.00 (↑ +50.0%)"))
                .perform(scrollTo()).check(matches(isDisplayed()));
        onView(withText("Previous month: $0.00 (New spending)"))
                .perform(scrollTo()).check(matches(isDisplayed()));
    }

    /**
     * Acceptance test for #64 and #65. Set a monthly budget and a category
     * limit, then see the remaining amounts based on this month's expenses.
     */
    @Test
    public void testBudgets_WhenSetFromInsights_ThenShowsOverallAndCategoryRemaining() {
        clearExpenses();
        addMonthlyExpenses();

        onView(withId(R.id.goToInsightsButton)).perform(click());
        onView(withId(R.id.editOverallBudgetButton)).perform(scrollTo(), click());
        saveBudgetAmount("100.00");
        onView(withId(R.id.overallBudgetText)).check(matches(withText("Budget: $100.00")));
        onView(withId(R.id.budgetRemainingText)).check(matches(withText("REMAINING\n$55.00")));

        Matcher<View> inShoppingCard = isDescendantOfA(allOf(
                isAssignableFrom(MaterialCardView.class), hasDescendant(withText("Shopping"))));
        onView(allOf(withText("Set Budget"), inShoppingCard)).perform(scrollTo(), click());
        saveBudgetAmount("50.00");

        onView(allOf(withText("Budget: $50.00"), inShoppingCard))
                .perform(scrollTo()).check(matches(isDisplayed()));
        onView(allOf(withText("Remaining: $20.00"), inShoppingCard))
                .perform(scrollTo()).check(matches(isDisplayed()));
    }

    /**
     * Acceptance test for #64 and #65. Invalid budget amounts keep the field
     * open for correction. Valid cents save the budget.
     */
    @Test
    public void testBudgetAmounts_WhenInvalid_ThenKeepsBothDialogsOpenForCorrection() {
        onView(withId(R.id.goToInsightsButton)).perform(click());
        onView(withId(R.id.editOverallBudgetButton)).perform(scrollTo(), click());
        assertBudgetAmountRejected("12x3");
        assertBudgetAmountRejected("25.001");
        saveBudgetAmount("100.00");
        onView(withId(R.id.overallBudgetText)).check(matches(withText("Budget: $100.00")));

        Matcher<View> inShoppingCard = isDescendantOfA(allOf(
                isAssignableFrom(MaterialCardView.class), hasDescendant(withText("Shopping"))));
        onView(allOf(withText("Set Budget"), inShoppingCard)).perform(scrollTo(), click());
        assertBudgetAmountRejected("1000000000.00");
        saveBudgetAmount("50.25");
        onView(allOf(withText("Budget: $50.25"), inShoppingCard))
                .perform(scrollTo()).check(matches(isDisplayed()));
    }

    private void assertBudgetAmountRejected(String invalidAmount) {
        saveBudgetAmount(invalidAmount);
        String error = homeScreenFixture.getApplication().getString(R.string.invalid_amount);
        onView(isAssignableFrom(EditText.class)).inRoot(isDialog())
                .check(matches(allOf(isDisplayed(), withText(invalidAmount), hasErrorText(error))));
    }

    private void saveBudgetAmount(String amount) {
        onView(isAssignableFrom(EditText.class)).inRoot(isDialog())
                .perform(replaceText(amount), closeSoftKeyboard());
        onView(withText(R.string.budget_save)).inRoot(isDialog()).perform(click());
    }

    /**
     * Reopening Insights reflects category changes made in the expense form.
     */
    @Test
    public void testCategoryCreatedAndDeleted_WhenReturningToInsights_ThenUpdatesRows() {
        clearCategories();
        String categoryRow = "Bike parts";

        onView(withId(R.id.goToManualExpenseButton)).perform(click());
        onView(withId(R.id.addCategoryButton)).perform(scrollTo(), click());
        onView(withId(R.id.categoryNameInput)).perform(replaceText("Bike parts"), closeSoftKeyboard());
        onView(withText(R.string.category_add_action)).perform(click());
        pressBack();
        onView(withId(R.id.goToInsightsButton)).perform(click());
        onView(withText(categoryRow)).perform(scrollTo()).check(matches(isDisplayed()));
        pressBack();

        onView(withId(R.id.goToManualExpenseButton)).perform(click());
        onView(withId(R.id.manageCategoriesButton)).perform(scrollTo(), click());
        onView(withText(R.string.pop_delete_category)).perform(click());
        onView(withText(R.string.delete)).inRoot(isDialog()).perform(click());
        onView(withText(R.string.ok)).inRoot(isDialog()).perform(click());
        pressBack();
        onView(withId(R.id.goToInsightsButton)).perform(click());
        onView(withText(categoryRow)).check(doesNotExist());
        onView(withId(R.id.categoryList)).check(matches(hasChildCount(0)));
    }

    /**
     * Acceptance test for #72. The Insights back control returns to the
     * expense list and its navigation controls.
     */
    @Test
    public void testBackControl_WhenLeavingInsights_ThenReturnsToHome() {
        onView(withId(R.id.goToInsightsButton)).perform(click());
        onView(withId(R.id.backToMainButton)).perform(click());
        onView(withId(R.id.goToInsightsButton)).check(matches(isDisplayed()));
        onView(withId(R.id.expenseList)).check(matches(isDisplayed()));
    }

    /**
     * Pressing Android Back also leaves the insights screen.
     */
    @Test
    public void testAndroidBack_WhenLeavingInsights_ThenReturnsToHome() {
        onView(withId(R.id.goToInsightsButton)).perform(click());
        pressBack();
        onView(withId(R.id.goToInsightsButton)).check(matches(isDisplayed()));
    }

    /**
     * Deletes seeded expenses from the isolated store.
     */
    private void clearExpenses() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            homeScreenFixture.getApplication().getExpenseService().getExpenses()
                    .forEach(expense -> homeScreenFixture.getApplication()
                            .getExpenseService()
                            .deleteExpense(expense.getId()));
            for (Activity activity : ActivityLifecycleMonitorRegistry.getInstance()
                    .getActivitiesInStage(Stage.RESUMED)) {
                if (activity instanceof ViewExpensesActivity) {
                    ((ViewExpensesActivity) activity).displayExpenses();
                }
            }
        });
    }

    /**
     * Deletes category choices from the isolated store.
     */
    private void clearCategories() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            CategoryService categories = homeScreenFixture.getApplication().getCategoryService();
            for (Category category : categories.getCategories()) {
                categories.deleteCategory(category.getId());
            }
        });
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
