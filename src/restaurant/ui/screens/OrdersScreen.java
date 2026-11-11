package restaurant.ui.screens;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;

import restaurant.model.KitchenStatus;
import restaurant.model.Order;
import restaurant.model.PaymentStatus;
import restaurant.ui.AppContext;
import restaurant.ui.Theme;
import restaurant.ui.components.Badge;
import restaurant.ui.components.Chip;
import restaurant.ui.components.EmptyState;
import restaurant.ui.components.ReceiptView;
import restaurant.ui.components.RoundedPanel;
import restaurant.ui.components.RowLayout;
import restaurant.ui.components.ScreenHeader;
import restaurant.ui.components.Toast;
import restaurant.ui.components.UIButton;
import restaurant.ui.components.UITable;
import restaurant.ui.components.UITextField;
import restaurant.ui.components.Ui;
import restaurant.util.Money;

/** Every order in one table with filters, plus a live receipt preview and billing actions. */
public class OrdersScreen extends Screen {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("h:mm a", Locale.US);
    private static final DateTimeFormatter DAY_TIME = DateTimeFormatter.ofPattern("d MMM, h:mm a", Locale.US);

    private final UITextField search = new UITextField("Search order number, table or customer", "search");
    private final Map<String, Chip> chips = new LinkedHashMap<>();
    private String filter = "all";
    private final OrdersModel model = new OrdersModel();
    private final UITable table = new UITable(model);
    private final ReceiptView receipt = new ReceiptView();
    private final CardLayout detailCards = new CardLayout();
    private final JPanel detailHost = new JPanel(detailCards);
    private final JLabel detailTitle = Ui.label("", Theme.serif(22f), Theme.INK);
    private final Badge kitchenBadge = Badge.kitchen(KitchenStatus.DRAFT);
    private final Badge paymentBadge = Badge.payment(PaymentStatus.UNPAID);
    private final UIButton billButton = new UIButton("Generate bill", "cash", UIButton.Kind.PRIMARY);
    private final UIButton printButton = new UIButton("Print", "printer", UIButton.Kind.SECONDARY);
    private final UIButton saveButton = new UIButton("Save .txt", "download", UIButton.Kind.SECONDARY);
    private final JLabel countLabel = Ui.label("", Theme.sans(13f), Theme.SLATE);
    private Order selected;

