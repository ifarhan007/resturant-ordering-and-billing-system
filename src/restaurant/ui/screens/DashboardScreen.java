package restaurant.ui.screens;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import restaurant.model.Category;
import restaurant.model.Order;
import restaurant.service.SalesAnalytics;
import restaurant.ui.AppContext;
import restaurant.ui.Icons;
import restaurant.ui.Theme;
import restaurant.ui.charts.BarList;
import restaurant.ui.charts.ColumnChart;
import restaurant.ui.charts.DonutChart;
import restaurant.ui.components.Badge;
import restaurant.ui.components.ColumnLayout;
import restaurant.ui.components.GridFlowLayout;
import restaurant.ui.components.RoundedPanel;
import restaurant.ui.components.RowLayout;
import restaurant.ui.components.ScreenHeader;
import restaurant.ui.components.ScrollablePanel;
import restaurant.ui.components.StatCard;
import restaurant.ui.components.UIButton;
import restaurant.ui.components.Ui;
import restaurant.util.Money;

/** Today's numbers, the last 7 days of revenue, sales per category, top sellers and recent orders. */
public class DashboardScreen extends Screen {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter LONG_DATE = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.US);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("h:mm a", Locale.US);

    private final ScreenHeader header = new ScreenHeader("01  /  Dashboard", "Dashboard", "");
    private final StatCard revenue = new StatCard("Revenue today", "cash", Theme.ORANGE);
    private final StatCard ordersToday = new StatCard("Orders today", "receipt", Theme.AMBER);
    private final StatCard average = new StatCard("Average bill", "trend-up", Theme.GREEN);
    private final StatCard queue = new StatCard("In kitchen queue", "flame", Theme.TEAL);
    private final ColumnChart revenueChart = new ColumnChart();
    private final JLabel weekTotal = Ui.label("", Theme.serif(20f), Theme.INK);
    private final DonutChart donut = new DonutChart();
    private final BarList topSellers = new BarList();
    private final JPanel recent = Ui.column(0);
    private final JLabel heroLine = Ui.label("", Theme.sans(15.5f), Theme.ON_DARK_MUTED);

    public DashboardScreen(AppContext app) {
        super(app);
        UIButton newOrder = new UIButton("New order", "plus", UIButton.Kind.PRIMARY);
        newOrder.addActionListener(e -> app.navigate("pos"));
        header.getActions().add(newOrder);
        add(header, BorderLayout.NORTH);

        ScrollablePanel content = new ScrollablePanel(new ColumnLayout(12));
        content.add(hero());
        JPanel stats = Ui.transparent(new GridFlowLayout(230, 8, 8));
        stats.add(revenue);
        stats.add(ordersToday);
        stats.add(average);
        stats.add(queue);
        content.add(stats);

        JPanel charts = Ui.transparent(new GridFlowLayout(470, 8, 8, 2));
        charts.add(card("Revenue", "Paid bills \u00B7 last 7 days \u00B7 hover a day for details", revenueChart, weekTotal));
        charts.add(card("Sales by category", "Item sales before discounts \u00B7 last 7 days", donut, null));
        content.add(charts);

        JPanel lists = Ui.transparent(new GridFlowLayout(470, 8, 8, 2));
        lists.add(card("Top sellers", "Quantity sold \u00B7 last 7 days", topSellers, null));
        lists.add(card("Recent orders", "Click an order to open it", recent, null));
        content.add(lists);
        add(Ui.scroll(content), BorderLayout.CENTER);
    }

    private JComponent hero() {
        RoundedPanel hero = new RoundedPanel(new BorderLayout(), Theme.INK) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.antialias(g2);
                g2.clip(bodyShape());
                int h = getHeight();
                double r = h * 0.95;
                double cx = getWidth() - r * 0.55;
                double cy = h * 0.5;
                g2.setColor(Theme.COCOA);
                g2.fill(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));
                g2.setColor(Theme.ORANGE);
                g2.setStroke(new BasicStroke((float) (r * 0.14)));
                g2.draw(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));
                double icon = h * 0.42;
                Icons.paint(g2, "utensils", cx - r * 0.42 - icon / 2, cy - icon / 2, icon, Theme.WHITE, 2.4f);
                g2.dispose();
            }
        };
        hero.shadow(10).padding(26, 30, 26, 30).radius(16);
        JPanel text = Ui.column(6);
        text.add(Ui.label("TODAY AT THE DINING HALL", Theme.eyebrow(12f), Theme.AMBER));
        text.add(Ui.label("Order smarter. Bill faster.", Theme.serif(32f), Theme.WHITE));
        text.add(heroLine);
        JPanel buttons = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttons.setBorder(new EmptyBorder(12, 0, 0, 0));
        UIButton take = new UIButton("Take an order", "cart", UIButton.Kind.PRIMARY);
        take.addActionListener(e -> app.navigate("pos"));
        UIButton kitchen = new UIButton("Kitchen queue", "flame", UIButton.Kind.ON_DARK);
        kitchen.addActionListener(e -> app.navigate("kitchen"));
        buttons.add(take);
        buttons.add(Ui.hgap(10));
        buttons.add(kitchen);
        text.add(buttons);
        hero.add(text, BorderLayout.WEST);
        return hero;
    }

    private JComponent card(String title, String subtitle, JComponent body, JComponent headerRight) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 16), Theme.WHITE).shadow(10).padding(20, 22, 20, 22);
        JPanel head = Ui.transparent(new BorderLayout(10, 0));
        JPanel titles = Ui.column(2);
        titles.add(Ui.label(title, Theme.sansBold(17f), Theme.INK));
        titles.add(Ui.label(subtitle, Theme.sans(13f), Theme.SLATE));
        head.add(titles, BorderLayout.CENTER);
        if (headerRight != null) {
            head.add(headerRight, BorderLayout.EAST);
        }
        card.add(head, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    @Override
    public void refresh() {
        SalesAnalytics a = app.system().getAnalytics();
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);
        int hour = LocalTime.now().getHour();
        String greeting = hour < 12 ? "Good morning" : hour < 17 ? "Good afternoon" : "Good evening";
        String name = app.system().getCurrentUser() == null ? "" : ", " + app.system().getCurrentUser().getDisplayName();
        header.setTitle(greeting + name);
        header.setSubtitle(today.format(LONG_DATE) + "  \u2014  here is how " + app.system().getSettings().getRestaurantName() + " is doing today.");

        int inQueue = app.system().getOrders().getQueueSize();
        int unpaid = app.system().getOrders().getUnpaidCount();
        int available = app.system().getMenu().getAvailableCount();
        heroLine.setText(inQueue + (inQueue == 1 ? " order" : " orders") + " cooking  \u00B7  " + unpaid
                + (unpaid == 1 ? " order waiting" : " orders waiting") + " for the bill  \u00B7  " + available + " of "
                + app.system().getMenu().size() + " dishes available");

        BigDecimal revToday = a.revenueOn(today);
        BigDecimal revYesterday = a.revenueOn(yesterday);
        revenue.setValue(Money.format(revToday));
        setDelta(revenue, revToday, revYesterday);
        int placedToday = a.ordersPlacedOn(today);
        int placedYesterday = a.ordersPlacedOn(yesterday);
        ordersToday.setValue(String.valueOf(placedToday));
        setDelta(ordersToday, BigDecimal.valueOf(placedToday), BigDecimal.valueOf(placedYesterday));
        BigDecimal avgToday = a.averageOrderValue(today);
        average.setValue(Money.format(avgToday));
        setDelta(average, avgToday, a.averageOrderValue(yesterday));
        queue.setValue(String.valueOf(inQueue));
        Order head = app.system().getOrders().peekNext();
        if (head == null) {
            queue.setDelta("Kitchen is clear", null);
        } else {
            long mins = Math.max(0, Duration.between(head.getCreatedAt(), LocalDateTime.now()).toMinutes());
            queue.setDelta("Oldest waiting " + mins + " min", null);
        }

        // revenue chart
        Map<LocalDate, BigDecimal> byDay = a.revenueByDay(7);
        Map<LocalDate, Integer> countByDay = a.paidOrdersByDay(7);
        List<String> labels = new ArrayList<>();
        List<Double> values = new ArrayList<>();
        List<String> tips = new ArrayList<>();
        BigDecimal week = Money.ZERO;
        for (Map.Entry<LocalDate, BigDecimal> e : byDay.entrySet()) {
            LocalDate d = e.getKey();
            labels.add(d.equals(today) ? "Today" : d.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.US) + " " + d.getDayOfMonth());
            values.add(e.getValue().doubleValue());
            int n = countByDay.get(d);
            tips.add(d.format(DateTimeFormatter.ofPattern("EEE, d MMM", Locale.US)) + "\n" + Money.format(e.getValue())
                    + "  \u00B7  " + n + (n == 1 ? " bill" : " bills"));
            week = week.add(e.getValue());
        }
        revenueChart.setData(labels, values, tips, labels.size() - 1);
        weekTotal.setText(Money.compact(week));

        // donut
        Map<Category, BigDecimal> byCat = a.salesByCategory(7);
        List<DonutChart.Slice> slices = new ArrayList<>();
        BigDecimal catTotal = Money.ZERO;
        for (Map.Entry<Category, BigDecimal> e : byCat.entrySet()) {
            slices.add(new DonutChart.Slice(e.getKey().getShortName(), e.getValue().doubleValue(),
                    Theme.category(e.getKey()), Money.compact(e.getValue())));
            catTotal = catTotal.add(e.getValue());
        }
        donut.setData(slices, Money.compact(catTotal), "item sales");

        // top sellers
        List<BarList.Row> rows = new ArrayList<>();
        for (SalesAnalytics.ItemSales s : a.topItems(5, 7)) {
            rows.add(new BarList.Row(s.getName(), s.getCategory().getShortName() + "  \u00B7  " + Money.compact(s.getRevenue()),
                    s.getQuantity(), s.getQuantity() + " sold"));
        }
        topSellers.setRows(rows);

        // recent orders
        recent.removeAll();
        List<Order> latest = app.system().getOrders().getRecentOrders(5);
        if (latest.isEmpty()) {
            recent.add(Ui.label("No orders yet.", Theme.sans(14f), Theme.MUTED));
        }
        for (Order o : latest) {
            recent.add(recentRow(o));
        }
        recent.revalidate();
        recent.repaint();
    }

    private static void setDelta(StatCard card, BigDecimal today, BigDecimal yesterday) {
        if (yesterday.signum() == 0) {
            card.setDelta(today.signum() == 0 ? "No sales yet" : "No data for yesterday", null);
            return;
        }
        BigDecimal pct = today.subtract(yesterday).multiply(BigDecimal.valueOf(100)).divide(yesterday, 0, RoundingMode.HALF_UP);
        boolean up = pct.signum() >= 0;
        card.setDelta((up ? "+" : "") + pct.toPlainString() + "% vs yesterday", up);
    }

    private JComponent recentRow(Order o) {
        JPanel row = new JPanel(new RowLayout(12)) {
            private static final long serialVersionUID = 1L;
            private boolean hover;

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hover = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hover = false;
                        repaint();
                    }

                    @Override
                    public void mouseClicked(MouseEvent e) {
                        app.showOrder(o);
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.antialias(g2);
                if (hover) {
                    g2.setColor(new Color(0xFAF7F6));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                }
                g2.setColor(new Color(0xF0F1F3));
                g2.drawLine(8, getHeight() - 1, getWidth() - 8, getHeight() - 1);
                g2.dispose();
            }
        };
        row.setOpaque(false);
        row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        row.setBorder(new EmptyBorder(9, 8, 9, 8));
        JPanel text = Ui.column(1);
        text.add(Ui.label(o.getDisplayNumber() + "  \u00B7  " + o.getTableLabel(), Theme.sansBold(14.5f), Theme.INK));
        text.add(Ui.label(Ui.plural(o.getTotalQuantity(), "item") + "  \u00B7  " + o.getCreatedAt().format(TIME), Theme.sans(12.5f), Theme.SLATE));
        row.add(text, RowLayout.GROW);
        row.add(Badge.kitchen(o.getKitchenStatus()));
        row.add(Badge.payment(o.getPaymentStatus()));
        JLabel total = Ui.label(Money.format(o.getAmountDue()), Theme.sansBold(14.5f), Theme.INK);
        total.setHorizontalAlignment(JLabel.RIGHT);
        total.setPreferredSize(new java.awt.Dimension(82, 20));
        row.add(total);
        return row;
    }
}
