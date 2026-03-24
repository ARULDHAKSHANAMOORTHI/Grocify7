package com.smartgrocery.enums;

public enum ProductCategory {
    FRUITS("Fruits"),
    VEGETABLES("Vegetables"),
    DAIRY("Dairy Products"),
    BAKERY("Bakery & Bread"),
    BEVERAGES("Beverages"),
    SNACKS("Snacks & Chips"),
    GRAINS("Grains & Pulses"),
    MEAT("Meat & Seafood"),
    FROZEN("Frozen Foods"),
    PERSONAL_CARE("Personal Care"),
    HOUSEHOLD("Household"),
    OTHER("Other");

    private final String displayName;

    ProductCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
