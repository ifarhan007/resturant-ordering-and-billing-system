package restaurant.model;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.Locale;

import restaurant.exception.InvalidInputException;
import restaurant.util.Money;
import restaurant.util.Validator;

/**
 * One dish or drink on the menu.
 * <p>
 * <b>Encapsulation:</b> all fields are private and every setter validates its input, so a
 * MenuItem can never hold an empty name or a negative price.
 */
public class MenuItem {

    public static final int MAX_NAME_LENGTH = 40;
    public static final int MAX_DESCRIPTION_LENGTH = 90;
    public static final BigDecimal MAX_PRICE = new BigDecimal("100000");

    /** Sort keys used by the hand-written merge sort (see MenuSort). */
    public static final Comparator<MenuItem> BY_NAME = Comparator.comparing(MenuItem::getSortKey);
    public static final Comparator<MenuItem> BY_PRICE = Comparator.comparing(MenuItem::getPrice).thenComparing(BY_NAME);
    public static final Comparator<MenuItem> BY_CATEGORY = Comparator.comparing(MenuItem::getCategory).thenComparing(BY_NAME);
    public static final Comparator<MenuItem> BY_ID = Comparator.comparingInt(MenuItem::getId);

    private final int id;
    private String name;
    private Category category;
    private BigDecimal price;
    private String description;
    private boolean available;

    public MenuItem(int id, String name, Category category, BigDecimal price, String description, boolean available) {
        if (id <= 0) {
            throw new InvalidInputException("Item ID must be a positive number");
        }
        this.id = id;
        setName(name);
        setCategory(category);
        setPrice(price);
        setDescription(description);
        setAvailable(available);
    }

    /** Shared price rule used by the constructor, setters and the input validator. */
    public static void checkPrice(BigDecimal price) {
        if (price == null) {
            throw new InvalidInputException("Please enter a price");
        }
        if (price.signum() <= 0) {
            throw new InvalidInputException("Price must be greater than zero");
        }
        if (price.compareTo(MAX_PRICE) > 0) {
            throw new InvalidInputException("Price cannot exceed " + Money.format(MAX_PRICE));
        }
        if (price.stripTrailingZeros().scale() > 2) {
            throw new InvalidInputException("Price can have at most 2 decimal places");
        }
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public final void setName(String name) {
        this.name = Validator.requireText(name, "Item name", MAX_NAME_LENGTH);
    }

    public Category getCategory() {
        return category;
    }

    public final void setCategory(Category category) {
        if (category == null) {
            throw new InvalidInputException("Please choose a category");
        }
        this.category = category;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public final void setPrice(BigDecimal price) {
        checkPrice(price);
        this.price = Money.round(price);
    }

    public String getDescription() {
        return description;
    }

    public final void setDescription(String description) {
        this.description = Validator.optionalText(description, "Description", MAX_DESCRIPTION_LENGTH);
    }

    public boolean isAvailable() {
        return available;
    }

    public final void setAvailable(boolean available) {
        this.available = available;
    }

    /** Lower-case name: the key used for sorting and binary search. */
    public String getSortKey() {
        return name.toLowerCase(Locale.ROOT);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof MenuItem && ((MenuItem) o).id == id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return "#" + id + " " + name + " (" + Money.format(price) + ")";
    }
}
