package ca.umanitoba.comp3350.cashyy.presentation.helpers;

import android.app.Activity;
import android.view.View;
import android.widget.EditText;
import android.widget.PopupMenu;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.business.CategoryService;
import ca.umanitoba.comp3350.cashyy.business.ExpenseService;
import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.StorageException;
import ca.umanitoba.comp3350.cashyy.presentation.ViewExpensesActivity;

public class ExpenseFilterHelper {
    private final Activity activity;
    private final ExpenseService expenseService;
    private final CategoryService categoryService;

    public ExpenseFilterHelper(Activity activity, ExpenseService expenseService, CategoryService categoryService) {
        this.activity = activity;
        this.expenseService = expenseService;
        this.categoryService = categoryService;
    }

    /**
     * Loads current choices and binds the form's category buttons.
     * @param manageButton the button that opens the rename and delete menu
     */
    public void bind(View manageButton) {
        manageButton.setOnClickListener(this::showManagementMenu);
    }

    /**
     * Shows rename and delete actions for the live category list.
     */
    private void showManagementMenu(View anchor) {
        PopupMenu menu = new PopupMenu(activity, anchor);
        menu.getMenuInflater().inflate(R.menu.pop_filter_options, menu.getMenu());
        menu.setOnMenuItemClickListener(item -> {
            boolean categoryFilter = item.getItemId() == R.id.action_filter_by_category;
            boolean dateFilter = item.getItemId() == R.id.action_filter_by_date;
            boolean filterHandler = categoryFilter || dateFilter;
            if (filterHandler) {
                if (categoryFilter) {
                    chooseCategoryToFilter(((ViewExpensesActivity) activity)::displayFilteredExpenses);
                } else {
                    chooseDateToFilter(((ViewExpensesActivity) activity)::displayFilteredExpenses);
                }
            }
            return filterHandler;
        });
        menu.show();
    }

    private void chooseCategoryToFilter(Consumer<List<Expense>> onfiltered) {
        List<Category> categories = categoryService.getCategories();
        if (categories.isEmpty()) {
            Messages.noCategories(activity, activity.getString(R.string.category_none));
        } else {
            String[] names = categories.stream().map(Category::getName).toArray(String[]::new);
            int[] selectedIndex = {0};
            new MaterialAlertDialogBuilder(activity)
                    .setTitle(R.string.filter_category_title)
                    .setSingleChoiceItems(names, 0, (dialog, which) -> selectedIndex[0] = which)
                    .setNegativeButton(R.string.cancel, null)
                    .setPositiveButton(R.string.filter, (dialog, which) -> {
                        Category category = categories.get(selectedIndex[0]);
                        try {
                            List<Expense> filteredExpenses = expenseService.getFilteredExpensesByCategory(category);
                            onfiltered.accept(filteredExpenses);
                        } catch (StorageException se) {
                            Messages.storageLoadFailure(activity, se);
                        }
                    })
                    .show();
        }
    }

    private void chooseDateToFilter(Consumer<List<Expense>> onfiltered) {
        View dialogView = activity.getLayoutInflater().inflate(R.layout.dialog_date_filter, null);
        EditText startDateInput = dialogView.findViewById(R.id.startDateInput);
        EditText endDateInput = dialogView.findViewById(R.id.endDateInput);

        DatePicker.setUpDatePicker(activity, startDateInput);
        DatePicker.setUpDatePicker(activity, endDateInput);

        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.filter_date_title)
                .setView(dialogView)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.filter, (dialog, which) ->  {
                    String startDate = startDateInput.getText().toString();
                    String endDate = endDateInput.getText().toString();
                    List<Expense> filteredExpenses =  filterByDates(startDate, endDate);
                    onfiltered.accept(filteredExpenses);
                })
                .show();
    }

    private List<Expense> filterByDates(String startDateInput, String endDateInput) {
        LocalDate startDate = LocalDate.parse(startDateInput);
        LocalDate endDate = LocalDate.parse(endDateInput);
        LocalDate currDate = LocalDate.now();

        if (startDate.isAfter(currDate) || endDate.isAfter(currDate)) {
            Messages.filterDatesFailure(activity, "Start/End Date cannot be in the future.");
        } else if (startDate.isAfter(endDate)) {
            Messages.filterDatesFailure(activity, "Start date cannot be after end date.");
        }

        try {
            return expenseService.getFilteredExpensesByDate(startDate, endDate);
        } catch (StorageException se) {
            Messages.storageLoadFailure(activity, se);
            return Collections.emptyList();
        }
    }
}


