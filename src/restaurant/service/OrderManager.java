package restaurant.service;

import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

import restaurant.exception.InvalidInputException;
import restaurant.exception.ItemNotFoundException;
import restaurant.model.Bill;
import restaurant.model.KitchenStatus;
import restaurant.model.Order;

/**
 * Order processing module.
 * <ul>
 *   <li>{@code Queue<Order>} (ArrayDeque) - the kitchen queue. FIFO: the first order placed is the
 *       first one cooked. Only the head of the queue can be served.</li>
 *   <li>{@code ArrayList<Order>} - every order in the sequence it was placed (history).</li>
 *   <li>{@code HashMap<Integer, Order>} - O(1) lookup by order number.</li>
 * </ul>
 */
public class OrderManager {

    private final Queue<Order> kitchenQueue = new ArrayDeque<>();
    private final List<Order> orders = new ArrayList<>();
    private final Map<Integer, Order> ordersByNumber = new HashMap<>();
    private int nextOrderNumber = 1;

    /** A new, empty order with the next order number (the number is reserved when placed). */
    public Order createDraft() {
        return new Order(nextOrderNumber, LocalDateTime.now());
    }

    public int peekNextOrderNumber() {
        return nextOrderNumber;
    }

    /** Validates the order and adds it to the END of the kitchen queue. */
    public Order placeOrder(Order order) {
        if (order == null || order.isEmpty()) {
            throw new InvalidInputException("Add at least one item before placing the order");
        }
        if (order.getKitchenStatus() != KitchenStatus.DRAFT) {
            throw new InvalidInputException("Order " + order.getDisplayNumber() + " was already placed");
        }
        if (ordersByNumber.containsKey(order.getOrderNumber())) {
            throw new InvalidInputException("Order number " + order.getDisplayNumber() + " is already used");
        }
        order.markInQueue();
        kitchenQueue.offer(order);
        orders.add(order);
        ordersByNumber.put(order.getOrderNumber(), order);
        nextOrderNumber = Math.max(nextOrderNumber, order.getOrderNumber() + 1);
        return order;
    }

    /** Adds an order loaded from disk (already in placement order). */
    public void restoreOrder(Order order) {
        orders.add(order);
        ordersByNumber.put(order.getOrderNumber(), order);
        if (order.getKitchenStatus() == KitchenStatus.IN_QUEUE) {
            kitchenQueue.offer(order);
        }
        nextOrderNumber = Math.max(nextOrderNumber, order.getOrderNumber() + 1);
    }

    /** Removes the order at the HEAD of the queue and marks it served. Returns null if the queue is empty. */
    public Order serveNext() {
        Order next = kitchenQueue.poll();
        if (next != null) {
            next.markServed(LocalDateTime.now());
        }
        return next;
    }

    /** Looks at the head of the queue without removing it. */
    public Order peekNext() {
        return kitchenQueue.peek();
    }

    /** A copy of the queue, head first. */
    public List<Order> getQueueSnapshot() {
        return new ArrayList<>(kitchenQueue);
    }

    public int getQueueSize() {
        return kitchenQueue.size();
    }

    public void recordPayment(Order order, Bill bill) {
        order.markPaid(bill);
    }

    public Order getOrder(int orderNumber) {
        Order order = ordersByNumber.get(orderNumber);
        if (order == null) {
            throw new ItemNotFoundException("No order with number " + orderNumber);
        }
        return order;
    }

    public List<Order> getAllOrders() {
        return Collections.unmodifiableList(orders);
    }

    /** Most recently placed first. */
    public List<Order> getRecentOrders(int limit) {
        List<Order> result = new ArrayList<>();
        for (int i = orders.size() - 1; i >= 0 && result.size() < limit; i--) {
            result.add(orders.get(i));
        }
        return result;
    }

    /** Served orders, most recently served first. */
    public List<Order> getRecentlyServed(int limit) {
        List<Order> served = new ArrayList<>();
        for (Order o : orders) {
            if (o.getKitchenStatus() == KitchenStatus.SERVED && o.getServedAt() != null) {
                served.add(o);
            }
        }
        served.sort((a, b) -> b.getServedAt().compareTo(a.getServedAt()));
        return served.size() > limit ? new ArrayList<>(served.subList(0, limit)) : served;
    }

    public int getUnpaidCount() {
        int n = 0;
        for (Order o : orders) {
            if (!o.isPaid()) {
                n++;
            }
        }
        return n;
    }

    public void clear() {
        kitchenQueue.clear();
        orders.clear();
        ordersByNumber.clear();
        nextOrderNumber = 1;
    }
}
