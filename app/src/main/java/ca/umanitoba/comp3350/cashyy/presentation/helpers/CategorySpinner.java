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

/** Displays stored category names and preserves selection across refreshed snapshots. */
public final class CategorySpinner {
    /**
     * Utility class; category selection uses the static adapter helpers.
     */
    private CategorySpinner() {}

    /** Binds category objects using explicit name labels in both spinner views. */
    public static void setUpCategorySpinner(Spinner spinner, List<Category> categories) {
        Category previousSelection = selectedCategory(spinner);
        Context context = spinner.getContext();
        ArrayAdapter<Category> adapter =
                new ArrayAdapter<Category>(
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
                        TextView view =
                                (TextView) super.getDropDownView(position, convertView, parent);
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
            }
        }
    }

    /** Returns the selected category, or null when there are no choices. */
    public static Category selectedCategory(Spinner spinner) {
        return (Category) spinner.getSelectedItem();
    }

    /** Selects a category, including a historical choice when editing a saved expense. */
    public static void select(Spinner spinner, Category category) {
        int index = findPosition(spinner, category);
        if (index == spinner.getCount()) {
            @SuppressWarnings("unchecked")
            ArrayAdapter<Category> adapter = (ArrayAdapter<Category>) spinner.getAdapter();
            adapter.add(category);
        }
        spinner.setSelection(index);
    }

    /** Finds a stored ID, or a name when an unsaved value has no ID yet. */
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
