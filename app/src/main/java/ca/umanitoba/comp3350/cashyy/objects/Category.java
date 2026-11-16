package ca.umanitoba.comp3350.cashyy.objects;

import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidCategoryNameException;

public class Category {
    private final String name;

    private Category(CategoryBuilder builder) {
        this.name = builder.name;
    }

    public String getName() {
        return this.name;
    }

    public static class CategoryBuilder {
        private final String name;

        public CategoryBuilder(String name) {
            if (name == null || name.trim().isEmpty()) {
                throw new InvalidCategoryNameException();
            }
            this.name = name;
        }

        public Category build() {
            return new Category(this);
        }
    }
}
