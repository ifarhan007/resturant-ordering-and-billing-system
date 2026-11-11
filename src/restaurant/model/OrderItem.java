package restaurant.model;

import java.math.BigDecimal;

import restaurant.exception.InvalidInputException;
import restaurant.util.Money;

/**
 * One line of an order: a menu item and how many of it.
 * <p>
 * The item's name and price are copied ("snapshotted") when the line is created, so if the
 * manager changes a price later, orders that were already placed keep their original price.
 */
public class OrderItem {

    public static final int MIN_QUANTITY = 1;
    public static final int MAX_QUANTITY = 99;

    private final int menuItemId;
    private final String name;
    private final Category category;
    private final BigDecimal unitPrice;
    private int quantity;

    public OrderItem(MenuItem item, int quantity) {
        this(item.getId(), item.getName(), item.getCategory(), item.getPrice(), quantity);
    }

    public OrderItem(int menuItemId, String name, Category category, BigDecimal unitPrice, int quantity) {
        if (unitPrice == null || unitPrice.signum() <= 0) {
            throw new InvalidInputException("Unit price must be greater than zero");
        }
        checkQuantity(quantity);
        this.menuItemId = menuItemId;
        this.name = name;
        this.category = category;
        this.unitPrice = Money.round(unitPrice);
        this.quantity = quantity;
    }

    public static void checkQuantity(int quantity) {
        if (quantity < MIN_QUANTITY || quantity > MAX_QUANTITY) {
            throw new InvalidInputException("Quantity must be between " + MIN_QUANTITY + " and " + MAX_QUANTITY);
        }
    }

    public int getMenuItemId() {
        return menuItemId;
    }

    public String getName() {
        return name;
    }

    public Category getCategory() {
        return category;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        checkQuantity(quantity);
        this.quantity = quantity;
    }

    /** price x quantity */
    public BigDecimal getLineTotal() {
        return Money.round(unitPrice.multiply(BigDecimal.valueOf(quantity)));
    }

    @Override
    public String toString() {
        return quantity + " x " + name + " = " + Money.format(getLineTotal());
    }
}
