package restaurant.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import restaurant.model.Category;
import restaurant.model.Order;
import restaurant.model.OrderItem;
import restaurant.util.Algorithms;
import restaurant.util.Money;

/** Read-only reports for the dashboard: revenue per day, top sellers and sales per category. */
public class SalesAnalytics {

    /** Sales figures of one menu item. */
    public static final class ItemSales {
        private final String name;
        private final Category category;
        private int quantity;
        private BigDecimal revenue = Money.ZERO;

        ItemSales(String name, Category category) {
            this.name = name;
            this.category = category;
        }

        public String getName() {
            return name;
        }

        public Category getCategory() {
            return category;
        }

        public int getQuantity() {
            return quantity;
        }

        public BigDecimal getRevenue() {
            return revenue;
        }
    }

    private final OrderManager orders;

    public SalesAnalytics(OrderManager orders) {
        this.orders = orders;
    }

    private static LocalDate paidDate(Order o) {
        return o.getBill().getGeneratedAt().toLocalDate();
    }

    /** Sum of bill totals paid on a day. */
    public BigDecimal revenueOn(LocalDate day) {
        BigDecimal sum = Money.ZERO;
        for (Order o : orders.getAllOrders()) {
            if (o.isPaid() && paidDate(o).equals(day)) {
                sum = sum.add(o.getBill().getTotal());
            }
        }
        return sum;
    }

    public int paidOrdersOn(LocalDate day) {
        int n = 0;
        for (Order o : orders.getAllOrders()) {
            if (o.isPaid() && paidDate(o).equals(day)) {
                n++;
            }
        }
        return n;
    }

    public int ordersPlacedOn(LocalDate day) {
        int n = 0;
        for (Order o : orders.getAllOrders()) {
            if (o.getCreatedAt().toLocalDate().equals(day)) {
                n++;
            }
        }
        return n;
    }

    public BigDecimal averageOrderValue(LocalDate day) {
        int count = paidOrdersOn(day);
        if (count == 0) {
            return Money.ZERO;
        }
        return Money.round(revenueOn(day).divide(BigDecimal.valueOf(count), 2, java.math.RoundingMode.HALF_UP));
    }

    /** Revenue for each of the last {@code days} days, oldest first. */
    public Map<LocalDate, BigDecimal> revenueByDay(int days) {
        Map<LocalDate, BigDecimal> result = new LinkedHashMap<>();
        LocalDate today = LocalDate.now();
        for (int i = days - 1; i >= 0; i--) {
            result.put(today.minusDays(i), Money.ZERO);
        }
        for (Order o : orders.getAllOrders()) {
            if (o.isPaid()) {
                LocalDate d = paidDate(o);
                BigDecimal current = result.get(d);
                if (current != null) {
                    result.put(d, current.add(o.getBill().getTotal()));
                }
            }
        }
        return result;
    }

    /** Paid orders for each of the last {@code days} days, oldest first. */
    public Map<LocalDate, Integer> paidOrdersByDay(int days) {
        Map<LocalDate, Integer> result = new LinkedHashMap<>();
        LocalDate today = LocalDate.now();
        for (int i = days - 1; i >= 0; i--) {
            result.put(today.minusDays(i), 0);
        }
        for (Order o : orders.getAllOrders()) {
            if (o.isPaid()) {
                Integer current = result.get(paidDate(o));
                if (current != null) {
                    result.put(paidDate(o), current + 1);
                }
            }
        }
        return result;
    }

    /** Best sellers by quantity over the last {@code days} days (sorted with our merge sort). */
    public List<ItemSales> topItems(int limit, int days) {
        Map<String, ItemSales> byName = new HashMap<>();
        LocalDate from = LocalDate.now().minusDays(days - 1);
        for (Order o : orders.getAllOrders()) {
            if (!o.isPaid() || paidDate(o).isBefore(from)) {
                continue;
            }
            for (OrderItem line : o.getItems()) {
                ItemSales s = byName.get(line.getName());
                if (s == null) {
                    s = new ItemSales(line.getName(), line.getCategory());
                    byName.put(line.getName(), s);
                }
                s.quantity += line.getQuantity();
                s.revenue = s.revenue.add(line.getLineTotal());
            }
        }
        List<ItemSales> sorted = Algorithms.mergeSort(new ArrayList<>(byName.values()),
                (a, b) -> a.quantity != b.quantity ? Integer.compare(b.quantity, a.quantity) : a.name.compareTo(b.name));
        return sorted.size() > limit ? new ArrayList<>(sorted.subList(0, limit)) : sorted;
    }

    /** Item sales (before discount/service) per category over the last {@code days} days. */
    public Map<Category, BigDecimal> salesByCategory(int days) {
        Map<Category, BigDecimal> result = new EnumMap<>(Category.class);
        for (Category c : Category.values()) {
            result.put(c, Money.ZERO);
        }
        LocalDate from = LocalDate.now().minusDays(days - 1);
        for (Order o : orders.getAllOrders()) {
            if (!o.isPaid() || paidDate(o).isBefore(from)) {
                continue;
            }
            for (OrderItem line : o.getItems()) {
                result.put(line.getCategory(), result.get(line.getCategory()).add(line.getLineTotal()));
            }
        }
        return result;
    }

    public BigDecimal totalRevenue() {
        BigDecimal sum = Money.ZERO;
        for (Order o : orders.getAllOrders()) {
            if (o.isPaid()) {
                sum = sum.add(o.getBill().getTotal());
            }
        }
        return sum;
    }
}
