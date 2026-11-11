package restaurant.service;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import restaurant.exception.AccessDeniedException;
import restaurant.exception.InvalidInputException;
import restaurant.model.Bill;
import restaurant.model.Category;
import restaurant.model.Discount;
import restaurant.model.MenuItem;
import restaurant.model.Order;
import restaurant.model.OrderItem;
import restaurant.model.OrderType;
import restaurant.model.Payment;
import restaurant.model.Settings;
import restaurant.model.User;
import restaurant.util.CsvUtil;
import restaurant.util.Money;

/**
 * Integration module - the single entry point the GUI talks to (Facade pattern).
 * <p>
 * It combines the menu, order, billing, analytics, authentication and storage modules, checks
 * permissions, saves after every change, and notifies listening screens (Observer pattern).
 */
public class RestaurantSystem {

    private final Settings settings = new Settings();
    private final MenuManager menu = new MenuManager();
    private final OrderManager orders = new OrderManager();
    private final BillCalculator billing = new BillCalculator(settings);
    private final SalesAnalytics analytics = new SalesAnalytics(orders);
    private final AuthService auth = new AuthService();
    private final List<DataListener> listeners = new CopyOnWriteArrayList<>();
    private final DataStore store;
    private User currentUser;
    private String lastSaveError;
    private int skippedLinesOnLoad;

    private RestaurantSystem(DataStore store) {
        this.store = store;
    }

    /** An empty system that never touches the disk (used by the Test Lab). */
    public static RestaurantSystem inMemory() {
        return new RestaurantSystem(null);
    }

    /** Opens the saved data in {@code baseDir/data}, or creates the demo data on first run. */
    public static RestaurantSystem open(File baseDir) {
        RestaurantSystem system = new RestaurantSystem(new DataStore(baseDir));
        DataStore store = system.store;
        try {
            store.loadSettings(system.settings);
            Money.setCurrency(system.settings.getCurrency());
            if (store.hasSavedMenu()) {
                system.skippedLinesOnLoad += store.loadMenu(system.menu);
                system.skippedLinesOnLoad += store.loadOrders(system.orders);
                return system;
            }
        } catch (IOException e) {
            system.lastSaveError = "Could not read saved data: " + e.getMessage();
        }
        system.seedDemoData();
        system.saveAll();
        return system;
    }

    private void seedDemoData() {
        menu.clear();
        orders.clear();
        DemoData.seedMenu(menu);
        DemoData.seedOrders(menu, orders, billing);
    }

    // ================================================================== session

    public User login(String username, String password) {
        currentUser = auth.login(username, password);
        fire(ChangeType.SESSION);
        return currentUser;
    }