    public OrdersScreen(AppContext app) {
        super(app);
        ScreenHeader header = new ScreenHeader("04  /  Orders & billing", "Orders & billing",
                "Select an order to bill it, reprint its receipt or save it as a text file.");
        UIButton export = new UIButton("Export sales report", "download", UIButton.Kind.SECONDARY);
        export.addActionListener(e -> export());
        header.getActions().add(export);
        add(header, BorderLayout.NORTH);

        JPanel left = Ui.transparent(new BorderLayout(0, 10));
        JPanel toolbar = Ui.transparent(new RowLayout(8));
        toolbar.setBorder(new EmptyBorder(0, 10, 0, 10));
        search.setPreferredSize(new Dimension(320, 40));
        toolbar.add(search, RowLayout.GROW);
        String[][] defs = {{"all", "All"}, {"unpaid", "Unpaid"}, {"kitchen", "In kitchen"}, {"paid", "Paid"}, {"today", "Today"}};
        for (String[] d : defs) {
            Chip c = new Chip(d[1]);
            c.addActionListener(e -> setFilter(d[0]));
            chips.put(d[0], c);
            toolbar.add(c);
        }
        chips.get("all").setSelected(true);
        left.add(toolbar, BorderLayout.NORTH);

        table.setColumnWidths(76, 146, 96, 64, 96, 118, 100);
        table.getColumnModel().getColumn(0).setCellRenderer(new UITable.TextRenderer(SwingConstants.LEFT, true));
        table.getColumnModel().getColumn(3).setCellRenderer(new UITable.TextRenderer(SwingConstants.LEFT, false).color(Theme.SLATE));
        table.getColumnModel().getColumn(4).setCellRenderer(new UITable.TextRenderer(SwingConstants.RIGHT, true));
        table.getColumnModel().getColumn(5).setCellRenderer(new UITable.BadgeRenderer(v -> Badge.kitchen((KitchenStatus) v)));
        table.getColumnModel().getColumn(6).setCellRenderer(new UITable.BadgeRenderer(v -> Badge.payment((PaymentStatus) v)));
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int r = table.getSelectedRow();
                showDetail(r >= 0 ? model.rows.get(r) : null);
            }
        });
        JPanel tableCard = (JPanel) UITable.inCard(table);
        JPanel tableArea = Ui.transparent(new BorderLayout(0, 6));
        tableArea.add(tableCard, BorderLayout.CENTER);
        countLabel.setBorder(new EmptyBorder(0, 12, 0, 0));
        tableArea.add(countLabel, BorderLayout.SOUTH);
        left.add(tableArea, BorderLayout.CENTER);

        RoundedPanel detail = new RoundedPanel(new BorderLayout(0, 12), new Color(0xF7F7F9)) {
            private static final long serialVersionUID = 1L;

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(404, 100);
            }
        };
        detail.shadow(10).padding(18, 20, 18, 20).radius(16);
        JPanel detailTop = Ui.column(6);
        detailTop.add(Ui.label("SELECTED ORDER", Theme.eyebrow(11.5f), Theme.ORANGE));
        detailTop.add(detailTitle);
        JPanel badges = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        badges.add(kitchenBadge);
        badges.add(Ui.hgap(8));
        badges.add(paymentBadge);
        detailTop.add(badges);
        JPanel receiptHolder = new JPanel(new GridBagLayout());
        receiptHolder.setBackground(new Color(0xF7F7F9));
        receiptHolder.add(receipt);
        JPanel detailBody = Ui.transparent(new BorderLayout(0, 12));
        detailBody.add(detailTop, BorderLayout.NORTH);
        detailBody.add(Ui.scroll(receiptHolder, new Color(0xF7F7F9)), BorderLayout.CENTER);
        JPanel actions = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        actions.add(billButton);
        actions.add(Ui.hgap(8));
        actions.add(printButton);
        actions.add(Ui.hgap(8));
        actions.add(saveButton);
        detailBody.add(actions, BorderLayout.SOUTH);
        detailHost.setOpaque(false);
        detailHost.add(new EmptyState("receipt", "No order selected", "Pick an order from the table."), "empty");
        detailHost.add(detailBody, "detail");
        detail.add(detailHost, BorderLayout.CENTER);

        JPanel body = Ui.transparent(new BorderLayout(14, 0));
        body.add(left, BorderLayout.CENTER);
        body.add(detail, BorderLayout.EAST);
        add(body, BorderLayout.CENTER);

        billButton.addActionListener(e -> bill());
        printButton.addActionListener(e -> print());
        saveButton.addActionListener(e -> save());
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refresh();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refresh();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refresh();
            }
        });
        showDetail(null);
    }

    private void setFilter(String key) {
        filter = key;
        for (Map.Entry<String, Chip> e : chips.entrySet()) {
            e.getValue().setSelected(e.getKey().equals(key));
        }
        refresh();
    }

    /** Opens this screen with the given order selected. */
    public void select(Order order) {
        if (!search.getText().isEmpty()) {
            search.setText("");
        }
        setFilter("all");
        int i = model.rows.indexOf(order);
        if (i >= 0) {
            table.setRowSelectionInterval(i, i);
            table.scrollRectToVisible(table.getCellRect(i, 0, true));
        }
    }

    private boolean matches(Order o, String q) {
        switch (filter) {
            case "unpaid":
                if (o.isPaid()) {
                    return false;
                }
                break;
            case "paid":
                if (!o.isPaid()) {
                    return false;
                }
                break;
            case "kitchen":
                if (o.getKitchenStatus() != KitchenStatus.IN_QUEUE) {
                    return false;
                }
                break;
            case "today":
                if (!o.getCreatedAt().toLocalDate().equals(LocalDate.now())) {
                    return false;
                }
                break;
            default:
                break;
        }
        if (q.isEmpty()) {
            return true;
        }
        return o.getDisplayNumber().contains(q) || String.valueOf(o.getOrderNumber()).equals(q)
                || o.getTableLabel().toLowerCase(Locale.ROOT).contains(q)
                || o.getCustomerName().toLowerCase(Locale.ROOT).contains(q);
    }

    @Override
    public void refresh() {
        Order keep = selected;
        String q = search.getText().trim().toLowerCase(Locale.ROOT);
        List<Order> all = app.system().getOrders().getAllOrders();
        List<Order> rows = new ArrayList<>();
        int unpaid = 0;
        int kitchen = 0;
        for (int i = all.size() - 1; i >= 0; i--) {
            Order o = all.get(i);
            if (!o.isPaid()) {
                unpaid++;
            }
            if (o.getKitchenStatus() == KitchenStatus.IN_QUEUE) {
                kitchen++;
            }
            if (matches(o, q)) {
                rows.add(o);
            }
        }
        chips.get("all").setCount(String.valueOf(all.size()));
        chips.get("unpaid").setCount(String.valueOf(unpaid));
        chips.get("kitchen").setCount(String.valueOf(kitchen));
        model.setRows(rows);
        countLabel.setText("Showing " + rows.size() + " of " + all.size() + " orders  \u00B7  linear search over an ArrayList<Order>");
        int idx = keep == null ? -1 : rows.indexOf(keep);
        if (idx >= 0) {
            table.setRowSelectionInterval(idx, idx);
            showDetail(keep);
        } else {
            showDetail(null);
        }
    }

    private void showDetail(Order o) {
        selected = o;
        if (o == null) {
            detailCards.show(detailHost, "empty");
            return;
        }
        detailTitle.setText("Order " + o.getDisplayNumber() + "  \u00B7  " + o.getTableLabel());
        kitchenBadge.setKitchen(o.getKitchenStatus());
        paymentBadge.setPayment(o.getPaymentStatus());
        receipt.show(o, o.isPaid() ? o.getBill() : app.system().previewBill(o, null), app.system().getSettings());
        billButton.setVisible(!o.isPaid());
        saveButton.setVisible(o.isPaid());
        detailCards.show(detailHost, "detail");
        detailHost.revalidate();
        detailHost.repaint();
    }

    private void bill() {
        if (selected == null || selected.isPaid()) {
            return;
        }
        Order o = selected;
        if (app.checkout(o) != null) {
            app.showReceipt(o);
        }
    }

    private void print() {
        if (selected == null) {
            return;
        }
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setPrintable(receipt);
        try {
            if (job.printDialog()) {
                job.print();
                app.toast("Receipt sent to the printer", Toast.Type.SUCCESS);
            }
        } catch (PrinterException | RuntimeException ex) {
            app.toast("Could not print: " + ex.getMessage(), Toast.Type.ERROR);
        }
    }

    private void save() {
        if (selected == null || !selected.isPaid()) {
            return;
        }
        try {
            File f = app.system().saveReceipt(selected);
            app.toast("Saved " + f.getName() + " in " + f.getParentFile().getPath(), Toast.Type.SUCCESS);
        } catch (IOException ex) {
            app.toast("Could not save: " + ex.getMessage(), Toast.Type.ERROR);
        }
    }

    private void export() {
        JFileChooser chooser = new JFileChooser(app.system().getDataDir());
        chooser.setDialogTitle("Export sales report (CSV)");
        chooser.setSelectedFile(new File("sales-report-" + LocalDate.now() + ".csv"));
        if (chooser.showSaveDialog(app.frame()) == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            if (!f.getName().toLowerCase(Locale.ROOT).endsWith(".csv")) {
                f = new File(f.getParentFile(), f.getName() + ".csv");
            }
            try {
                app.system().exportSalesReport(f);
                app.toast("Sales report saved: " + f.getName() + " (opens in Excel)", Toast.Type.SUCCESS);
            } catch (IOException ex) {
                app.toast("Could not export: " + ex.getMessage(), Toast.Type.ERROR);
            }
        }
    }

    /** Table model over the filtered list of orders. */
    private final class OrdersModel extends AbstractTableModel {
        private static final long serialVersionUID = 1L;
        private final String[] columns = {"Order", "Placed", "Table", "Qty", "Total", "Kitchen", "Payment"};
        private List<Order> rows = new ArrayList<>();

        void setRows(List<Order> rows) {
            this.rows = rows;
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return rows.size();
        }

        @Override
        public int getColumnCount() {
            return columns.length;
        }

        @Override
        public String getColumnName(int c) {
            return columns[c];
        }

        @Override
        public Object getValueAt(int r, int c) {
            Order o = rows.get(r);
            switch (c) {
                case 0:
                    return o.getDisplayNumber();
                case 1:
                    return o.getCreatedAt().toLocalDate().equals(LocalDate.now())
                            ? "Today " + o.getCreatedAt().format(TIME) : o.getCreatedAt().format(DAY_TIME);
                case 2:
                    return o.getTableLabel();
                case 3:
                    return o.getTotalQuantity();
                case 4:
                    return Money.format(o.getAmountDue());
                case 5:
                    return o.getKitchenStatus();
                default:
                    return o.getPaymentStatus();
            }
        }
    }

    /** Small helper for screenshots/demos. */
    public JLabel getCountLabel() {
        return countLabel;
    }
}
