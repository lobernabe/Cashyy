package ca.umanitoba.comp3350.cashyy.presentation.helpers;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import ca.umanitoba.comp3350.cashyy.objects.Category;

import java.util.ArrayList;
import java.util.List;

/**
 * Displays stored category names and preserves selection across refreshed
 * snapshots.
 */
public final class CategorySpinner {

    /**
     * Utility class; category selection uses the static adapter helpers.
     */
    private CategorySpinner() {
    }

    /**
     * Replaces the spinner choices and retains the previous selection by ID
     * when possible. If that selection disappears while editing, selects the
     * saved expense's category.
     *
     * @param spinner the category selector to populate
     * @param categories the current list of category choices
     * @param historicalCategory the saved expense's fallback category, or
     * {@code null} for a new expense
     */
    public static void setUpCategorySpinner(
            Spinner spinner, List<Category> categories, Category historicalCategory) {
        Category previousSelection = selectedCategory(spinner);
        Context context = spinner.getContext();
        ArrayAdapter<Category> adapter
                = new ArrayAdapter<Category>(
                        context, android.R.layout.simple_spinner_item, new ArrayList<>(categories)) {
            /**
             * Displays the selected category using its explicit name getter.
             */
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView view = (TextView) super.getView(position, convertView, parent);
                view.setText(getItem(position).getName());
                return view;
            }

            /**
             * Displays a category choice using its explicit name getter.
             */
            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                TextView view
                        = (TextView) super.getDropDownView(position, convertView, parent);
                view.setText(getItem(position).getName());
                return view;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        if (previousSelection != null) {
            int index = findPosition(spinner, previousSelection);
            if (index < spinner.getCount()) {
                spinner.setSelection(index);
            } else if (historicalCategory != null) {
                Category fallback = previousSelection.getId() == historicalCategory.getId()
                        ? previousSelection : historicalCategory;
                select(spinner, fallback);
            }
        }
    }

    /**
     * Returns the selected category, or {@code null} when nothing is selected.
     */
    public static Category selectedCategory(Spinner spinner) {
        return (Category) spinner.getSelectedItem();
    }

    /**
     * Selects a category, including a historical choice when editing a saved
     * expense.
     */
    public static void select(Spinner spinner, Category category) {
        int index = findPosition(spinner, category);
        if (index == spinner.getCount()) {
            @SuppressWarnings("unchecked")
            ArrayAdapter<Category> adapter = (ArrayAdapter<Category>) spinner.getAdapter();
            adapter.add(category);
        }
        spinner.setSelection(index);
    }

    /**
     * Finds the choice index by ID or case-insensitive name. Returns the item
     * count when absent.
     */
    private static int findPosition(Spinner spinner, Category category) {
        int index = 0;
        boolean found = false;
        while (index < spinner.getCount() && !found) {
            Category item = (Category) spinner.getItemAtPosition(index);
            found = category.getId() > 0
                    ? item.getId() == category.getId()
                    : item.getName().equalsIgnoreCase(category.getName());
            if (!found) {
                index++;
            }
        }
        return index;
    }
}
