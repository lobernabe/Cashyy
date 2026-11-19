package ca.umanitoba.comp3350.cashyy.presentation;

import android.app.Activity;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import java.util.ArrayList;
import ca.umanitoba.comp3350.cashyy.objects.Category;


public class CategorySpinner {
    /**
     * Adds the expense categories to the dropdown.
     */
    public static void setUpCategorySpinner(Activity activity, Spinner categorySpinner, ArrayList<Category> categories) {
        ArrayAdapter<Category> adapter = new ArrayAdapter<>(activity,
                android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(adapter);
    }
}
