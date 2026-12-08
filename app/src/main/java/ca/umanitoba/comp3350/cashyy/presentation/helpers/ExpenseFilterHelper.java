package ca.umanitoba.comp3350.cashyy.presentation.helpers;

import android.app.Activity;
import android.view.View;
import android.widget.EditText;
import android.widget.PopupMenu;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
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
    private final BiConsumer<List<Expense>, String> onFiltered;

    public ExpenseFilterHelper(Activity activity, ExpenseService expenseService, CategoryService categoryService,
                               BiConsumer<List<Expense>, String> onFiltered) {
        this.activity = activity;
        this.expenseService = expenseService;
        this.categoryService = categoryService;
        this.onFiltered = onFiltered;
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
            boolean handled = false;

            if (item.getItemId() == R.id.action_filter_by_category) {
                handled = true;
                chooseCategoryToFilter(onFiltered);
            } else if (item.getItemId() == R.id.action_filter_by_date) {
                handled = true;
                chooseDateToFilter(onFiltered);
            }
            return handled;
        });
        menu.show();
    }

    private void chooseCategoryToFilter(BiConsumer<List<Expense>, String> onfiltered) {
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
                            ((ViewExpensesActivity) activity).updateActiveCategoryState(category);
                            String desc = String.format("Category: %s", category.getName());
                            onfiltered.accept(filteredExpenses, desc);
                        } catch (StorageException se) {
                            Messages.storageLoadFailure(activity, se);
                        }
                    })
                    .show();
        }
    }

    private void chooseDateToFilter(BiConsumer<List<Expense>, String> onfiltered) {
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
                    if (startDate.trim().isEmpty()) {
                        Messages.filterDatesFailure(activity, "Please select a start date.");
                    } else if (endDate.trim().isEmpty()) {
                        Messages.filterDatesFailure(activity, "Please select an end date.");
                    } else {
                        Optional<List<Expense>> filteredExpenses = filterByDates(startDate, endDate);
                        if (filteredExpenses.isPresent()) {
                            String desc = String.format("Dates: %s to %s", startDate, endDate);
                            onfiltered.accept(filteredExpenses.get(), desc);
                        }
                    }
                })
                .show();
    }

    private Optional<List<Expense>> filterByDates(String startDateInput, String endDateInput) {
        Optional<List<Expense>> filteredExpenses = Optional.empty();
        if (startDateInput == null || startDateInput.trim().isEmpty() || endDateInput == null || endDateInput.trim().isEmpty()) {
            Messages.filterDatesFailure(activity, "Please select both start and end dates.");
        } else {
            try {
                LocalDate startDate = LocalDate.parse(startDateInput);
                LocalDate endDate = LocalDate.parse(endDateInput);
                LocalDate currDate = LocalDate.now();

                if (startDate.isAfter(currDate) || endDate.isAfter(currDate)) {
                    Messages.filterDatesFailure(activity, "Start/End Date cannot be in the future.");
                } else if (startDate.isAfter(endDate)) {
                    Messages.filterDatesFailure(activity, "Start date cannot be after end date.");
                } else {
                    try {
                        filteredExpenses = Optional.of(expenseService.getFilteredExpensesByDate(startDate, endDate));
                        ((ViewExpensesActivity) activity).updateActiveDateState(startDate, endDate);
                    } catch (StorageException se) {
                        Messages.storageLoadFailure(activity, se);
                    }
                }
            } catch (DateTimeParseException dtpe) {
                Messages.filterDatesFailure(activity, "Please enter valid dates (YYYY-MM-DD).");
            }
        }

        return filteredExpenses;
    }
}


