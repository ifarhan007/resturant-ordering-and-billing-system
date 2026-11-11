package restaurant.test;

import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import restaurant.exception.AccessDeniedException;
import restaurant.exception.AuthenticationException;
import restaurant.exception.InvalidInputException;
import restaurant.exception.ItemNotFoundException;
import restaurant.exception.PaymentException;
import restaurant.model.Bill;
import restaurant.model.CardPayment;
import restaurant.model.CashPayment;
import restaurant.model.Category;
import restaurant.model.FlatDiscount;
import restaurant.model.MenuItem;
import restaurant.model.NoDiscount;
import restaurant.model.Order;
import restaurant.model.OrderType;
import restaurant.model.PercentageDiscount;
import restaurant.model.PromoCodes;
import restaurant.service.DataStore;
import restaurant.service.MenuManager;
import restaurant.service.MenuSort;
import restaurant.service.OrderManager;
import restaurant.service.RestaurantSystem;
import restaurant.util.Money;
import restaurant.util.SearchResult;
import restaurant.util.Validator;

import static restaurant.test.Check.equal;
import static restaurant.test.Check.isTrue;
import static restaurant.test.Check.money;
import static restaurant.test.Check.rejects;

/**
 * The project's automated test suite: normal, invalid and boundary-case inputs for every module.
 * Every test builds its own fresh in-memory system, so tests never touch the real data.
 * <p>
 * Run from the GUI (Test Lab) or from the command line:
 * {@code java -cp out restaurant.test.SystemTests}
 */
public final class SystemTests {

    private static final String MENU = "Menu";
    private static final String ORDER = "Order";
    private static final String BILL = "Billing";
    private static final String DS = "Search & sort";
    private static final String SYS = "System";

    private SystemTests() {
    }

    /** A fresh system with the items from our title-slide receipt, signed in as manager. */
    static RestaurantSystem fixture() {
        RestaurantSystem s = RestaurantSystem.inMemory();
        s.login("admin", "admin123");
        s.addMenuItem("Chicken Burger", Category.BURGERS, new BigDecimal("180"), "", true);
        s.addMenuItem("French Fries", Category.STARTERS, new BigDecimal("120"), "", true);
        s.addMenuItem("Cola", Category.BEVERAGES, new BigDecimal("60"), "", true);
        s.addMenuItem("Kacchi Biryani", Category.RICE, new BigDecimal("350"), "", true);
        s.addMenuItem("Cheesecake", Category.DESSERTS, new BigDecimal("220"), "", true);
        s.addMenuItem("Grilled Chicken", Category.MAINS, new BigDecimal("380"), "", true);
        s.addMenuItem("Ice Cream Sundae", Category.DESSERTS, new BigDecimal("140"), "", false);
        return s;
    }

    static MenuItem item(RestaurantSystem s, String name) {
        return s.getMenu().findByExactName(name).first();
    }

    /** 2 x Chicken Burger + 1 x French Fries + 2 x Cola = 600 (the order on our title slide). */
    static Order slideOrder(RestaurantSystem s) {
        Order o = s.newDraftOrder();
        o.addItem(item(s, "Chicken Burger"), 2);
        o.addItem(item(s, "French Fries"), 1);
        o.addItem(item(s, "Cola"), 2);
        return o;
    }

