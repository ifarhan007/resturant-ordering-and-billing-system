package restaurant.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import restaurant.model.Bill;
import restaurant.model.CardPayment;
import restaurant.model.CashPayment;
import restaurant.model.Category;
import restaurant.model.Discount;
import restaurant.model.KitchenStatus;
import restaurant.model.MenuItem;
import restaurant.model.MobilePayment;
import restaurant.model.NoDiscount;
import restaurant.model.Order;
import restaurant.model.OrderType;
import restaurant.model.Payment;
import restaurant.model.PromoCodes;

/**
 * Sample data for the first run: a 25-item menu and one week of order history, so the
 * dashboard has something to show during the demonstration. Uses a fixed random seed (404),
 * so it generates the same history every time it is restored.
 */
public final class DemoData {

    private DemoData() {
    }

    public static void seedMenu(MenuManager menu) {
        add(menu, "French Fries", Category.STARTERS, "120", "Crispy golden fries with house seasoning", true);
        add(menu, "Chicken Wings", Category.STARTERS, "250", "Six spicy wings with garlic dip", true);
        add(menu, "Garlic Bread", Category.STARTERS, "130", "Toasted baguette, herb butter and cheese", true);
        add(menu, "Tomato Soup", Category.STARTERS, "150", "Slow-cooked tomato and basil soup", true);
        add(menu, "Caesar Salad", Category.STARTERS, "200", "Romaine, parmesan, croutons, creamy dressing", true);
        add(menu, "Chicken Burger", Category.BURGERS, "180", "Crispy chicken fillet, lettuce and mayo", true);
        add(menu, "Beef Burger", Category.BURGERS, "240", "Grilled beef patty, cheddar, caramelised onion", true);
        add(menu, "Club Sandwich", Category.BURGERS, "220", "Triple-decker with chicken, egg and cheese", true);
        add(menu, "Veggie Wrap", Category.BURGERS, "160", "Grilled vegetables and hummus in a tortilla", true);
        add(menu, "Grilled Chicken", Category.MAINS, "380", "Herb-marinated half chicken with vegetables", true);
        add(menu, "Fish & Chips", Category.MAINS, "340", "Battered fish, fries and tartar sauce", true);
        add(menu, "Pasta Alfredo", Category.MAINS, "320", "Creamy parmesan sauce with mushrooms", true);
        add(menu, "Margherita Pizza", Category.MAINS, "450", "Tomato, mozzarella and fresh basil, 10 inch", true);
        add(menu, "Kacchi Biryani", Category.RICE, "350", "Mutton kacchi with aromatic basmati rice", true);
        add(menu, "Chicken Biryani", Category.RICE, "280", "Classic chicken biryani with a boiled egg", true);
        add(menu, "Beef Tehari", Category.RICE, "260", "Old Dhaka style spiced beef and rice", true);
        add(menu, "Egg Fried Rice", Category.RICE, "200", "Wok-fried rice with egg and spring onion", true);
        add(menu, "Chocolate Brownie", Category.DESSERTS, "150", "Warm brownie with chocolate sauce", true);
        add(menu, "Cheesecake", Category.DESSERTS, "220", "New York style with berry compote", true);
        add(menu, "Firni", Category.DESSERTS, "90", "Traditional rice pudding with cardamom", true);
        add(menu, "Ice Cream Sundae", Category.DESSERTS, "140", "Three scoops, nuts and caramel", false);
        add(menu, "Cola", Category.BEVERAGES, "60", "Chilled 330 ml can", true);
        add(menu, "Mint Lemonade", Category.BEVERAGES, "80", "Fresh lemon, mint and crushed ice", true);
        add(menu, "Cold Coffee", Category.BEVERAGES, "160", "Iced coffee with vanilla ice cream", true);
        add(menu, "Mango Lassi", Category.BEVERAGES, "120", "Sweet yogurt and mango smoothie", true);
        add(menu, "Mineral Water", Category.BEVERAGES, "30", "500 ml bottle", true);
    }

    private static void add(MenuManager menu, String name, Category c, String price, String desc, boolean available) {
        menu.addItem(name, c, new BigDecimal(price), desc, available);
    }

