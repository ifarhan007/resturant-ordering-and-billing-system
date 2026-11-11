package restaurant.ui.screens;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

import restaurant.model.Order;
import restaurant.model.OrderItem;
import restaurant.model.OrderType;
import restaurant.ui.AppContext;
import restaurant.ui.Icons;
import restaurant.ui.Theme;
import restaurant.ui.components.Badge;
import restaurant.ui.components.ColumnLayout;
import restaurant.ui.components.EmptyState;
import restaurant.ui.components.GridFlowLayout;
import restaurant.ui.components.RoundedPanel;
import restaurant.ui.components.RowLayout;
import restaurant.ui.components.ScreenHeader;
import restaurant.ui.components.ScrollablePanel;
import restaurant.ui.components.Toast;
import restaurant.ui.components.UIButton;
import restaurant.ui.components.Ui;
import restaurant.util.Money;

/**
 * The kitchen queue - a live view of the {@code Queue<Order>}. Orders are shown head first and
 * only the head can be served (first in, first out).
 */
public class KitchenScreen extends Screen {

    private static final long serialVersionUID = 1L;
    private static final int MAX_LINES = 5;

    private final ScreenHeader header = new ScreenHeader("03  /  Kitchen queue", "Kitchen queue",
            "First in, first out: orders are cooked in exactly the order they were placed.");
    private final UIButton serveNext = new UIButton("Serve next order", "check", UIButton.Kind.PRIMARY);
    private final JPanel tickets = Ui.transparent(new GridFlowLayout(270, 4, 4));
    private final JPanel servedList = Ui.column(0);
    private final EmptyState empty = new EmptyState("flame", "The kitchen queue is empty",
            "New orders appear here in the order they are placed.");
    private final JLabel queueInfo = Ui.label("", Theme.sansBold(13f), Theme.INK);

    public KitchenScreen(AppContext app) {
        super(app);
        RoundedPanel pill = new RoundedPanel(new BorderLayout(), Theme.ORANGE_SOFT).radius(10);
        pill.padding(9, 14, 9, 14);
        queueInfo.setIcon(Icons.get("list", 16, Theme.ORANGE));
        queueInfo.setIconTextGap(8);
        pill.add(queueInfo);
        header.getActions().add(pill);
        serveNext.addActionListener(e -> serve());
        header.getActions().add(serveNext);
        add(header, BorderLayout.NORTH);

        ScrollablePanel content = new ScrollablePanel(new ColumnLayout(14));
        JPanel flow = Ui.transparent(new BorderLayout());
        flow.setBorder(new EmptyBorder(0, 10, 0, 10));
        JLabel head = Ui.label("HEAD  \u2014  SERVED FIRST", Theme.eyebrow(11.5f), Theme.ORANGE);
        head.setIcon(Icons.get("arrow-right", 15, Theme.ORANGE));
        head.setHorizontalTextPosition(JLabel.LEFT);
        head.setIconTextGap(8);
        flow.add(head, BorderLayout.WEST);
        flow.add(Ui.label("TAIL  \u2014  NEW ORDERS JOIN HERE", Theme.eyebrow(11.5f), Theme.MUTED), BorderLayout.EAST);
        content.add(flow);
        content.add(tickets);
        JLabel servedTitle = Ui.label("RECENTLY SERVED", Theme.eyebrow(11.5f), Theme.SLATE);
        servedTitle.setBorder(new EmptyBorder(10, 10, 0, 0));
        content.add(servedTitle);
        RoundedPanel servedCard = new RoundedPanel(new BorderLayout(), Theme.WHITE).shadow(10).padding(6, 18, 6, 18);
        servedCard.add(servedList, BorderLayout.CENTER);
        content.add(servedCard);
        add(Ui.scroll(content), BorderLayout.CENTER);

        Timer clock = new Timer(20000, e -> {
            if (isShowing()) {
                refresh();
            }
        });
        clock.start();
    }

    private void serve() {
        Order served = app.system().serveNextOrder();
        if (served == null) {
            app.toast("The kitchen queue is empty", Toast.Type.INFO);
            return;
        }
        app.toast("Order " + served.getDisplayNumber() + " served to " + served.getTableLabel()
                + (served.isPaid() ? "" : " \u2014 waiting for the bill"), Toast.Type.SUCCESS);
    }

    @Override
    public void refresh() {
        List<Order> queue = app.system().getOrders().getQueueSnapshot();
        queueInfo.setText("Queue<Order>  \u00B7  " + queue.size() + (queue.size() == 1 ? " order" : " orders") + "  \u00B7  FIFO");
        serveNext.setEnabled(!queue.isEmpty());
        tickets.removeAll();
        if (queue.isEmpty()) {
            tickets.setLayout(new BorderLayout());
            tickets.add(empty, BorderLayout.CENTER);
        } else {
            tickets.setLayout(new GridFlowLayout(270, 4, 4));
            for (int i = 0; i < queue.size(); i++) {
                tickets.add(ticket(queue.get(i), i));
            }
        }
        tickets.revalidate();
        tickets.repaint();

        servedList.removeAll();
        List<Order> served = app.system().getOrders().getRecentlyServed(6);
        if (served.isEmpty()) {
            JLabel none = Ui.label("Nothing served yet today.", Theme.sans(14f), Theme.MUTED);
            none.setBorder(new EmptyBorder(14, 0, 14, 0));
            servedList.add(none);
        }
        for (int i = 0; i < served.size(); i++) {
            servedList.add(servedRow(served.get(i), i == served.size() - 1));
        }
        servedList.revalidate();
        servedList.repaint();
    }

