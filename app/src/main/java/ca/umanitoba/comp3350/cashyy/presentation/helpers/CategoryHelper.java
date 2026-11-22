package ca.umanitoba.comp3350.cashyy.presentation.helpers;

import android.app.Activity;
import android.view.View;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.Spinner;

import androidx.appcompat.app.AlertDialog;

import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.business.CategoryService;
import ca.umanitoba.comp3350.cashyy.business.exceptions.CategoryAlreadyExistsException;
import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidCategoryNameException;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.StorageException;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

/** Shared category controls for manual entry, editing, and receipt review. */
public final class CategoryHelper {
    /**
     * Utility class sharing category dialogs across expense forms.
     */
    private CategoryHelper() {}

    /**
     * Opens a category name dialog and refreshes the target spinner after saving.
     */
    public static void showCategoryDialog(
            Activity activity,
            View categoryForm,
            Spinner categorySpinner,
            CategoryService categoryService) {
        showCategoryDialog(activity, categoryForm, categorySpinner, null, categoryService);
    }

    /**
     * Opens a category name dialog and refreshes the target spinner after saving.
     */
    public static void showCategoryDialog(
            Activity activity,
            View categoryForm,
            Spinner categorySpinner,
            Category selectedCategory,
            CategoryService categoryService) {
        EditText categoryNameInput = categoryForm.findViewById(R.id.categoryNameInput);
        if (selectedCategory != null) {
            categoryNameInput.setText(selectedCategory.getName());
        }
        AlertDialog dialog =
                new MaterialAlertDialogBuilder(activity)
                        .setView(categoryForm)
                        .setNegativeButton(R.string.category_cancel_action, null)
                        .setPositiveButton(
                                selectedCategory == null
                                        ? R.string.category_add_action
                                        : R.string.category_save_action,
                                null)
                        .create();
        dialog.setOnShowListener(
                ignored ->
                        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                                .setOnClickListener(
                                        view -> {
                                            try {
                                                String categoryName =
                                                        categoryNameInput.getText().toString();
                                                Category savedCategory = null;
                                                if (selectedCategory == null) {
                                                    Category newCategory =
                                                            new Category.CategoryBuilder()
                                                                    .name(categoryName)
                                                                    .build();
                                                    savedCategory =
                                                            categoryService.addCategory(newCategory);
                                                } else {
                                                    Category editedCategory = selectedCategory.toBuilder()
                                                                    .name(categoryName)
                                                                    .build();
                                                    if (categoryService.updateCategory(editedCategory)) {
                                                        savedCategory = editedCategory;
                                                    } else {
                                                        categoryNameInput.setError(
                                                                activity.getString(
                                                                        R.string.category_missing));
                                                    }
                                                }
                                                if (savedCategory != null) {
                                                    CategorySpinner.setUpCategorySpinner(
                                                            categorySpinner,
                                                            categoryService.getCategories());
                                                    if (selectedCategory == null) {
                                                        CategorySpinner.select(categorySpinner, savedCategory);
                                                    }
                                                    dialog.dismiss();
                                                }
                                            } catch (CategoryAlreadyExistsException exception) {
                                                categoryNameInput.setError(
                                                        activity.getString(
                                                                R.string.category_duplicate));
                                            } catch (InvalidCategoryNameException exception) {
                                                categoryNameInput.setError(
                                                        activity.getString(
                                                                R.string.category_name_invalid));
                                            } catch (StorageException exception) {
                                                Messages.storageOperationFailure(
                                                        activity, exception);
                                            }
                                        }));
        dialog.show();
    }

    /**
     * Shows category rename/delete actions and dispatches the selected operation.
     */
    public static void buttonEditCategoriesInternal(
            Activity activity,
            View anchor,
            View categoryForm,
            CategoryService categoryService,
            Spinner categorySpinner) {
        PopupMenu menu = new PopupMenu(activity, anchor);
        menu.getMenuInflater().inflate(R.menu.pop_edit_categories, menu.getMenu());
        menu.setOnMenuItemClickListener(
                item -> {
                    boolean handled = false;
                    if (item.getItemId() == R.id.action_rename_category) {
                        chooseCategory(
                                activity, categoryForm, categorySpinner, categoryService, false);
                        handled = true;
                    }
                    if (item.getItemId() == R.id.action_delete_category) {
                        chooseCategory(
                                activity, categoryForm, categorySpinner, categoryService, true);
                        handled = true;
                    }
                    return handled;
                });
        menu.show();
    }

    /**
     * Lets the user select a current category for rename or deletion.
     */
    private static void chooseCategory(
            Activity activity,
            View categoryForm,
            Spinner categorySpinner,
            CategoryService categoryService,
            boolean deleting) {
        try {
            List<Category> categories = categoryService.getCategories();
            if (categories.isEmpty()) {
                Messages.noCategories(activity, activity.getString(R.string.category_none));
            } else {
                String[] categoryNames = new String[categories.size()];
                for (int index = 0; index < categoryNames.length; index++) {
                    categoryNames[index] = categories.get(index).getName();
                }
                int[] selectedCategoryIndex = {0};
                new MaterialAlertDialogBuilder(activity)
                        .setTitle(
                                deleting
                                        ? R.string.category_delete_title
                                        : R.string.category_rename_title)
                        .setSingleChoiceItems(
                                categoryNames,
                                0,
                                (dialog, which) -> selectedCategoryIndex[0] = which)
                        .setNegativeButton(R.string.category_cancel_action, null)
                        .setPositiveButton(
                                deleting ? R.string.delete : R.string.rename,
                                (dialog, which) -> {
                                    Category category = categories.get(selectedCategoryIndex[0]);
                                    if (!deleting) {
                                        showCategoryDialog(
                                                activity,
                                                categoryForm,
                                                categorySpinner,
                                                category,
                                                categoryService);
                                    } else {
                                        try {
                                            if (categoryService.deleteCategory(category.getId())) {
                                                CategorySpinner.setUpCategorySpinner(
                                                        categorySpinner,
                                                        categoryService.getCategories());
                                                Messages.categoryDeleted(
                                                        activity,
                                                        activity.getString(
                                                                R.string.category_deleted_format,
                                                                category.getName()));
                                            }
                                        } catch (StorageException exception) {
                                            Messages.storageOperationFailure(activity, exception);
                                        }
                                    }
                                })
                        .show();
            }
        } catch (StorageException exception) {
            Messages.storageOperationFailure(activity, exception);
        }
    }
}