    /** One week of paid orders, two served-but-unpaid tables and three orders in the kitchen queue. */
    public static void seedOrders(MenuManager menu, OrderManager orders, BillCalculator billing) {
        Random rnd = new Random(404);
        List<MenuItem> pool = new ArrayList<>();
        for (MenuItem m : menu.getAllItems()) {
            if (m.isAvailable()) {
                int weight = popularity(m.getName());
                for (int i = 0; i < weight; i++) {
                    pool.add(m);
                }
            }
        }
        if (pool.isEmpty()) {
            return;
        }
        LocalDateTime now = LocalDateTime.now().withSecond(0).withNano(0);
        LocalDateTime historyEnd = now.minusMinutes(70);
        List<LocalDateTime> times = new ArrayList<>();
        for (int daysAgo = 6; daysAgo >= 0; daysAgo--) {
            LocalDate day = now.toLocalDate().minusDays(daysAgo);
            int count = 9 + rnd.nextInt(8) + (day.getDayOfWeek().getValue() >= 5 ? 4 : 0);
            for (int i = 0; i < count; i++) {
                LocalDateTime t = LocalDateTime.of(day, LocalTime.of(11, 0)).plusMinutes(rnd.nextInt(11 * 60 + 30));
                if (t.isBefore(historyEnd)) {
                    times.add(t);
                }
            }
        }
        Collections.sort(times);
        int number = orders.peekNextOrderNumber();
        String[] cashiers = {"Counter Staff", "Restaurant Manager"};
        for (LocalDateTime t : times) {
            Order o = randomOrder(number++, t, rnd, pool);
            Discount d = rnd.nextInt(100) < 12 ? randomPromo(rnd) : NoDiscount.INSTANCE;
            Bill preview = billing.preview(o, d);
            Bill bill = billing.generate(o, d, randomPayment(rnd, preview.getTotal()), cashiers[rnd.nextInt(2)],
                    t.plusMinutes(25 + rnd.nextInt(35)));
            o.restoreState(KitchenStatus.SERVED, t.plusMinutes(12 + rnd.nextInt(15)), bill);
            orders.restoreOrder(o);
        }
        // Tables still eating: served, waiting for their bill.
        int[] servedAgo = {52, 38};
        for (int ago : servedAgo) {
            Order o = randomOrder(number++, now.minusMinutes(ago), rnd, pool);
            o.setType(OrderType.DINE_IN);
            o.restoreState(KitchenStatus.SERVED, now.minusMinutes(ago - 18), null);
            orders.restoreOrder(o);
        }
        // The live kitchen queue (FIFO): oldest first.
        int[] queuedAgo = {14, 8, 3};
        for (int i = 0; i < queuedAgo.length; i++) {
            Order o = randomOrder(number++, now.minusMinutes(queuedAgo[i]), rnd, pool);
            Bill bill = null;
            if (i == 1) {
                o.setType(OrderType.TAKEAWAY);
                o.setCustomerName("Ayesha");
                bill = billing.generate(o, NoDiscount.INSTANCE, new CardPayment("4242"), "Counter Staff",
                        now.minusMinutes(queuedAgo[i] - 1));
            } else {
                o.setType(OrderType.DINE_IN);
            }
            o.restoreState(KitchenStatus.IN_QUEUE, null, bill);
            orders.restoreOrder(o);
        }
    }

    private static Order randomOrder(int number, LocalDateTime time, Random rnd, List<MenuItem> pool) {
        Order o = new Order(number, time);
        if (rnd.nextInt(100) < 70) {
            o.setType(OrderType.DINE_IN);
            o.setTableNumber(1 + rnd.nextInt(12));
        } else {
            o.setType(OrderType.TAKEAWAY);
        }
        int lines = 1 + rnd.nextInt(4);
        for (int i = 0; i < lines; i++) {
            MenuItem item = pool.get(rnd.nextInt(pool.size()));
            int qty = rnd.nextInt(10) < 7 ? 1 : 2 + rnd.nextInt(2);
            o.addItem(item, qty);
        }
        return o;
    }

    private static Discount randomPromo(Random rnd) {
        String[] codes = {"WELCOME10", "STUDENT15", "FLAT50"};
        return PromoCodes.redeem(codes[rnd.nextInt(codes.length)]);
    }

    private static Payment randomPayment(Random rnd, BigDecimal total) {
        int pick = rnd.nextInt(100);
        if (pick < 50) {
            int step = rnd.nextBoolean() ? 100 : 500;
            BigDecimal rounded = total.divide(BigDecimal.valueOf(step), 0, java.math.RoundingMode.CEILING)
                    .multiply(BigDecimal.valueOf(step));
            return new CashPayment(rounded);
        }
        if (pick < 75) {
            return new CardPayment(String.format(java.util.Locale.ROOT, "%04d", rnd.nextInt(10000)));
        }
        String provider = MobilePayment.PROVIDERS[rnd.nextInt(3)];
        StringBuilder txn = new StringBuilder();
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ0123456789";
        for (int i = 0; i < 10; i++) {
            txn.append(chars.charAt(rnd.nextInt(chars.length())));
        }
        return new MobilePayment(provider, txn.toString());
    }

    private static int popularity(String name) {
        switch (name) {
            case "Chicken Burger":
            case "Kacchi Biryani":
                return 10;
            case "French Fries":
            case "Cola":
                return 9;
            case "Chicken Biryani":
            case "Beef Burger":
            case "Cold Coffee":
                return 7;
            case "Margherita Pizza":
            case "Mint Lemonade":
            case "Chicken Wings":
                return 5;
            default:
                return 3;
        }
    }
}
