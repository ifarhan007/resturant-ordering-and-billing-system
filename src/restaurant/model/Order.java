package restaurant.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import restaurant.exception.InvalidInputException;
import restaurant.exception.ItemNotFoundException;
import restaurant.exception.PaymentException;
import restaurant.util.Money;
import restaurant.util.Validator;

/**
 * A customer order: an {@code ArrayList} of {@link OrderItem}s plus table and status details.
 * <p>
 * The list is private and only changed through validated methods (encapsulation), and an order
 * is locked once it has been sent to the kitchen or paid.
 */
public class Order {

    public static final int MAX_CUSTOMER_NAME = 30;
    public static final int MAX_NOTE = 80;

    private final int orderNumber;
    private final LocalDateTime createdAt;
    private final List<OrderItem> items = new ArrayList<>();
    private OrderType type = OrderType.DINE_IN;
    private int tableNumber = 1;
    private String customerName = "";
    private String note = "";
    private KitchenStatus kitchenStatus = KitchenStatus.DRAFT;
    private LocalDateTime servedAt;
    private Bill bill;

    public Order(int orderNumber, LocalDateTime createdAt) {
        if (orderNumber <= 0) {
            throw new InvalidInputException("Order number must be positive");
        }
        this.orderNumber = orderNumber;
        this.createdAt = createdAt;
    }

    // ------------------------------------------------------------------ items

    /** Adds a quantity of a menu item. Adding the same item again just increases its quantity. */
    public OrderItem addItem(MenuItem item, int quantity) {
        ensureEditable();
        if (item == null) {
            throw new InvalidInputException("No menu item selected");
        }
        if (!item.isAvailable()) {
            throw new InvalidInputException(item.getName() + " is sold out right now");
        }
        OrderItem.checkQuantity(quantity);
        OrderItem existing = findLine(item.getId());
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + quantity);
            return existing;
        }
        OrderItem line = new OrderItem(item, quantity);
        items.add(line);
        return line;
    }

    public void setQuantity(int menuItemId, int quantity) {
        ensureEditable();
        requireLine(menuItemId).setQuantity(quantity);
    }

    public void removeItem(int menuItemId) {
        ensureEditable();
        items.remove(requireLine(menuItemId));
    }

    public void clearItems() {
        ensureEditable();
        items.clear();
    }

    /** Used only when loading saved orders from disk. */
    public void restoreLine(OrderItem line) {
        items.add(line);
    }

    public OrderItem findLine(int menuItemId) {
        for (OrderItem line : items) {
            if (line.getMenuItemId() == menuItemId) {
                return line;
            }
        }
        return null;
    }

    private OrderItem requireLine(int menuItemId) {
        OrderItem line = findLine(menuItemId);
        if (line == null) {
            throw new ItemNotFoundException("That item is not in order " + getDisplayNumber());
        }
        return line;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int getTotalQuantity() {
        int total = 0;
        for (OrderItem line : items) {
            total += line.getQuantity();
        }
        return total;
    }

    /** subtotal = sum of (price x quantity) - one pass over the list, O(n). */
    public BigDecimal getSubtotal() {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (OrderItem line : items) {
            subtotal = subtotal.add(line.getLineTotal());
        }
        return Money.round(subtotal);
    }

    /** The amount the customer pays: the bill total once billed, otherwise the subtotal. */
    public BigDecimal getAmountDue() {
        return bill != null ? bill.getTotal() : getSubtotal();
    }

    // ------------------------------------------------------------------ details

    public OrderType getType() {
        return type;
    }

    public void setType(OrderType type) {
        ensureEditable();
        if (type == null) {
            throw new InvalidInputException("Please choose dine-in or takeaway");
        }
        this.type = type;
    }

    public int getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(int tableNumber) {
        ensureEditable();
        if (tableNumber < 1) {
            throw new InvalidInputException("Table number must be 1 or more");
        }
        this.tableNumber = tableNumber;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = Validator.optionalText(customerName, "Customer name", MAX_CUSTOMER_NAME);
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = Validator.optionalText(note, "Note", MAX_NOTE);
    }

    // ------------------------------------------------------------------ status

    public void markInQueue() {
        if (items.isEmpty()) {
            throw new InvalidInputException("Add at least one item before placing the order");
        }
        kitchenStatus = KitchenStatus.IN_QUEUE;
    }

    public void markServed(LocalDateTime time) {
        kitchenStatus = KitchenStatus.SERVED;
        servedAt = time;
    }

    public void markPaid(Bill bill) {
        if (this.bill != null) {
            throw new PaymentException("Order " + getDisplayNumber() + " has already been paid");
        }
        this.bill = bill;
    }

    /** Used only when loading saved orders from disk. */
    public void restoreState(KitchenStatus status, LocalDateTime servedAt, Bill bill) {
        this.kitchenStatus = status;
        this.servedAt = servedAt;
        this.bill = bill;
    }

    private void ensureEditable() {
        if (!isEditable()) {
            throw new InvalidInputException("Order " + getDisplayNumber() + " can no longer be changed");
        }
    }

    public boolean isEditable() {
        return kitchenStatus == KitchenStatus.DRAFT && bill == null;
    }

    public KitchenStatus getKitchenStatus() {
        return kitchenStatus;
    }

    public PaymentStatus getPaymentStatus() {
        return bill == null ? PaymentStatus.UNPAID : PaymentStatus.PAID;
    }

    public boolean isPaid() {
        return bill != null;
    }

    public Bill getBill() {
        return bill;
    }

    public LocalDateTime getServedAt() {
        return servedAt;
    }

    public int getOrderNumber() {
        return orderNumber;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /** "#0042" */
    public String getDisplayNumber() {
        return String.format(java.util.Locale.ROOT, "#%04d", orderNumber);
    }

    /** "Table 5" or "Takeaway". */
    public String getTableLabel() {
        return type == OrderType.DINE_IN ? "Table " + tableNumber : "Takeaway";
    }

    @Override
    public String toString() {
        return "Order " + getDisplayNumber() + " (" + getTableLabel() + ", " + items.size() + " lines)";
    }
}
