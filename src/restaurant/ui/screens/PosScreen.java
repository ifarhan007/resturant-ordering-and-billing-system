package restaurant.ui.screens;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import restaurant.exception.RestaurantException;
import restaurant.model.Bill;
import restaurant.model.Category;
import restaurant.model.MenuItem;
import restaurant.model.Order;
import restaurant.model.OrderItem;
import restaurant.model.OrderType;
import restaurant.model.Settings;
import restaurant.service.ChangeType;
import restaurant.service.MenuSort;
import restaurant.service.RestaurantSystem;
import restaurant.ui.AppContext;
import restaurant.ui.Icons;
import restaurant.ui.Theme;
import restaurant.ui.components.Chip;
import restaurant.ui.components.ColumnLayout;
import restaurant.ui.components.EmptyState;
import restaurant.ui.components.GridFlowLayout;
import restaurant.ui.components.IconButton;
import restaurant.ui.components.QuantityStepper;
import restaurant.ui.components.RoundedPanel;
import restaurant.ui.components.RowLayout;
import restaurant.ui.components.ScreenHeader;
import restaurant.ui.components.ScrollablePanel;
import restaurant.ui.components.SegmentedControl;
import restaurant.ui.components.StepIndicator;
import restaurant.ui.components.Toast;
import restaurant.ui.components.UIButton;
import restaurant.ui.components.UIComboBox;
import restaurant.ui.components.UITextField;
import restaurant.ui.components.Ui;
import restaurant.util.Money;

/**
 * Point of sale. Follows the demo scenario from the slides:
 * 1 select menu items, 2 enter quantities, 3 review order, 4 generate final bill.
 */
public class PosScreen extends Screen {

    private static final long serialVersionUID = 1L;

    private final StepIndicator steps = new StepIndicator("Select items", "Quantities", "Review order", "Final bill");
    private final UITextField search = new UITextField("Search dishes\u2026", "search");
    private final UIComboBox<MenuSort> sortBox = new UIComboBox<>(MenuSort.values());
    private final Map<Category, Chip> chips = new EnumMap<>(Category.class);
    private final Chip allChip = new Chip("All");
    private final ScrollablePanel grid = new ScrollablePanel(new GridFlowLayout(200, 4, 4));
    private final CardLayout gridCards = new CardLayout();
    private final JPanel gridHost = new JPanel(gridCards);
    private Category filter;

    private transient Order draft;
    private boolean updatingForm;
    private final JLabel orderTitle = Ui.label("", Theme.serif(25f), Theme.INK);
    private final SegmentedControl typeToggle = new SegmentedControl(new String[]{"Dine-in", "Takeaway"}, new String[]{"utensils", "bag"});
    private final UIComboBox<String> tableBox = new UIComboBox<>(new String[]{"Table 1"});
    private final UITextField customer = new UITextField("Customer name (optional)", "user");
    private final ScrollablePanel lines = new ScrollablePanel(new ColumnLayout(0));
    private final CardLayout linesCards = new CardLayout();
    private final JPanel linesHost = new JPanel(linesCards);
    private final JLabel subtotal = valueLabel();
    private final JLabel serviceName = rowLabel();
    private final JLabel service = valueLabel();
    private final JLabel vatName = rowLabel();
    private final JLabel vat = valueLabel();
    private final JPanel serviceRow = summaryRow(serviceName, service);
    private final JPanel vatRow = summaryRow(vatName, vat);
    private final JLabel total = Ui.label("", Theme.serif(25f), Theme.WHITE);
    private final JLabel itemCount = Ui.label("", Theme.sans(12.5f), new Color(0xFCE1D8));
    private final UIButton sendButton = new UIButton("Send to kitchen", "flame", UIButton.Kind.SECONDARY);
    private final UIButton billButton = new UIButton("Review & bill", "receipt", UIButton.Kind.PRIMARY);

    public PosScreen(AppContext app) {
        super(app);
        ScreenHeader header = new ScreenHeader("02  /  New order", "Take an order",
                "Tap a dish to add it, adjust quantities, then review and generate the bill.");
        header.getActions().add(steps);
        add(header, BorderLayout.NORTH);

        JPanel body = Ui.transparent(new BorderLayout(14, 0));
        body.add(menuSide(), BorderLayout.CENTER);
        body.add(orderSide(), BorderLayout.EAST);
        add(body, BorderLayout.CENTER);
        newDraft();
    }

