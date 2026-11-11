package restaurant.service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import restaurant.model.Bill;
import restaurant.model.Category;
import restaurant.model.Discount;
import restaurant.model.KitchenStatus;
import restaurant.model.MenuItem;
import restaurant.model.Order;
import restaurant.model.OrderItem;
import restaurant.model.OrderType;
import restaurant.model.Payment;
import restaurant.model.Settings;
import restaurant.util.CsvUtil;

/**
 * Saves and loads everything as human-readable files in the {@code data/} folder:
 * <ul>
 *   <li>{@code menu.csv} - one row per menu item</li>
 *   <li>{@code orders.csv} - O (order), I (item) and B (bill) rows</li>
 *   <li>{@code settings.properties}</li>
 *   <li>{@code receipts/} - saved .txt receipts</li>
 * </ul>
 * Files are written to a temporary file first and then moved, so a crash never leaves half a file.
 * Damaged lines are skipped instead of crashing the program.
 */
public class DataStore {

    private final File dataDir;
    private final File menuFile;
    private final File ordersFile;
    private final File settingsFile;
    private final File receiptsDir;

    public DataStore(File baseDir) {
        this.dataDir = new File(baseDir, "data");
        this.menuFile = new File(dataDir, "menu.csv");
        this.ordersFile = new File(dataDir, "orders.csv");
        this.settingsFile = new File(dataDir, "settings.properties");
        this.receiptsDir = new File(dataDir, "receipts");
    }

    public File getDataDir() {
        return dataDir;
    }

    public File getReceiptsDir() {
        return receiptsDir;
    }

    public boolean hasSavedMenu() {
        return menuFile.isFile();
    }

    // ------------------------------------------------------------------ menu

