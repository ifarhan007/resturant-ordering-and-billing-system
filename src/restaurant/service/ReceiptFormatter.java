package restaurant.service;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import restaurant.model.Bill;
import restaurant.model.Order;
import restaurant.model.OrderItem;
import restaurant.model.Settings;
import restaurant.util.Money;

/**
 * Builds a plain-text receipt (42 characters wide, like a thermal printer) for saving as .txt.
 * Plain ASCII only, so it opens correctly in any text editor.
 */
public final class ReceiptFormatter {

    public static final int WIDTH = 42;
    public static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", Locale.US);

    private ReceiptFormatter() {
    }

    public static String format(Order order, Settings settings) {
        Bill bill = order.getBill();
        StringBuilder sb = new StringBuilder();
        center(sb, settings.getRestaurantName().toUpperCase(Locale.ROOT));
        if (!settings.getAddress().isEmpty()) {
            center(sb, settings.getAddress());
        }
        if (!settings.getPhone().isEmpty()) {
            center(sb, "Tel: " + settings.getPhone());
        }
        line(sb, '-');
        twoColumns(sb, "Order " + order.getDisplayNumber(), order.getTableLabel());
        twoColumns(sb, (bill != null ? bill.getGeneratedAt() : order.getCreatedAt()).format(DATE_TIME),
                bill != null && !bill.getCashier().isEmpty() ? "By: " + bill.getCashier() : "");
        if (!order.getCustomerName().isEmpty()) {
            sb.append("Customer: ").append(order.getCustomerName()).append('\n');
        }
        line(sb, '-');
        sb.append(String.format(Locale.ROOT, "%-20s%4s%8s%10s%n", "Item", "Qty", "Price", "Total"));
        line(sb, '-');
        for (OrderItem item : order.getItems()) {
            String name = item.getName().length() > 20 ? item.getName().substring(0, 19) + "." : item.getName();
            sb.append(String.format(Locale.ROOT, "%-20s%4d%8s%10s%n", name, item.getQuantity(),
                    Money.fixed(item.getUnitPrice()), Money.fixed(item.getLineTotal())));
        }
        line(sb, '-');
        if (bill == null) {
            twoColumns(sb, "Subtotal", Money.fixed(order.getSubtotal()));
            sb.append("\n(Not billed yet)\n");
            return sb.toString();
        }
        twoColumns(sb, "Subtotal", Money.fixed(bill.getSubtotal()));
        if (bill.getServiceCharge().signum() > 0) {
            twoColumns(sb, "Service " + pct(bill.getServicePercent()), "+" + Money.fixed(bill.getServiceCharge()));
        }
        if (bill.hasDiscount()) {
            twoColumns(sb, "Discount (" + bill.getDiscount().getLabel() + ")", "-" + Money.fixed(bill.getDiscountAmount()));
        }
        if (bill.getVat().signum() > 0) {
            twoColumns(sb, "VAT " + pct(bill.getVatPercent()), "+" + Money.fixed(bill.getVat()));
        }
        line(sb, '=');
        twoColumns(sb, "TOTAL", Money.getCurrency() + " " + Money.fixed(bill.getTotal()));
        line(sb, '=');
        if (bill.getPayment() != null) {
            twoColumns(sb, "Paid by " + bill.getPayment().getMethodName(),
                    Money.fixed(bill.getPayment().getAmountReceived(bill.getTotal())));
            sb.append(bill.getPayment().getDetails()).append('\n');
            if (bill.getChange().signum() > 0) {
                twoColumns(sb, "Change", Money.fixed(bill.getChange()));
            }
        }
        line(sb, '-');
        center(sb, "Thank you! Please visit again.");
        center(sb, "Order smarter. Bill faster.");
        return sb.toString();
    }

    private static String pct(BigDecimal p) {
        return p.stripTrailingZeros().toPlainString() + "%";
    }

    private static void line(StringBuilder sb, char c) {
        for (int i = 0; i < WIDTH; i++) {
            sb.append(c);
        }
        sb.append('\n');
    }

    private static void center(StringBuilder sb, String text) {
        String t = text.length() > WIDTH ? text.substring(0, WIDTH) : text;
        int pad = (WIDTH - t.length()) / 2;
        for (int i = 0; i < pad; i++) {
            sb.append(' ');
        }
        sb.append(t).append('\n');
    }

    private static void twoColumns(StringBuilder sb, String left, String right) {
        int space = WIDTH - right.length() - 1;
        String l = left.length() > space ? left.substring(0, space) : left;
        sb.append(l);
        for (int i = l.length(); i < WIDTH - right.length(); i++) {
            sb.append(' ');
        }
        sb.append(right).append('\n');
    }
}
