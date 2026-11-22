package ca.umanitoba.comp3350.cashyy.presentation.helpers;

import android.annotation.SuppressLint;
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

/**
 * Wires category controls for manual entry, editing, and receipt review.
 */
public final class CategoryHelper {

    private final Activity activity;
    private final Spinner spinner;
    private final CategoryService service;
    private final Category historicalCategory;

    /**
     * Creates the shared category controls for one expense form.
     *
     * @param activity the activity that hosts the dialogs
     * @param spinner the form's category selector
     * @param service the category service used to load and modify choices
     * @param historicalCategory the saved expense's category, or {@code null}
     * for a new expense
     */
    public CategoryHelper(Activity activity, Spinner spinner, CategoryService service,
            Category historicalCategory) {
        this.activity = activity;
        this.spinner = spinner;
        this.service = service;
        this.historicalCategory = historicalCategory;
    }

    /**
     * Loads current choices and binds the form's category buttons.
     *
     * @param addButton the button that opens category creation
     * @param manageButton the button that opens the rename and delete menu
     * @throws StorageException if the initial choice list cannot be read
     */
    public void bind(View addButton, View manageButton) {
        CategorySpinner.setUpCategorySpinner(spinner, service.getCategories(), historicalCategory);
        addButton.setOnClickListener(view -> showCategoryDialog(null));
        manageButton.setOnClickListener(this::showManagementMenu);
    }

    /**
     * Opens a name form for a new category or a selected category to rename.
     */
    @SuppressLint("InflateParams")
    private void showCategoryDialog(Category category) {
        View form = activity.getLayoutInflater().inflate(R.layout.category_form, null);
        EditText nameInput = form.findViewById(R.id.categoryNameInput);
        if (category != null) {
            nameInput.setText(category.getName());
        }
        AlertDialog dialog = new MaterialAlertDialogBuilder(activity)
                .setView(form)
                .setNegativeButton(R.string.category_cancel_action, null)
                .setPositiveButton(category == null ? R.string.category_add_action : R.string.category_save_action, null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> saveCategory(dialog, nameInput, category)));
        dialog.show();
    }

    /**
     * Leaves invalid input on screen and closes the form only after a
     * successful write.
     */
    private void saveCategory(AlertDialog dialog, EditText nameInput, Category category) {
        try {
            Category.CategoryBuilder builder = category == null
                    ? new Category.CategoryBuilder() : category.toBuilder();
            Category updated = builder.name(nameInput.getText().toString()).build();
            if (category == null) {
                service.addCategory(updated);
                dialog.dismiss();
                refreshChoices(updated);
            } else if (service.updateCategory(updated)) {
                dialog.dismiss();
                refreshChoices(null);
            } else {
                nameInput.setError(activity.getString(R.string.category_missing));
            }
        } catch (CategoryAlreadyExistsException exception) {
            nameInput.setError(activity.getString(R.string.category_duplicate));
        } catch (InvalidCategoryNameException exception) {
            nameInput.setError(activity.getString(R.string.category_name_invalid));
        } catch (StorageException exception) {
            Messages.storageOperationFailure(activity, exception);
        }
    }

    /**
     * Shows rename and delete actions for the live category list.
     */
    private void showManagementMenu(View anchor) {
        PopupMenu menu = new PopupMenu(activity, anchor);
        menu.getMenuInflater().inflate(R.menu.pop_edit_categories, menu.getMenu());
        menu.setOnMenuItemClickListener(item -> {
            boolean deleting = item.getItemId() == R.id.action_delete_category;
            boolean handled = deleting || item.getItemId() == R.id.action_rename_category;
            if (handled) {
                chooseCategory(deleting);
            }
            return handled;
        });
        menu.show();
    }

    /**
     * Lets the user choose the category to rename or delete.
     */
    private void chooseCategory(boolean deleting) {
        try {
            List<Category> categories = service.getCategories();
            if (categories.isEmpty()) {
                Messages.noCategories(activity, activity.getString(R.string.category_none));
            } else {
                String[] names = categories.stream().map(Category::getName).toArray(String[]::new);
                int[] selectedIndex = {0};
                new MaterialAlertDialogBuilder(activity)
                        .setTitle(deleting ? R.string.category_delete_title : R.string.category_rename_title)
                        .setSingleChoiceItems(names, 0, (dialog, which) -> selectedIndex[0] = which)
                        .setNegativeButton(R.string.category_cancel_action, null)
                        .setPositiveButton(deleting ? R.string.delete : R.string.rename, (dialog, which) -> {
                            Category category = categories.get(selectedIndex[0]);
                            if (deleting) {
                                deleteSelectedCategory(category);
                            } else {
                                showCategoryDialog(category);
                            }
                        })
                        .show();
            }
        } catch (StorageException exception) {
            Messages.storageOperationFailure(activity, exception);
        }
    }

    /**
     * Deletes by ID and uses the selected category's name in the confirmation.
     */
    private void deleteSelectedCategory(Category category) {
        try {
            if (service.deleteCategory(category.getId())) {
                if (refreshChoices(null)) {
                    Messages.categoryDeleted(activity,
                            activity.getString(R.string.category_deleted_format, category.getName()));
                }
            } else {
                Messages.noCategories(activity, activity.getString(R.string.category_missing));
            }
        } catch (StorageException exception) {
            Messages.storageOperationFailure(activity, exception);
        }
    }

    /**
     * Reloads choices after a successful change and reports a separate failure
     * if the read fails.
     *
     * @param newSelection the newly added category to select, or {@code null}
     * to retain the current choice
     * @return whether the choice list was reloaded
     */
    private boolean refreshChoices(Category newSelection) {
        boolean refreshed = false;
        try {
            CategorySpinner.setUpCategorySpinner(spinner, service.getCategories(), historicalCategory);
            if (newSelection != null) {
                CategorySpinner.select(spinner, newSelection);
            }
            refreshed = true;
        } catch (StorageException exception) {
            Messages.categoryRefreshFailure(activity, exception);
        }
        return refreshed;
    }
}