    private static String ago(LocalDateTime t) {
        long m = Math.max(0, Duration.between(t, LocalDateTime.now()).toMinutes());
        if (m < 1) {
            return "just now";
        }
        if (m < 60) {
            return m + " min ago";
        }
        return (m / 60) + " h " + (m % 60) + " min ago";
    }

    private JComponent ticket(Order o, int position) {
        RoundedPanel card = new RoundedPanel(new ColumnLayout(9), Theme.WHITE).shadow(10).padding(18, 20, 18, 20).radius(16);
        if (position == 0) {
            card.border(Theme.ORANGE);
        }
        JPanel top = Ui.transparent(new BorderLayout());
        top.add(Ui.label(o.getDisplayNumber(), Theme.serif(23f), Theme.INK), BorderLayout.WEST);
        Badge pos = position == 0 ? new Badge("NEXT UP", Theme.WHITE, Theme.ORANGE)
                : new Badge(ordinal(position + 1) + " in line", Theme.SLATE, Theme.CLOUD);
        JPanel posHolder = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        posHolder.add(pos);
        top.add(posHolder, BorderLayout.EAST);
        card.add(top);
        JLabel meta = Ui.label(o.getTableLabel() + "   \u00B7   " + ago(o.getCreatedAt()), Theme.sans(13.5f), Theme.SLATE);
        meta.setIcon(Icons.get(o.getType() == OrderType.DINE_IN ? "utensils" : "bag", 15, Theme.SLATE));
        meta.setIconTextGap(7);
        card.add(meta);
        card.add(new Separators.Dashed());
        int shown = 0;
        for (OrderItem line : o.getItems()) {
            if (shown == MAX_LINES) {
                card.add(Ui.label("+ " + (o.getItems().size() - MAX_LINES) + " more", Theme.sans(13f), Theme.MUTED));
                break;
            }
            JLabel l = new JLabel("<html><b style='color:#E4572E'>" + line.getQuantity() + " \u00D7</b>&nbsp;&nbsp;"
                    + line.getName().replace("&", "&amp;") + "</html>");
            l.setFont(Theme.sans(14.5f));
            l.setForeground(Theme.INK);
            card.add(l);
            shown++;
        }
        if (!o.getNote().isEmpty()) {
            card.add(Ui.label("Note: " + o.getNote(), Theme.sans(13f), Theme.AMBER_TEXT));
        }
        JPanel bottom = Ui.transparent(new BorderLayout());
        bottom.setBorder(new EmptyBorder(6, 0, 0, 0));
        JPanel badgeHolder = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        badgeHolder.add(Badge.payment(o.getPaymentStatus()));
        bottom.add(badgeHolder, BorderLayout.WEST);
        bottom.add(Ui.label(Money.format(o.getAmountDue()), Theme.sansBold(15f), Theme.INK), BorderLayout.EAST);
        card.add(bottom);
        return card;
    }

    private static String ordinal(int n) {
        String suffix = (n % 100 >= 11 && n % 100 <= 13) ? "th" : n % 10 == 1 ? "st" : n % 10 == 2 ? "nd" : n % 10 == 3 ? "rd" : "th";
        return n + suffix;
    }

    private JComponent servedRow(Order o, boolean last) {
        JPanel row = new JPanel(new RowLayout(14)) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(java.awt.Graphics g) {
                if (!last) {
                    g.setColor(new Color(0xF0F1F3));
                    g.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
                }
            }
        };
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(12, 0, 12, 0));
        JPanel text = Ui.column(1);
        text.add(Ui.label(o.getDisplayNumber() + "  \u00B7  " + o.getTableLabel(), Theme.sansBold(14.5f), Theme.INK));
        text.add(Ui.label("Served " + ago(o.getServedAt()) + "  \u00B7  " + Ui.plural(o.getTotalQuantity(), "item"),
                Theme.sans(12.5f), Theme.SLATE));
        row.add(text, RowLayout.GROW);
        row.add(Badge.payment(o.getPaymentStatus()));
        JLabel total = Ui.label(Money.format(o.getAmountDue()), Theme.sansBold(14.5f), Theme.INK);
        total.setHorizontalAlignment(JLabel.RIGHT);
        total.setPreferredSize(new Dimension(86, 20));
        row.add(total);
        UIButton action;
        if (o.isPaid()) {
            action = new UIButton("Receipt", "receipt", UIButton.Kind.SECONDARY).small();
            action.addActionListener(e -> app.showReceipt(o));
        } else {
            action = new UIButton("Bill now", "cash", UIButton.Kind.PRIMARY).small();
            action.addActionListener(e -> {
                if (app.checkout(o) != null) {
                    app.showReceipt(o);
                }
            });
        }
        action.setPreferredSize(new Dimension(112, action.getPreferredSize().height));
        row.add(action);
        return row;
    }
}