    public void saveMenu(MenuManager menu) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("id,name,category,price,available,description");
        for (MenuItem m : menu.getAllItems()) {
            lines.add(CsvUtil.toLine(m.getId(), m.getName(), m.getCategory().name(),
                    m.getPrice().toPlainString(), m.isAvailable(), m.getDescription()));
        }
        writeLines(menuFile, lines);
    }

    /** @return the number of damaged lines that were skipped */
    public int loadMenu(MenuManager menu) throws IOException {
        int skipped = 0;
        List<String> lines = readLines(menuFile);
        for (int i = 1; i < lines.size(); i++) {
            if (lines.get(i).trim().isEmpty()) {
                continue;
            }
            try {
                List<String> f = CsvUtil.parseLine(lines.get(i));
                menu.restoreItem(new MenuItem(Integer.parseInt(f.get(0)), f.get(1), Category.parse(f.get(2)),
                        new BigDecimal(f.get(3)), f.size() > 5 ? f.get(5) : "", Boolean.parseBoolean(f.get(4))));
            } catch (RuntimeException e) {
                skipped++;
            }
        }
        return skipped;
    }

    // ------------------------------------------------------------------ orders

    public void saveOrders(OrderManager orders) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("# O,number,createdAt,type,table,customer,kitchenStatus,servedAt,note");
        lines.add("# I,number,menuItemId,name,category,unitPrice,quantity");
        lines.add("# B,number,subtotal,discountCode,discountValue,discountLabel,discountAmount,"
                + "servicePercent,serviceCharge,vatPercent,vat,total,payment,generatedAt,cashier");
        for (Order o : orders.getAllOrders()) {
            lines.add(CsvUtil.toLine("O", o.getOrderNumber(), o.getCreatedAt(), o.getType().name(),
                    o.getTableNumber(), o.getCustomerName(), o.getKitchenStatus().name(),
                    o.getServedAt() == null ? "" : o.getServedAt(), o.getNote()));
            for (OrderItem i : o.getItems()) {
                lines.add(CsvUtil.toLine("I", o.getOrderNumber(), i.getMenuItemId(), i.getName(),
                        i.getCategory().name(), i.getUnitPrice().toPlainString(), i.getQuantity()));
            }
            Bill b = o.getBill();
            if (b != null) {
                lines.add(CsvUtil.toLine("B", o.getOrderNumber(), b.getSubtotal().toPlainString(),
                        b.getDiscount().getCode(), b.getDiscount().getValue().toPlainString(), b.getDiscount().getLabel(),
                        b.getDiscountAmount().toPlainString(), b.getServicePercent().toPlainString(),
                        b.getServiceCharge().toPlainString(), b.getVatPercent().toPlainString(),
                        b.getVat().toPlainString(), b.getTotal().toPlainString(),
                        b.getPayment() == null ? "" : b.getPayment().encode(), b.getGeneratedAt(), b.getCashier()));
            }
        }
        writeLines(ordersFile, lines);
    }

    /** @return the number of damaged lines that were skipped */
    public int loadOrders(OrderManager orders) throws IOException {
        if (!ordersFile.isFile()) {
            return 0;
        }
        int skipped = 0;
        Map<Integer, Order> byNumber = new HashMap<>();
        Map<Integer, KitchenStatus> statuses = new HashMap<>();
        Map<Integer, LocalDateTime> servedTimes = new HashMap<>();
        Map<Integer, Bill> bills = new HashMap<>();
        List<Order> inOrder = new ArrayList<>();
        for (String line : readLines(ordersFile)) {
            if (line.trim().isEmpty() || line.startsWith("#")) {
                continue;
            }
            try {
                List<String> f = CsvUtil.parseLine(line);
                int number = Integer.parseInt(f.get(1));
                switch (f.get(0)) {
                    case "O": {
                        Order o = new Order(number, LocalDateTime.parse(f.get(2)));
                        o.setType(OrderType.valueOf(f.get(3)));
                        o.setTableNumber(Integer.parseInt(f.get(4)));
                        o.setCustomerName(f.get(5));
                        o.setNote(f.size() > 8 ? f.get(8) : "");
                        statuses.put(number, KitchenStatus.valueOf(f.get(6)));
                        if (!f.get(7).isEmpty()) {
                            servedTimes.put(number, LocalDateTime.parse(f.get(7)));
                        }
                        byNumber.put(number, o);
                        inOrder.add(o);
                        break;
                    }
                    case "I":
                        byNumber.get(number).restoreLine(new OrderItem(Integer.parseInt(f.get(2)), f.get(3),
                                Category.parse(f.get(4)), new BigDecimal(f.get(5)), Integer.parseInt(f.get(6))));
                        break;
                    case "B": {
                        Discount d = Discount.restore(f.get(3), new BigDecimal(f.get(4)), f.get(5));
                        Payment p = f.get(12).isEmpty() ? null : Payment.decode(f.get(12));
                        bills.put(number, new Bill(new BigDecimal(f.get(2)), d, new BigDecimal(f.get(6)),
                                new BigDecimal(f.get(7)), new BigDecimal(f.get(8)), new BigDecimal(f.get(9)),
                                new BigDecimal(f.get(10)), new BigDecimal(f.get(11)), p,
                                LocalDateTime.parse(f.get(13)), f.size() > 14 ? f.get(14) : ""));
                        break;
                    }
                    default:
                        skipped++;
                }
            } catch (RuntimeException e) {
                skipped++;
            }
        }
        for (Order o : inOrder) {
            if (o.isEmpty()) {
                skipped++;
                continue;
            }
            int n = o.getOrderNumber();
            o.restoreState(statuses.get(n), servedTimes.get(n), bills.get(n));
            orders.restoreOrder(o);
        }
        return skipped;
    }

    // ------------------------------------------------------------------ settings & receipts

    public void saveSettings(Settings settings) throws IOException {
        dataDir.mkdirs();
        File tmp = new File(dataDir, "settings.properties.tmp");
        try (Writer w = Files.newBufferedWriter(tmp.toPath(), StandardCharsets.UTF_8)) {
            settings.toProperties().store(w, "Restaurant Ordering & Billing System settings");
        }
        Files.move(tmp.toPath(), settingsFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    public void loadSettings(Settings settings) throws IOException {
        if (!settingsFile.isFile()) {
            return;
        }
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(settingsFile.toPath(), StandardCharsets.UTF_8)) {
            p.load(r);
        }
        settings.loadFrom(p);
    }

    public File saveReceipt(Order order, String text) throws IOException {
        receiptsDir.mkdirs();
        File file = new File(receiptsDir, "Receipt_" + order.getDisplayNumber().substring(1) + ".txt");
        try (Writer w = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            w.write(text.replace("\n", System.lineSeparator()));
        }
        return file;
    }

    public void writeTextFile(File file, List<String> lines) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            for (String line : lines) {
                w.write(line);
                w.newLine();
            }
        }
    }

    // ------------------------------------------------------------------ helpers

    private void writeLines(File target, List<String> lines) throws IOException {
        dataDir.mkdirs();
        File tmp = new File(target.getParentFile(), target.getName() + ".tmp");
        writeTextFile(tmp, lines);
        Files.move(tmp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    private List<String> readLines(File file) throws IOException {
        List<String> lines = new ArrayList<>();
        try (BufferedReader r = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            String line;
            while ((line = r.readLine()) != null) {
                lines.add(line);
            }
        }
        return lines;
    }
}
