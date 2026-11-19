package ca.umanitoba.comp3350.cashyy.objects;

import androidx.annotation.NonNull;

import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidCategoryNameException;

public class Category {
    private String name;
    private final boolean custom;

    private Category(CategoryBuilder builder) {
        this.name = builder.name;
        this.custom = builder.custom;
    }

    public String getName() {
        return this.name;
    }

    public boolean isCustom() {
        return this.custom;
    }

    public void setName(String newName) {
        this.name = newName;
    }

    @NonNull
    @Override
    public String toString() {
        if (this.name == null || this.name.isEmpty()) return "";
        return this.name.substring(0,1).toUpperCase() + this.name.substring(1).toLowerCase();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Category category = (Category) o;
        return name != null && name.equalsIgnoreCase(category.name);
    }

    @Override
    public int hashCode() {
        return name != null ? name.toLowerCase().hashCode() : 0;
    }

    public static class CategoryBuilder {
        private final String name;
        private boolean custom;

        public CategoryBuilder(String name) {
            if (name == null || name.trim().isEmpty()) {
                throw new InvalidCategoryNameException();
            }
            this.name = name;
            this.custom = false;
        }

        public CategoryBuilder isCustom(boolean custom) {
            this.custom = custom;
            return this;
        }

        public Category build() {
            return new Category(this);
        }
    }
}
