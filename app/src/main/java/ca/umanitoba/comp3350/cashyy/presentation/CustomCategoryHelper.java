package ca.umanitoba.comp3350.cashyy.presentation;

import android.app.Activity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.Spinner;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.business.CategoryService;
import ca.umanitoba.comp3350.cashyy.business.exceptions.CategoryAlreadyExistsException;
import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidCategoryNameException;

public class CustomCategoryHelper {


    /**
     * Overload method for custom category creation dialog, created to avoid passing null.
     */
    public static void showCustomCategoryDialog(Activity activity, View dialogView, Spinner categorySpinner, CategoryService categoryService) {
        showCustomCategoryDialogInternal(activity, dialogView, categorySpinner, null, categoryService);
    }

    /**
     * Overload method for custom category rename dialog, created to avoid passing null.
     */
    public static void showCustomCategoryDialog(Activity activity, View dialogView, Spinner categorySpinner, Category selectedCategory, CategoryService categoryService) {
        showCustomCategoryDialogInternal(activity, dialogView, categorySpinner, selectedCategory, categoryService);
    }

    /**
     * Displays a Material Alert dialog that allows user to input a name for a custom category
     * they want to add to their application. If a selectedCategory is provided this method acts
     * similarly for renaming that provided category.
     * @param selectedCategory  The category to be renamed. If null provided, add new custom category.
     */
    public static void showCustomCategoryDialogInternal(Activity activity, View dialogView, Spinner categorySpinner, Category selectedCategory, CategoryService categoryService) {
        EditText categoryInput = dialogView.findViewById(R.id.customCategoryInput);
        ArrayList<Category> categories = (ArrayList<Category>) categoryService.getCategories();
        boolean rename = (selectedCategory != null);

        if (rename) {
            categoryInput.setText(selectedCategory.getName());
        }

        String positiveButtonLabel = rename ? "Save" : "Add";

        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(activity)
                .setView(dialogView)
                .setNegativeButton("Cancel", null)
                .setPositiveButton(positiveButtonLabel, (dialog, which) -> {
                    String categoryName = categoryInput.getText().toString().trim();
                    if (!rename) {
                        try {
                            Category category = categoryService.createCustomCategory(categoryName);
                            if (category != null) {
                                Messages.customCategoryAddSuccess(activity, "Success!");
                                categorySpinner.setSelection(categories.size() - 1);
                            }
                        } catch (CategoryAlreadyExistsException caee) {
                            Messages.customCategoryAddFailure(activity, "Category with this name already exists.");
                        } catch (InvalidCategoryNameException cce) {
                            Messages.customCategoryAddFailure(activity, "Category name cannot be empty.");
                        }
                    } else {
                        try {
                            categoryService.updateCategory(selectedCategory, categoryName);
                            ((ArrayAdapter<?>) categorySpinner.getAdapter()).notifyDataSetChanged();
                        } catch (CategoryAlreadyExistsException caee) {
                            Messages.customCategoryAddFailure(activity, "Category with this name already exists.");
                        } catch (InvalidCategoryNameException cce) {
                            Messages.customCategoryAddFailure(activity, "Category name cannot be empty.");
                        }

                    }
                });

        buildDialog(activity, builder);
    }

    /**
     * This method intends to show a list of custom categories. A user can select a category and choose to rename it.
     * @param customCategories  List of all custom categories from the database.
     */
    public static void showRenameCategoryListDialog(Activity activity, View dialogView, Spinner categorySpinner, List<Category> customCategories, CategoryService categoryService) {
        if (customCategories == null || customCategories.isEmpty()) {
            Messages.noCustomCategories(activity, "No Custom Categories Exist.");
        } else {
            String[] customCategoryList = createCategoryList(customCategories);
            final int[] selectedIndex = {0};
            MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(activity)
                    .setTitle("Select category to rename")
                    .setSingleChoiceItems(customCategoryList, 0, (dialog, which) -> {selectedIndex[0] = which;})
                    .setPositiveButton(R.string.rename, (dialog, which) -> {
                        Category selectedCategory = customCategories.get(selectedIndex[0]);
                        CustomCategoryHelper.showCustomCategoryDialog(activity, dialogView, categorySpinner, selectedCategory, categoryService);
                    })
                    .setNegativeButton("Cancel", null);

            buildDialog(activity, builder);
        }
    }

    /**
     * This method intends to show a list of custo categories, allowing user to delete their selected category from the list.
     * @param customCategories  List of all custom categories from the database.
     */
    public static void showDeleteCategoryDialog(Activity activity, Spinner categorySpinner, List<Category> customCategories, CategoryService categoryService) {
        if (customCategories == null || customCategories.isEmpty()) {
            Messages.noCustomCategories(activity, "No Custom Categories Exist.");
        } else {
            String[] customCategoryList = createCategoryList(customCategories);
            final int[] selectedIndex = {0};
            MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(activity)
                    .setTitle("Select category to delete")
                    .setSingleChoiceItems(customCategoryList, 0, (dialog, which) -> {selectedIndex[0] = which;})
                    .setPositiveButton(R.string.delete, (dialog, which) -> {
                        Category selectedCategory = customCategories.get(selectedIndex[0]);
                        if (categoryService.deleteCategory(selectedCategory)) {
                            Messages.customCategoryDeleted(activity, String.format("Category %s deleted.", selectedCategory.getName()));
                            ((ArrayAdapter<?>) categorySpinner.getAdapter()).notifyDataSetChanged();
                        }
                    })
                    .setNegativeButton("Cancel", null);

            buildDialog(activity, builder);
        }
    }

    /**
     * Calls the method that presents the custom category add dialog.
     *
     * @param view the add custom category button
     */
    public static void buttonEditCategoriesInternal(Activity activity, View view, View dialog, CategoryService categoryService, Spinner categorySpinner) {
        PopupMenu popupMenu = new PopupMenu(activity, view);
        popupMenu.getMenuInflater().inflate(R.menu.pop_edit_categories, popupMenu.getMenu());

        ArrayList<Category> customCategories = (ArrayList<Category>) categoryService.getCustomCategories();

        popupMenu.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.action_rename_category) {
                CustomCategoryHelper.showRenameCategoryListDialog(activity, dialog, categorySpinner, customCategories, categoryService);
                return true;
            } else if (id == R.id.action_delete_category) {
                CustomCategoryHelper.showDeleteCategoryDialog(activity, categorySpinner, customCategories, categoryService);
                return true;
            }
            return false;
        });

        popupMenu.show();
    }

    /**
     * Gets material alert dialog, builds an alert dialog from it and set button colors
     * @param builder
     */
    private static void buildDialog(Activity activity, MaterialAlertDialogBuilder builder) {
        AlertDialog dialog = builder.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(ContextCompat.getColor(activity, R.color.secondary_color));
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(ContextCompat.getColor(activity, R.color.secondary_color));
    }


    private static String[] createCategoryList(List<Category> customCategories) {
        String[] list = new String[customCategories.size()];
        for (int i = 0; i < customCategories.size(); i++) {
            list[i] = customCategories.get(i).toString();
        }
        return list;
    }
}
