package restaurant.service;

import java.util.Comparator;

import restaurant.model.MenuItem;

/** The ways the menu can be sorted. Each option carries its own Comparator. */
public enum MenuSort {
    MENU_ORDER("Menu order", MenuItem.BY_ID),
    NAME_ASC("Name (A\u2013Z)", MenuItem.BY_NAME),
    NAME_DESC("Name (Z\u2013A)", MenuItem.BY_NAME.reversed()),
    PRICE_ASC("Price: low to high", MenuItem.BY_PRICE),
    PRICE_DESC("Price: high to low", MenuItem.BY_PRICE.reversed()),
    CATEGORY("Category", MenuItem.BY_CATEGORY);

    private final String label;
    private final Comparator<MenuItem> comparator;

    MenuSort(String label, Comparator<MenuItem> comparator) {
        this.label = label;
        this.comparator = comparator;
    }

    public Comparator<MenuItem> getComparator() {
        return comparator;
    }

    @Override
    public String toString() {
        return label;
    }
}