    // ================================================================== menu side

    private JComponent menuSide() {
        JPanel side = Ui.transparent(new BorderLayout(0, 10));
        JPanel toolbar = Ui.column(12);
        toolbar.setBorder(new EmptyBorder(0, 10, 0, 10));
        JPanel searchRow = Ui.transparent(new RowLayout(10));
        searchRow.add(search, RowLayout.GROW);
        sortBox.setPreferredSize(new Dimension(190, 40));
        searchRow.add(sortBox);
        toolbar.add(searchRow);
        JPanel chipRow = new restaurant.ui.components.WrapPanel(8, 8);
        allChip.setSelected(true);
        allChip.addActionListener(e -> setFilter(null));
        chipRow.add(allChip);
        for (Category c : Category.values()) {
            Chip chip = new Chip(c.getShortName()).dot(Theme.category(c));
            chip.addActionListener(e -> setFilter(c));
            chips.put(c, chip);
            chipRow.add(chip);
        }
        toolbar.add(chipRow);
        side.add(toolbar, BorderLayout.NORTH);

        gridHost.setOpaque(false);
        gridHost.add(Ui.scroll(grid), "grid");
        JPanel emptyHolder = Ui.transparent(new BorderLayout());
        emptyHolder.add(new EmptyState("search", "No dishes found", "Try another name or category."), BorderLayout.CENTER);
        gridHost.add(emptyHolder, "empty");
        side.add(gridHost, BorderLayout.CENTER);

        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                rebuildGrid();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                rebuildGrid();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                rebuildGrid();
            }
        });
        sortBox.addActionListener(e -> rebuildGrid());
        return side;
    }

    private void setFilter(Category c) {
        filter = c;
        allChip.setSelected(c == null);
        for (Map.Entry<Category, Chip> e : chips.entrySet()) {
            e.getValue().setSelected(e.getKey() == c);
        }
        rebuildGrid();
    }

    private void rebuildGrid() {
        RestaurantSystem system = app.system();
        List<MenuItem> sorted = system.getMenu().sorted((MenuSort) sortBox.getSelectedItem());
        String q = search.getText().trim();
        Set<Integer> matches = null;
        if (!q.isEmpty()) {
            matches = new HashSet<>();
            for (MenuItem m : system.getMenu().searchContains(q).getMatches()) {
                matches.add(m.getId());
            }
        }
        grid.removeAll();
        int shown = 0;
        for (MenuItem item : sorted) {
            if ((filter == null || item.getCategory() == filter) && (matches == null || matches.contains(item.getId()))) {
                grid.add(new MenuCard(item));
                shown++;
            }
        }
        for (Map.Entry<Category, Chip> e : chips.entrySet()) {
            e.getValue().setCount(String.valueOf(system.getMenu().getByCategory(e.getKey()).size()));
        }
        allChip.setCount(String.valueOf(system.getMenu().size()));
        gridCards.show(gridHost, shown == 0 ? "empty" : "grid");
        grid.revalidate();
        grid.repaint();
    }

    // ================================================================== order side

    private JComponent orderSide() {
        RoundedPanel panel = new RoundedPanel(new BorderLayout(0, 12), Theme.WHITE) {
            private static final long serialVersionUID = 1L;

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(410, 100);
            }
        };
        panel.shadow(12).padding(20, 22, 18, 22).radius(18);

        JPanel top = Ui.column(12);
        JPanel titleRow = Ui.transparent(new BorderLayout());
        JPanel titles = Ui.column(0);
        titles.add(Ui.label("CURRENT ORDER", Theme.eyebrow(11.5f), Theme.ORANGE));
        titles.add(orderTitle);
        titleRow.add(titles, BorderLayout.CENTER);
        UIButton clear = new UIButton("Clear", "trash", UIButton.Kind.GHOST).small();
        clear.addActionListener(e -> clearOrder());
        JPanel clearHolder = Ui.transparent(new BorderLayout());
        clearHolder.add(clear, BorderLayout.SOUTH);
        titleRow.add(clearHolder, BorderLayout.EAST);
        top.add(titleRow);
        top.add(typeToggle);
        JPanel details = Ui.transparent(new RowLayout(10));
        tableBox.setPreferredSize(new Dimension(130, 40));
        details.add(tableBox);
        details.add(customer, RowLayout.GROW);
        top.add(details);
        panel.add(top, BorderLayout.NORTH);

        linesHost.setOpaque(false);
        linesHost.add(new EmptyState("utensils", "No items yet", "Tap a dish on the left to add it."), "empty");
        linesHost.add(Ui.scroll(lines, Theme.WHITE), "lines");
        panel.add(linesHost, BorderLayout.CENTER);

        JPanel bottom = Ui.column(6);
        bottom.add(new DashedRule());
        bottom.add(summaryRow(rowLabel("Subtotal"), subtotal));
        bottom.add(serviceRow);
        bottom.add(vatRow);
        RoundedPanel totalBar = new RoundedPanel(new BorderLayout(), Theme.ORANGE).radius(14);
        totalBar.padding(10, 18, 10, 18);
        JPanel totalText = Ui.column(0);
        totalText.add(Ui.label("TOTAL", Theme.tracked(Theme.sansBold(13.5f), 0.14f), Theme.WHITE));
        totalText.add(itemCount);
        totalBar.add(totalText, BorderLayout.WEST);
        totalBar.add(total, BorderLayout.EAST);
        bottom.add(Ui.vgap(2));
        bottom.add(totalBar);
        JPanel buttons = Ui.transparent(new GridLayout(1, 2, 10, 0));
        buttons.setBorder(new EmptyBorder(6, 0, 0, 0));
        buttons.add(sendButton);
        buttons.add(billButton);
        bottom.add(buttons);
        panel.add(bottom, BorderLayout.SOUTH);

        typeToggle.setOnChange(i -> {
            if (!updatingForm) {
                draft.setType(i == 0 ? OrderType.DINE_IN : OrderType.TAKEAWAY);
                tableBox.setEnabled(i == 0);
                refreshOrder();
            }
        });
        tableBox.addActionListener(e -> {
            if (!updatingForm && tableBox.getSelectedIndex() >= 0) {
                draft.setTableNumber(tableBox.getSelectedIndex() + 1);
                refreshOrder();
            }
        });
        customer.getDocument().addDocumentListener(new DocumentListener() {
            private void changed() {
                if (updatingForm) {
                    return;
                }
                try {
                    draft.setCustomerName(customer.getText());
                    customer.setError(false);
                } catch (RestaurantException ex) {
                    customer.setError(true);
                }
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                changed();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                changed();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                changed();
            }
        });
        sendButton.addActionListener(e -> sendToKitchen());
        billButton.addActionListener(e -> reviewAndBill());
        return panel;
    }

    private static JLabel rowLabel() {
        return Ui.label("", Theme.sans(14f), Theme.SLATE);
    }

    private static JLabel rowLabel(String text) {
        return Ui.label(text, Theme.sans(14f), Theme.SLATE);
    }

    private static JLabel valueLabel() {
        JLabel l = Ui.label("", Theme.sansBold(14f), Theme.INK);
        l.setHorizontalAlignment(JLabel.RIGHT);
        return l;
    }

    private static JPanel summaryRow(JLabel name, JLabel value) {
        JPanel row = Ui.transparent(new BorderLayout());
        row.add(name, BorderLayout.WEST);
        row.add(value, BorderLayout.EAST);
        return row;
    }

    // ================================================================== actions

    private void newDraft() {
        draft = app.system().newDraftOrder();
        updatingForm = true;
        typeToggle.setSelectedIndex(0, false);
        tableBox.setEnabled(true);
        if (tableBox.getItemCount() > 0) {
            tableBox.setSelectedIndex(0);
        }
        customer.setText("");
        customer.setError(false);
        updatingForm = false;
        refreshOrder();
        rebuildGrid();
    }

    /** If the order numbers were reset (e.g. demo data restored), move the items to a fresh draft. */
    private void syncDraftNumber() {
        int next = app.system().getOrders().peekNextOrderNumber();
        if (draft.getOrderNumber() == next) {
            return;
        }
        Order old = draft;
        draft = app.system().newDraftOrder();
        draft.setType(old.getType());
        draft.setTableNumber(old.getTableNumber());
        draft.setCustomerName(old.getCustomerName());
        for (OrderItem line : old.getItems()) {
            MenuItem m = app.system().getMenu().findItem(line.getMenuItemId());
            if (m != null && m.isAvailable()) {
                draft.addItem(m, line.getQuantity());
            }
        }
    }

    private void addToOrder(MenuItem item) {
        try {
            draft.addItem(item, 1);
            refreshOrder();
            grid.repaint();
        } catch (RestaurantException ex) {
            app.toast(ex.getMessage(), Toast.Type.ERROR);
        }
    }

    private void changeQuantity(OrderItem line, int quantity) {
        try {
            draft.setQuantity(line.getMenuItemId(), quantity);
        } catch (RestaurantException ex) {
            app.toast(ex.getMessage(), Toast.Type.ERROR);
        }
        refreshOrder();
        grid.repaint();
    }

    private void removeLine(OrderItem line) {
        draft.removeItem(line.getMenuItemId());
        refreshOrder();
        grid.repaint();
    }

    private void clearOrder() {
        if (draft.isEmpty()) {
            return;
        }
        draft.clearItems();
        refreshOrder();
        grid.repaint();
        app.toast("Order cleared", Toast.Type.INFO);
    }

    private void sendToKitchen() {
        if (draft.isEmpty()) {
            app.toast("Add at least one item before sending the order", Toast.Type.ERROR);
            return;
        }
        try {
            Order placed = app.system().placeOrder(draft);
            app.toast("Order " + placed.getDisplayNumber() + " sent to the kitchen \u2014 position "
                    + app.system().getOrders().getQueueSize() + " in the queue", Toast.Type.SUCCESS);
            newDraft();
        } catch (RestaurantException ex) {
            app.toast(ex.getMessage(), Toast.Type.ERROR);
        }
    }

    private void reviewAndBill() {
        if (draft.isEmpty()) {
            app.toast("Add at least one item before billing", Toast.Type.ERROR);
            return;
        }
        steps.setCurrent(2);
        Order order = draft;
        Bill bill = app.checkout(order);
        if (bill != null) {
            steps.setCurrent(3);
            app.showReceipt(order);
            newDraft();
        } else {
            refreshOrder();
        }
    }

    // ================================================================== refresh

    @Override
    public void refresh() {
        Settings s = app.system().getSettings();
        updatingForm = true;
        int selected = tableBox.getSelectedIndex();
        tableBox.removeAllItems();
        for (int i = 1; i <= s.getTableCount(); i++) {
            tableBox.addItem("Table " + i);
        }
        int table = Math.min(Math.max(1, draft.getTableNumber()), s.getTableCount());
        tableBox.setSelectedIndex(selected >= 0 ? Math.min(table - 1, s.getTableCount() - 1) : 0);
        updatingForm = false;
        if (draft.isEditable() && draft.getTableNumber() > s.getTableCount()) {
            draft.setTableNumber(s.getTableCount());
        }
        syncDraftNumber();
        rebuildGrid();
        refreshOrder();
    }

    @Override
    public void dataChanged(ChangeType type) {
        if (type == ChangeType.MENU || type == ChangeType.SETTINGS || type == ChangeType.ORDERS) {
            if (isShowing()) {
                refresh();
            }
        }
    }

    private void refreshOrder() {
        orderTitle.setText("Order " + draft.getDisplayNumber());
        lines.removeAll();
        for (OrderItem line : draft.getItems()) {
            lines.add(new LineRow(line));
        }
        linesCards.show(linesHost, draft.isEmpty() ? "empty" : "lines");
        lines.revalidate();
        lines.repaint();

        Bill preview = app.system().previewBill(draft, null);
        subtotal.setText(Money.format(preview.getSubtotal()));
        serviceName.setText("Service charge " + preview.getServicePercent().stripTrailingZeros().toPlainString() + "%");
        service.setText("+" + Money.format(preview.getServiceCharge()));
        serviceRow.setVisible(preview.getServicePercent().signum() > 0);
        vatName.setText("VAT " + preview.getVatPercent().stripTrailingZeros().toPlainString() + "%");
        vat.setText("+" + Money.format(preview.getVat()));
        vatRow.setVisible(preview.getVatPercent().signum() > 0);
        total.setText(Money.format(preview.getTotal()));
        int qty = draft.getTotalQuantity();
        itemCount.setText(qty + (qty == 1 ? " item" : " items") + (draft.getType() == OrderType.DINE_IN
                ? "  \u00B7  Table " + draft.getTableNumber() : "  \u00B7  Takeaway"));
        sendButton.setEnabled(!draft.isEmpty());
        billButton.setEnabled(!draft.isEmpty());
        steps.setCurrent(draft.isEmpty() ? 0 : 1);
    }

    /** For automated screenshots / demos: adds an item by name. */
    public void demoAdd(String name, int quantity) {
        MenuItem m = app.system().getMenu().findByExactName(name).first();
        if (m != null) {
            draft.addItem(m, quantity);
            refreshOrder();
            grid.repaint();
        }
    }

    // ================================================================== inner components

    /** One dish card in the menu grid. */
    private final class MenuCard extends RoundedPanel {
        private static final long serialVersionUID = 1L;
        private final transient MenuItem item;

        MenuCard(MenuItem item) {
            super(null, Theme.WHITE);
            this.item = item;
            shadow(8).radius(14);
            setCursor(Cursor.getPredefinedCursor(item.isAvailable() ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            setToolTipText(item.isAvailable() ? "Click to add " + item.getName() : item.getName() + " is sold out");
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (item.isAvailable()) {
                        border(Theme.ORANGE);
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    border(null);
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    if (SwingUtilities.isLeftMouseButton(e)) {
                        if (item.isAvailable()) {
                            addToOrder(item);
                        } else {
                            app.toast(item.getName() + " is sold out right now", Toast.Type.ERROR);
                        }
                    }
                }
            });
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(200, 178);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.antialias(g2);
            Insets in = getInsets();
            int x = in.left + 16;
            int y = in.top + 14;
            int w = getWidth() - in.left - in.right - 32;
            int bottom = getHeight() - in.bottom - 14;
            boolean available = item.isAvailable();
            if (!available) {
                g2.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, 0.55f));
            }
            // category pill
            Category c = item.getCategory();
            String cat = c.getShortName().toUpperCase(Locale.ROOT);
            g2.setFont(Theme.eyebrow(9.5f));
            FontMetrics fm = g2.getFontMetrics();
            int pw = fm.stringWidth(cat) + 18;
            g2.setColor(Theme.categorySoft(c));
            g2.fill(new RoundRectangle2D.Float(x, y, pw, 22, 22, 22));
            g2.setColor(Theme.mix(Theme.category(c), Theme.INK, 0.25));
            g2.drawString(cat, x + 9, y + (22 - fm.getHeight()) / 2f + fm.getAscent());
            // quantity already in the order / sold out
            OrderItem line = draft.findLine(item.getId());
            if (!available) {
                pill(g2, "SOLD OUT", x + w, y, Theme.CLOUD, Theme.SLATE);
            } else if (line != null) {
                pill(g2, "\u00D7" + line.getQuantity() + " in order", x + w, y, Theme.AMBER, Theme.INK);
            }
            // name + description
            g2.setFont(Theme.sansBold(16f));
            fm = g2.getFontMetrics();
            g2.setColor(Theme.INK);
            g2.drawString(fit(item.getName(), fm, w), x, y + 42 + fm.getAscent() - 4);
            g2.setFont(Theme.sans(12.5f));
            fm = g2.getFontMetrics();
            g2.setColor(Theme.SLATE);
            int ty = y + 64 + fm.getAscent() - 4;
            for (String l : wrap(item.getDescription(), fm, w, 2)) {
                g2.drawString(l, x, ty);
                ty += fm.getHeight();
            }
            // price + add button
            g2.setFont(Theme.serif(20f));
            fm = g2.getFontMetrics();
            g2.setColor(available ? Theme.ORANGE : Theme.SLATE);
            g2.drawString(Money.format(item.getPrice()), x, bottom - 6);
            int d = 34;
            float bx = x + w - d;
            float by = bottom - d + 4;
            g2.setColor(available ? Theme.ORANGE : Theme.CLOUD);
            g2.fill(new Ellipse2D.Float(bx, by, d, d));
            Icons.paint(g2, "plus", bx + 8, by + 8, 18, available ? Theme.WHITE : Theme.MUTED, 2.6f);
            g2.dispose();
        }

        private void pill(Graphics2D g2, String text, int right, int y, Color bg, Color fg) {
            g2.setFont(Theme.sansBold(11.5f));
            FontMetrics fm = g2.getFontMetrics();
            int pw = fm.stringWidth(text) + 16;
            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Float(right - pw, y, pw, 22, 22, 22));
            g2.setColor(fg);
            g2.drawString(text, right - pw + 8, y + (22 - fm.getHeight()) / 2f + fm.getAscent());
        }
    }

    /** One line in the current order: name, unit price, stepper, line total, remove. */
    private final class LineRow extends JPanel {
        private static final long serialVersionUID = 1L;

        LineRow(OrderItem line) {
            super(new BorderLayout(10, 0));
            setOpaque(false);
            setBorder(new EmptyBorder(10, 0, 10, 0));
            JPanel text = Ui.column(1);
            text.add(Ui.label(line.getName(), Theme.sansBold(14.5f), Theme.INK));
            text.add(Ui.label(Money.format(line.getUnitPrice()) + " each", Theme.sans(12.5f), Theme.MUTED));
            add(text, BorderLayout.CENTER);
            JPanel right = Ui.transparent(new RowLayout(8));
            right.add(new QuantityStepper(line.getQuantity(), q -> changeQuantity(line, q),
                    msg -> app.toast(msg, Toast.Type.ERROR)));
            JLabel amount = Ui.label(Money.plain(line.getLineTotal()), Theme.sansBold(14.5f), Theme.INK);
            amount.setHorizontalAlignment(JLabel.RIGHT);
            amount.setPreferredSize(new Dimension(58, 22));
            right.add(amount);
            IconButton remove = new IconButton("x", 26, Theme.MUTED, Theme.ORANGE_SOFT, "Remove " + line.getName());
            remove.addActionListener(e -> removeLine(line));
            right.add(remove);
            add(right, BorderLayout.EAST);
        }

        @Override
        protected void paintComponent(Graphics g) {
            g.setColor(new Color(0xF0F1F3));
            g.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
        }
    }

    /** Dashed separator like the one on the slide's receipt. */
    static final class DashedRule extends JComponent {
        private static final long serialVersionUID = 1L;

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(10, 12);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(Theme.alpha(Theme.INK, 110));
            g2.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{5f, 4f}, 0f));
            g2.drawLine(0, getHeight() / 2, getWidth(), getHeight() / 2);
            g2.dispose();
        }
    }

    static String fit(String text, FontMetrics fm, int max) {
        if (fm.stringWidth(text) <= max) {
            return text;
        }
        String t = text;
        while (t.length() > 1 && fm.stringWidth(t + "\u2026") > max) {
            t = t.substring(0, t.length() - 1);
        }
        return t + "\u2026";
    }

    static List<String> wrap(String text, FontMetrics fm, int width, int maxLines) {
        List<String> result = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        String[] words = text.split(" ");
        for (int i = 0; i < words.length; i++) {
            String candidate = line.length() == 0 ? words[i] : line + " " + words[i];
            if (fm.stringWidth(candidate) > width && line.length() > 0) {
                result.add(line.toString());
                line = new StringBuilder(words[i]);
                if (result.size() == maxLines - 1) {
                    StringBuilder rest = new StringBuilder(line);
                    for (int j = i + 1; j < words.length; j++) {
                        rest.append(' ').append(words[j]);
                    }
                    result.add(fit(rest.toString(), fm, width));
                    return result;
                }
            } else {
                line = new StringBuilder(candidate);
            }
        }
        if (line.length() > 0) {
            result.add(line.toString());
        }
        return result;
    }
}
