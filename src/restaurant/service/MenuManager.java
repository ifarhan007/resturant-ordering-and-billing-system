package restaurant.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import restaurant.exception.InvalidInputException;
import restaurant.exception.ItemNotFoundException;
import restaurant.model.Category;
import restaurant.model.MenuItem;
import restaurant.util.Algorithms;
import restaurant.util.SearchResult;

/**
 * Menu management module: create, view, update and remove menu items.
 * <p>
 * Data structures (as planned in the presentation):
 * <ul>
 *   <li>{@code HashMap<Integer, MenuItem>} - item ID to item, O(1) lookup when an order is built</li>
 *   <li>{@code ArrayList<MenuItem>} - keeps the menu in display order</li>
 *   <li>a cached name-sorted list for O(log n) binary search, rebuilt only when the menu changes</li>
 * </ul>
 */
public class MenuManager {

    private final Map<Integer, MenuItem> itemsById = new HashMap<>();
    private final List<MenuItem> items = new ArrayList<>();
    private List<MenuItem> sortedByName;
    private int nextId = 1;

    // ------------------------------------------------------------------ create / update / delete

    public MenuItem addItem(String name, Category category, BigDecimal price, String description, boolean available) {
        MenuItem item = new MenuItem(nextId, name, category, price, description, available); // validates
        ensureUniqueName(item.getName(), -1);
        nextId++;
        store(item);
        return item;
    }

    /** Adds an item loaded from disk, keeping its ID. */
    public void restoreItem(MenuItem item) {
        if (itemsById.containsKey(item.getId())) {
            throw new InvalidInputException("Duplicate item ID " + item.getId());
        }
        store(item);
        nextId = Math.max(nextId, item.getId() + 1);
    }

    private void store(MenuItem item) {
        items.add(item);
        itemsById.put(item.getId(), item);
        sortedByName = null;
    }

    /**
     * Updates every field at once. The new values are validated on a temporary object first,
     * so a bad value never leaves the item half-updated.
     */
    public MenuItem updateItem(int id, String name, Category category, BigDecimal price, String description, boolean available) {
        MenuItem item = getItem(id);
        MenuItem check = new MenuItem(id, name, category, price, description, available);
        ensureUniqueName(check.getName(), id);
        item.setName(check.getName());
        item.setCategory(check.getCategory());
        item.setPrice(check.getPrice());
        item.setDescription(check.getDescription());
        item.setAvailable(check.isAvailable());
        sortedByName = null;
        return item;
    }

    public MenuItem setAvailable(int id, boolean available) {
        MenuItem item = getItem(id);
        item.setAvailable(available);
        return item;
    }

    public MenuItem removeItem(int id) {
        MenuItem item = getItem(id);
        items.remove(item);
        itemsById.remove(id);
        sortedByName = null;
        return item;
    }

    public void clear() {
        items.clear();
        itemsById.clear();
        sortedByName = null;
        nextId = 1;
    }

    private void ensureUniqueName(String name, int ignoreId) {
        for (MenuItem other : items) {
            if (other.getId() != ignoreId && other.getName().equalsIgnoreCase(name.trim())) {
                throw new InvalidInputException("\"" + other.getName() + "\" is already on the menu");
            }
        }
    }

    // ------------------------------------------------------------------ read

    /** O(1) HashMap lookup. */
    public MenuItem getItem(int id) {
        MenuItem item = itemsById.get(id);
        if (item == null) {
            throw new ItemNotFoundException("No menu item with ID " + id);
        }
        return item;
    }

    public MenuItem findItem(int id) {
        return itemsById.get(id);
    }

    public boolean contains(int id) {
        return itemsById.containsKey(id);
    }

    public List<MenuItem> getAllItems() {
        return Collections.unmodifiableList(new ArrayList<>(items));
    }

    public List<MenuItem> getByCategory(Category category) {
        List<MenuItem> result = new ArrayList<>();
        for (MenuItem item : items) {
            if (item.getCategory() == category) {
                result.add(item);
            }
        }
        return result;
    }

    public int size() {
        return items.size();
    }

    public int getAvailableCount() {
        int n = 0;
        for (MenuItem item : items) {
            if (item.isAvailable()) {
                n++;
            }
        }
        return n;
    }

    // ------------------------------------------------------------------ search & sort

    /** Linear search: every item whose name contains the text. O(n). */
    public SearchResult<MenuItem> searchContains(String text) {
        final String q = text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
        return Algorithms.linearSearch(items, item -> item.getSortKey().contains(q));
    }

    /** Binary search: every item whose name starts with the text. O(log n + k). */
    public SearchResult<MenuItem> searchPrefix(String prefix) {
        return Algorithms.prefixSearch(getSortedByName(), prefix == null ? "" : prefix, MenuItem::getName);
    }

    /** Binary search for an exact name (case-insensitive). O(log n). */
    public SearchResult<MenuItem> findByExactName(String name) {
        final String key = name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
        return Algorithms.binarySearch(getSortedByName(), item -> key.compareTo(item.getSortKey()));
    }

    /** Returns a new list sorted with the hand-written merge sort. */
    public List<MenuItem> sorted(MenuSort sort) {
        return Algorithms.mergeSort(items, sort.getComparator());
    }

    private List<MenuItem> getSortedByName() {
        if (sortedByName == null) {
            sortedByName = Algorithms.mergeSort(items, MenuItem.BY_NAME);
        }
        return sortedByName;
    }
}