    public void logout() {
        currentUser = null;
        fire(ChangeType.SESSION);
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean canManageMenu() {
        return currentUser != null && currentUser.canManageMenu();
    }

    public boolean canChangeSettings() {
        return currentUser != null && currentUser.canChangeSettings();
    }

    private void requireManager(String action) {
        if (!canManageMenu()) {
            throw new AccessDeniedException("Only a manager can " + action);
        }
    }

    private String cashierName() {
        return currentUser == null ? "" : currentUser.getDisplayName();
    }

    // ================================================================== menu

    public MenuItem addMenuItem(String name, Category category, BigDecimal price, String description, boolean available) {
        requireManager("add menu items");
        MenuItem item = menu.addItem(name, category, price, description, available);
        changed(ChangeType.MENU);
        return item;
    }

    public MenuItem updateMenuItem(int id, String name, Category category, BigDecimal price, String description, boolean available) {
        requireManager("edit menu items");
        MenuItem item = menu.updateItem(id, name, category, price, description, available);
        changed(ChangeType.MENU);
        return item;
    }

    public MenuItem setItemAvailable(int id, boolean available) {
        requireManager("change item availability");
        MenuItem item = menu.setAvailable(id, available);
        changed(ChangeType.MENU);
        return item;
    }

    public MenuItem removeMenuItem(int id) {
        requireManager("remove menu items");
        MenuItem item = menu.removeItem(id);
        changed(ChangeType.MENU);
        return item;
    }

    // ================================================================== orders

    public Order newDraftOrder() {
        return orders.createDraft();
    }

    /** Sends the order to the back of the kitchen queue (pay later). */
    public Order placeOrder(Order draft) {
        validateTable(draft);
        orders.placeOrder(draft);
        changed(ChangeType.ORDERS);
        return draft;
    }

    /** Serves the order at the head of the kitchen queue. Returns null when the queue is empty. */
    public Order serveNextOrder() {
        Order served = orders.serveNext();
        if (served != null) {
            changed(ChangeType.ORDERS);
        }
        return served;
    }

    public Bill previewBill(Order order, Discount discount) {
        return billing.preview(order, discount);
    }

    /**
     * Generates the final bill and records the payment. If the order is still a draft it is
     * placed in the kitchen queue as well (pay first, then cook).
     * The bill is validated BEFORE anything changes, so a failed payment changes nothing.
     */
    public Bill checkout(Order order, Discount discount, Payment payment) {
        if (order != null && order.isEditable()) {
            validateTable(order);
        }
        Bill bill = billing.generate(order, discount, payment, cashierName());
        if (order.isEditable()) {
            orders.placeOrder(order);
        }
        orders.recordPayment(order, bill);
        changed(ChangeType.ORDERS);
        return bill;
    }

    private void validateTable(Order order) {
        if (order != null && order.getType() == OrderType.DINE_IN && order.getTableNumber() > settings.getTableCount()) {
            throw new InvalidInputException("Table " + order.getTableNumber() + " does not exist (the restaurant has "
                    + settings.getTableCount() + " tables)");
        }
    }

    // ================================================================== settings & data

    /** Validates all values on a copy first, so nothing changes if one value is invalid. */
    public void updateSettings(String name, String address, String phone, BigDecimal servicePercent,
                               BigDecimal vatPercent, String currency, int tables) {
        if (!canChangeSettings()) {
            throw new AccessDeniedException("Only a manager can change settings");
        }
        Settings check = new Settings();
        check.setRestaurantName(name);
        check.setAddress(address);
        check.setPhone(phone);
        check.setServicePercent(servicePercent);
        check.setVatPercent(vatPercent);
        check.setCurrency(currency);
        check.setTableCount(tables);
        settings.loadFrom(check.toProperties());
        Money.setCurrency(settings.getCurrency());
        changed(ChangeType.SETTINGS);
    }

    public void restoreDemoData() {
        requireManager("restore the demo data");
        seedDemoData();
        changed(ChangeType.MENU);
        changed(ChangeType.ORDERS);
    }

    public void clearOrderHistory() {
        requireManager("clear the order history");
        orders.clear();
        changed(ChangeType.ORDERS);
    }

    public File saveReceipt(Order order) throws IOException {
        if (store == null) {
            throw new IOException("Saving is disabled in test mode");
        }
        return store.saveReceipt(order, ReceiptFormatter.format(order, settings));
    }

    public String receiptText(Order order) {
        return ReceiptFormatter.format(order, settings);
    }

    /** Writes every order line as a spreadsheet-friendly CSV sales report. */
    public void exportSalesReport(File file) throws IOException {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        List<String> lines = new ArrayList<>();
        lines.add("Order,Placed,Type,Table,Item,Category,Unit price,Qty,Line total,Order total,Payment,Status");
        for (Order o : orders.getAllOrders()) {
            for (OrderItem i : o.getItems()) {
                lines.add(CsvUtil.toLine(o.getDisplayNumber(), o.getCreatedAt().format(f), o.getType(),
                        o.getType() == OrderType.DINE_IN ? o.getTableNumber() : "", i.getName(), i.getCategory(),
                        i.getUnitPrice().toPlainString(), i.getQuantity(), i.getLineTotal().toPlainString(),
                        o.isPaid() ? o.getBill().getTotal().toPlainString() : "",
                        o.isPaid() && o.getBill().getPayment() != null ? o.getBill().getPayment().getMethodName() : "",
                        o.getPaymentStatus()));
            }
        }
        new DataStore(file.getParentFile()).writeTextFile(file, lines);
    }

    // ================================================================== persistence & events

    private void changed(ChangeType type) {
        if (store != null) {
            try {
                switch (type) {
                    case MENU:
                        store.saveMenu(menu);
                        break;
                    case ORDERS:
                        store.saveOrders(orders);
                        break;
                    case SETTINGS:
                        store.saveSettings(settings);
                        break;
                    default:
                        break;
                }
                lastSaveError = null;
            } catch (IOException e) {
                lastSaveError = "Could not save: " + e.getMessage();
            }
        }
        fire(type);
    }

    public void saveAll() {
        if (store == null) {
            return;
        }
        try {
            store.saveSettings(settings);
            store.saveMenu(menu);
            store.saveOrders(orders);
            lastSaveError = null;
        } catch (IOException e) {
            lastSaveError = "Could not save: " + e.getMessage();
        }
    }

    private void fire(ChangeType type) {
        for (DataListener l : listeners) {
            l.dataChanged(type);
        }
    }

    public void addListener(DataListener listener) {
        listeners.add(listener);
    }

    public void removeListener(DataListener listener) {
        listeners.remove(listener);
    }

    /** Non-null if the last save failed (shown as a warning in the GUI). */
    public String getLastSaveError() {
        return lastSaveError;
    }

    public int getSkippedLinesOnLoad() {
        return skippedLinesOnLoad;
    }

    public File getDataDir() {
        return store == null ? null : store.getDataDir();
    }

    // ================================================================== accessors

    public Settings getSettings() {
        return settings;
    }

    public MenuManager getMenu() {
        return menu;
    }

    public OrderManager getOrders() {
        return orders;
    }

    public SalesAnalytics getAnalytics() {
        return analytics;
    }

    public AuthService getAuth() {
        return auth;
    }
}