    public static List<TestCase> all() {
        List<TestCase> t = new ArrayList<>();

        // ============================================================ NORMAL
        t.add(new TestCase("Add a new menu item", TestType.NORMAL, MENU, () -> {
            RestaurantSystem s = fixture();
            MenuItem m = s.addMenuItem("Mango Lassi", Category.BEVERAGES, new BigDecimal("120"), "Mango smoothie", true);
            equal(8, s.getMenu().size(), "menu size");
            equal("Mango Lassi", s.getMenu().getItem(m.getId()).getName(), "stored name");
            return "Added " + m;
        }));
        t.add(new TestCase("Update an item's price", TestType.NORMAL, MENU, () -> {
            RestaurantSystem s = fixture();
            MenuItem cola = item(s, "Cola");
            s.updateMenuItem(cola.getId(), "Cola", Category.BEVERAGES, new BigDecimal("65"), "", true);
            money("65", s.getMenu().getItem(cola.getId()).getPrice(), "new price");
            return "Cola: Tk 60 -> " + Money.format(cola.getPrice());
        }));
        t.add(new TestCase("Remove a menu item", TestType.NORMAL, MENU, () -> {
            RestaurantSystem s = fixture();
            int id = item(s, "Cola").getId();
            s.removeMenuItem(id);
            isTrue(!s.getMenu().contains(id), "item still present");
            return "Removed item #" + id + ", " + s.getMenu().size() + " items left";
        }));
        t.add(new TestCase("HashMap lookup by item ID", TestType.NORMAL, DS, () -> {
            RestaurantSystem s = fixture();
            equal("Kacchi Biryani", s.getMenu().getItem(4).getName(), "item #4");
            return "getItem(4) -> Kacchi Biryani in O(1)";
        }));
        t.add(new TestCase("Order with multiple items and quantities", TestType.NORMAL, ORDER, () -> {
            Order o = slideOrder(fixture());
            equal(3, o.getItems().size(), "lines");
            equal(5, o.getTotalQuantity(), "total quantity");
            return "3 lines, 5 items";
        }));
        t.add(new TestCase("Adding the same item again merges the line", TestType.NORMAL, ORDER, () -> {
            RestaurantSystem s = fixture();
            Order o = s.newDraftOrder();
            o.addItem(item(s, "Chicken Burger"), 1);
            o.addItem(item(s, "Chicken Burger"), 2);
            equal(1, o.getItems().size(), "lines");
            equal(3, o.getItems().get(0).getQuantity(), "quantity");
            return "1 line, quantity 3";
        }));
        t.add(new TestCase("Subtotal = sum of price \u00D7 quantity", TestType.NORMAL, BILL, () -> {
            Order o = slideOrder(fixture());
            money("600", o.getSubtotal(), "subtotal");
            return "2\u00D7180 + 1\u00D7120 + 2\u00D760 = " + Money.format(o.getSubtotal());
        }));
        t.add(new TestCase("Title-slide receipt: 600 + 5% service \u2212 50 = 580", TestType.NORMAL, BILL, () -> {
            RestaurantSystem s = fixture();
            Bill b = s.previewBill(slideOrder(s), PromoCodes.redeem("FLAT50"));
            money("600", b.getSubtotal(), "subtotal");
            money("30", b.getServiceCharge(), "service");
            money("50", b.getDiscountAmount(), "discount");
            money("580", b.getTotal(), "total");
            return "Matches the receipt on slide 1: TOTAL " + Money.format(b.getTotal());
        }));
        t.add(new TestCase("Percentage promo code (STUDENT15)", TestType.NORMAL, BILL, () -> {
            RestaurantSystem s = fixture();
            Bill b = s.previewBill(slideOrder(s), PromoCodes.redeem("student15"));
            money("90", b.getDiscountAmount(), "discount");
            money("540", b.getTotal(), "total");
            return "600 \u2212 90 + 30 = " + Money.format(b.getTotal());
        }));
        t.add(new TestCase("VAT applied after discount and service", TestType.NORMAL, BILL, () -> {
            RestaurantSystem s = fixture();
            s.updateSettings("Test", "", "", new BigDecimal("5"), new BigDecimal("5"), "Tk", 12);
            Bill b = s.previewBill(slideOrder(s), PromoCodes.redeem("FLAT50"));
            money("29", b.getVat(), "VAT");
            money("609", b.getTotal(), "total");
            return "5% VAT on 580 = 29, total " + Money.format(b.getTotal());
        }));
        t.add(new TestCase("Cash payment gives correct change", TestType.NORMAL, BILL, () -> {
            RestaurantSystem s = fixture();
            Order o = slideOrder(s);
            Bill b = s.checkout(o, PromoCodes.redeem("FLAT50"), new CashPayment(new BigDecimal("1000")));
            money("420", b.getChange(), "change");
            isTrue(o.isPaid(), "order should be paid");
            return "Paid 1,000 for 580 \u2192 change " + Money.format(b.getChange());
        }));
        t.add(new TestCase("Kitchen queue is first-in, first-out", TestType.NORMAL, DS, () -> {
            RestaurantSystem s = fixture();
            int[] numbers = new int[3];
            for (int i = 0; i < 3; i++) {
                Order o = s.newDraftOrder();
                o.addItem(item(s, "Cola"), 1);
                numbers[i] = s.placeOrder(o).getOrderNumber();
            }
            for (int i = 0; i < 3; i++) {
                equal(numbers[i], s.serveNextOrder().getOrderNumber(), "served order " + (i + 1));
            }
            return "Placed #1, #2, #3 \u2192 served #1, #2, #3";
        }));
        t.add(new TestCase("Merge sort by price (low to high)", TestType.NORMAL, DS, () -> {
            List<MenuItem> sorted = fixture().getMenu().sorted(MenuSort.PRICE_ASC);
            for (int i = 1; i < sorted.size(); i++) {
                isTrue(sorted.get(i - 1).getPrice().compareTo(sorted.get(i).getPrice()) <= 0, "not ascending at " + i);
            }
            return sorted.get(0).getName() + " (" + Money.format(sorted.get(0).getPrice()) + ") \u2026 "
                    + sorted.get(sorted.size() - 1).getName() + " (" + Money.format(sorted.get(sorted.size() - 1).getPrice()) + ")";
        }));
        t.add(new TestCase("Merge sort by name (A\u2013Z)", TestType.NORMAL, DS, () -> {
            List<MenuItem> sorted = fixture().getMenu().sorted(MenuSort.NAME_ASC);
            for (int i = 1; i < sorted.size(); i++) {
                isTrue(sorted.get(i - 1).getSortKey().compareTo(sorted.get(i).getSortKey()) <= 0, "not A-Z at " + i);
            }
            return "First: " + sorted.get(0).getName() + ", last: " + sorted.get(sorted.size() - 1).getName();
        }));
        t.add(new TestCase("Binary search finds an exact name", TestType.NORMAL, DS, () -> {
            SearchResult<MenuItem> r = fixture().getMenu().findByExactName("kacchi biryani");
            isTrue(r.isFound(), "not found");
            isTrue(r.getComparisons() <= 3, "too many comparisons: " + r.getComparisons());
            return "Found in " + r.getComparisons() + " comparisons (7 items)";
        }));
        t.add(new TestCase("Linear search finds partial matches", TestType.NORMAL, DS, () -> {
            SearchResult<MenuItem> r = fixture().getMenu().searchContains("chicken");
            equal(2, r.getMatches().size(), "matches");
            return "\"chicken\" \u2192 " + r.getMatches().get(0).getName() + ", " + r.getMatches().get(1).getName();
        }));
        t.add(new TestCase("Prefix (binary) search: \"ch\"", TestType.NORMAL, DS, () -> {
            SearchResult<MenuItem> r = fixture().getMenu().searchPrefix("ch");
            equal(2, r.getMatches().size(), "matches");
            equal("Cheesecake", r.getMatches().get(0).getName(), "first match");
            return "Cheesecake, Chicken Burger in " + r.getComparisons() + " comparisons";
        }));
        t.add(new TestCase("Receipt shows items, quantities and prices", TestType.NORMAL, BILL, () -> {
            RestaurantSystem s = fixture();
            Order o = slideOrder(s);
            s.checkout(o, PromoCodes.redeem("FLAT50"), new CashPayment(new BigDecimal("600")));
            String text = s.receiptText(o);
            isTrue(text.contains("Chicken Burger") && text.contains("180.00") && text.contains("360.00"), "item line missing");
            isTrue(text.contains("TOTAL") && text.contains("580.00"), "total missing");
            return text.split("\n").length + "-line receipt, TOTAL 580.00";
        }));
        t.add(new TestCase("Price change does not alter placed orders", TestType.NORMAL, ORDER, () -> {
            RestaurantSystem s = fixture();
            Order o = slideOrder(s);
            s.placeOrder(o);
            MenuItem burger = item(s, "Chicken Burger");
            s.updateMenuItem(burger.getId(), "Chicken Burger", Category.BURGERS, new BigDecimal("999"), "", true);
            money("600", o.getSubtotal(), "subtotal");
            return "Order keeps the snapshot price (still 600)";
        }));
        t.add(new TestCase("Save to disk and load back", TestType.NORMAL, SYS, () -> {
            RestaurantSystem s = fixture();
            Order o = slideOrder(s);
            s.checkout(o, PromoCodes.redeem("FLAT50"), new CardPayment("1234"));
            File dir = Files.createTempDirectory("rtest").toFile();
            try {
                DataStore store = new DataStore(dir);
                store.saveMenu(s.getMenu());
                store.saveOrders(s.getOrders());
                MenuManager menu2 = new MenuManager();
                OrderManager orders2 = new OrderManager();
                equal(0, store.loadMenu(menu2), "bad menu lines");
                equal(0, store.loadOrders(orders2), "bad order lines");
                equal(7, menu2.size(), "menu items");
                money("580", orders2.getOrder(o.getOrderNumber()).getBill().getTotal(), "reloaded total");
                return "7 items and 1 paid order survived the round trip";
            } finally {
                deleteTree(dir);
            }
        }));

        // ============================================================ INVALID
        t.add(new TestCase("Empty item name", TestType.INVALID, MENU, () -> "Rejected: " + rejects(InvalidInputException.class,
                () -> fixture().addMenuItem("   ", Category.STARTERS, new BigDecimal("10"), "", true))));
        t.add(new TestCase("Negative price \"-50\"", TestType.INVALID, MENU, () -> "Rejected: " + rejects(InvalidInputException.class,
                () -> Validator.parsePrice("-50"))));
        t.add(new TestCase("Text as price \"abc\"", TestType.INVALID, MENU, () -> "Rejected: " + rejects(InvalidInputException.class,
                () -> Validator.parsePrice("abc"))));
        t.add(new TestCase("Duplicate item name (any case)", TestType.INVALID, MENU, () -> "Rejected: " + rejects(InvalidInputException.class,
                () -> fixture().addMenuItem("chicken BURGER", Category.BURGERS, new BigDecimal("200"), "", true))));
        t.add(new TestCase("Quantity 0", TestType.INVALID, ORDER, () -> "Rejected: " + rejects(InvalidInputException.class, () -> {
            RestaurantSystem s = fixture();
            s.newDraftOrder().addItem(item(s, "Cola"), 0);
        })));
        t.add(new TestCase("Text as quantity \"two\"", TestType.INVALID, ORDER, () -> "Rejected: " + rejects(InvalidInputException.class,
                () -> Validator.parseQuantity("two"))));
        t.add(new TestCase("Sold-out item cannot be ordered", TestType.INVALID, ORDER, () -> "Rejected: " + rejects(InvalidInputException.class, () -> {
            RestaurantSystem s = fixture();
            s.newDraftOrder().addItem(item(s, "Ice Cream Sundae"), 1);
        })));
        t.add(new TestCase("Discount above 100%", TestType.INVALID, BILL, () -> "Rejected: " + rejects(InvalidInputException.class,
                () -> new PercentageDiscount(new BigDecimal("150")))));
        t.add(new TestCase("Unknown promo code", TestType.INVALID, BILL, () -> "Rejected: " + rejects(InvalidInputException.class,
                () -> PromoCodes.redeem("FREEFOOD"))));
        t.add(new TestCase("Not enough cash leaves order unpaid", TestType.INVALID, BILL, () -> {
            RestaurantSystem s = fixture();
            Order o = slideOrder(s);
            String msg = rejects(PaymentException.class, () -> s.checkout(o, NoDiscount.INSTANCE, new CashPayment(new BigDecimal("500"))));
            isTrue(!o.isPaid() && o.isEditable(), "order changed after a failed payment");
            return "Rejected: " + msg;
        }));
        t.add(new TestCase("Empty order cannot be billed", TestType.INVALID, BILL, () -> {
            RestaurantSystem s = fixture();
            return "Rejected: " + rejects(InvalidInputException.class,
                    () -> s.checkout(s.newDraftOrder(), NoDiscount.INSTANCE, new CashPayment(new BigDecimal("100"))));
        }));
        t.add(new TestCase("Card needs exactly 4 digits", TestType.INVALID, BILL, () -> "Rejected: " + rejects(PaymentException.class,
                () -> new CardPayment("12a4"))));
        t.add(new TestCase("Unknown item ID", TestType.INVALID, MENU, () -> "Rejected: " + rejects(ItemNotFoundException.class,
                () -> fixture().getMenu().getItem(999))));
        t.add(new TestCase("Wrong password", TestType.INVALID, SYS, () -> "Rejected: " + rejects(AuthenticationException.class,
                () -> RestaurantSystem.inMemory().login("admin", "letmein"))));
        t.add(new TestCase("Staff cannot edit the menu", TestType.INVALID, SYS, () -> {
            RestaurantSystem s = fixture();
            s.login("staff", "staff123");
            return "Rejected: " + rejects(AccessDeniedException.class, () -> s.removeMenuItem(1));
        }));

        // ============================================================ BOUNDARY
        t.add(new TestCase("Quantity 1 and 99 are accepted", TestType.BOUNDARY, ORDER, () -> {
            RestaurantSystem s = fixture();
            Order o = s.newDraftOrder();
            o.addItem(item(s, "Cola"), 1);
            o.addItem(item(s, "Cheesecake"), 99);
            equal(100, o.getTotalQuantity(), "total quantity");
            return "Lower bound 1 and upper bound 99 accepted";
        }));
        t.add(new TestCase("Quantity 100 (also 98 + 2 merged)", TestType.BOUNDARY, ORDER, () -> {
            RestaurantSystem s = fixture();
            rejects(InvalidInputException.class, () -> s.newDraftOrder().addItem(item(s, "Cola"), 100));
            Order o = s.newDraftOrder();
            o.addItem(item(s, "Cola"), 98);
            String msg = rejects(InvalidInputException.class, () -> o.addItem(item(s, "Cola"), 2));
            equal(98, o.getTotalQuantity(), "quantity after rejected merge");
            return "Rejected: " + msg;
        }));
        t.add(new TestCase("Smallest price Tk 0.01", TestType.BOUNDARY, MENU, () -> {
            MenuItem m = fixture().addMenuItem("Mint", Category.DESSERTS, Validator.parsePrice("0.01"), "", true);
            money("0.01", m.getPrice(), "price");
            rejects(InvalidInputException.class, () -> Validator.parsePrice("0"));
            rejects(InvalidInputException.class, () -> Validator.parsePrice("0.001"));
            return "0.01 accepted; 0 and 0.001 rejected";
        }));
        t.add(new TestCase("Largest price Tk 100,000", TestType.BOUNDARY, MENU, () -> {
            money("100000", Validator.parsePrice("100,000"), "max price");
            String msg = rejects(InvalidInputException.class, () -> Validator.parsePrice("100000.01"));
            return "100,000 accepted; 100,000.01 rejected (" + msg + ")";
        }));
        t.add(new TestCase("Flat discount larger than the subtotal", TestType.BOUNDARY, BILL, () -> {
            RestaurantSystem s = fixture();
            Bill b = s.previewBill(slideOrder(s), new FlatDiscount(new BigDecimal("1000")));
            money("600", b.getDiscountAmount(), "discount (capped)");
            money("30", b.getTotal(), "total");
            return "Capped at the subtotal \u2192 total never negative (" + Money.format(b.getTotal()) + ")";
        }));
        t.add(new TestCase("100% discount", TestType.BOUNDARY, BILL, () -> {
            RestaurantSystem s = fixture();
            Bill b = s.previewBill(slideOrder(s), new PercentageDiscount(new BigDecimal("100")));
            money("30", b.getTotal(), "total");
            return "Only the 5% service charge remains: " + Money.format(b.getTotal());
        }));
        t.add(new TestCase("Exact cash, zero change", TestType.BOUNDARY, BILL, () -> {
            RestaurantSystem s = fixture();
            Bill b = s.checkout(slideOrder(s), NoDiscount.INSTANCE, new CashPayment(new BigDecimal("630")));
            money("0", b.getChange(), "change");
            return "Paid exactly 630 \u2192 change 0";
        }));
        t.add(new TestCase("Serving from an empty kitchen queue", TestType.BOUNDARY, DS, () -> {
            RestaurantSystem s = fixture();
            isTrue(s.serveNextOrder() == null, "expected null");
            return "Returns null safely, no crash";
        }));
        t.add(new TestCase("Searching an empty menu", TestType.BOUNDARY, DS, () -> {
            MenuManager empty = new MenuManager();
            SearchResult<MenuItem> r = empty.findByExactName("cola");
            isTrue(!r.isFound(), "found something in an empty menu");
            equal(0, r.getComparisons(), "comparisons");
            return "Not found, 0 comparisons";
        }));
        t.add(new TestCase("Highest table number", TestType.BOUNDARY, ORDER, () -> {
            RestaurantSystem s = fixture();
            Order ok = slideOrder(s);
            ok.setType(OrderType.DINE_IN);
            ok.setTableNumber(12);
            s.placeOrder(ok);
            Order bad = slideOrder(s);
            bad.setTableNumber(13);
            return "Table 12 accepted; " + rejects(InvalidInputException.class, () -> s.placeOrder(bad));
        }));
        t.add(new TestCase("BigDecimal: 0.10 + 0.20 = 0.30 exactly", TestType.BOUNDARY, BILL, () -> {
            money("0.30", new BigDecimal("0.10").add(new BigDecimal("0.20")), "sum");
            return "double would give " + (0.1 + 0.2) + " \u2014 BigDecimal gives 0.30";
        }));
        t.add(new TestCase("Rounding half-up: 5% of 10.10", TestType.BOUNDARY, BILL, () -> {
            money("0.51", Money.percentOf(new BigDecimal("10.10"), new BigDecimal("5")), "5% of 10.10");
            return "0.505 rounds to 0.51";
        }));
        return t;
    }

    private static void deleteTree(File f) {
        File[] children = f.listFiles();
        if (children != null) {
            for (File c : children) {
                deleteTree(c);
            }
        }
        f.delete();
    }

    /** Console-safe text (Windows terminals often cannot show the GUI's symbols). */
    private static String ascii(String s) {
        return s.replace("\u00D7", "x").replace("\u2212", "-").replace("\u2192", "->").replace("\u2026", "...")
                .replace("\u2014", "-").replace("\u2013", "-").replace("\u00B7", "-");
    }

    /** Command-line runner. Exit code 1 if any test fails. */
    public static void main(String[] args) {
        int passed = 0;
        List<TestCase> tests = all();
        for (TestCase test : tests) {
            TestResult r = test.run();
            if (r.isPassed()) {
                passed++;
            }
            System.out.printf("%s  %-15s %-46s %s%n", r.isPassed() ? "PASS" : "FAIL", "[" + test.getType() + "]",
                    ascii(test.getName()), ascii(r.getDetail()));
        }
        System.out.println();
        System.out.println(passed + " / " + tests.size() + " tests passed");
        if (passed != tests.size()) {
            System.exit(1);
        }
    }
}
