package restaurant.ui.screens;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import restaurant.ui.AppContext;
import restaurant.ui.Icons;
import restaurant.ui.Theme;
import restaurant.ui.components.ColumnLayout;
import restaurant.ui.components.GridFlowLayout;
import restaurant.ui.components.IconCircle;
import restaurant.ui.components.RoundedPanel;
import restaurant.ui.components.ScreenHeader;
import restaurant.ui.components.ScrollablePanel;
import restaurant.ui.components.Ui;

/** The project, the team (from the Team slide), the data structures and OOP concepts used. */
public class AboutScreen extends Screen {

    private static final long serialVersionUID = 1L;

    private final JLabel hashMapLive = live();
    private final JLabel queueLive = live();
    private final JLabel searchLive = live();
    private final JLabel billLive = live();

    public AboutScreen(AppContext app) {
        super(app);
        add(new ScreenHeader("08  /  About & team", "About the project",
                "\u201C404 Not Found\u201D \u00B7 Group 4 \u00B7 Object-Oriented Programming [BIC1224]"), BorderLayout.NORTH);

        ScrollablePanel content = new ScrollablePanel(new ColumnLayout(12));
        content.add(hero());
        content.add(section("THE TEAM"));
        JPanel team = Ui.transparent(new GridFlowLayout(250, 8, 8));
        team.add(member("Ramisa Anjum Liana", "1702600449", "Team coordination and integration", "org", Theme.ORANGE,
                "Gather requirements, define the workflow", "Plan the overall class structure",
                "Combine modules and track progress"));
        team.add(member("Nusaiba Saeerah", "1702600458", "Menu management module", "utensils", Theme.AMBER,
                "Build MenuItem and MenuManager classes", "Add, edit, remove, and display items",
                "Test menu validation and prices"));
        team.add(member("Farhan Islam", "1702500388", "Order processing module", "clipboard", Theme.GREEN,
                "Build Order and OrderItem classes", "Add items and quantities to an order",
                "Handle validation and order summary"));
        team.add(member("Mohammad Miraz", "1702500382", "Billing, receipt, and quality checks", "bill", Theme.TEAL,
                "Build bill calculation and receipt output", "Test totals, discounts, invalid inputs",
                "Prepare user guide and documentation"));
        content.add(team);

        content.add(section("DATA STRUCTURES IN ACTION  \u00B7  LIVE FROM THE RUNNING PROGRAM"));
        JPanel ds = Ui.transparent(new GridFlowLayout(380, 8, 8, 2));
        ds.add(structure("Menu storage", "O(1) lookup", "database", Theme.ORANGE,
                "HashMap<Integer, MenuItem> finds a dish by ID instantly; an ArrayList keeps the display order.", hashMapLive));
        ds.add(structure("Order handling", "FIFO queue", "list", Theme.AMBER,
                "Each Order holds an ArrayList<OrderItem>; the kitchen uses a Queue<Order> so orders are cooked in sequence.", queueLive));
        ds.add(structure("Search & sort", "O(log n) search", "search", Theme.GREEN,
                "Hand-written generic merge sort, binary search (exact and prefix) and linear search with comparison counts.", searchLive));
        ds.add(structure("Bill calculation", "O(n) per order", "calculator", Theme.TEAL,
                "subtotal = \u03A3 price \u00D7 qty, then service charge, discount and VAT \u2014 all in BigDecimal.", billLive));
        content.add(ds);

        content.add(section("OBJECT-ORIENTED PRINCIPLES"));
        JPanel oop = Ui.transparent(new GridFlowLayout(250, 8, 8));
        oop.add(concept("Encapsulation", "lock", Theme.ORANGE, "Private fields; every setter of MenuItem, Order and Settings validates its input."));
        oop.add(concept("Inheritance", "layers", Theme.AMBER, "User \u2192 Manager, Staff  \u00B7  Discount \u2192 Percentage, Flat, None  \u00B7  Payment \u2192 Cash, Card, Mobile."));
        oop.add(concept("Polymorphism", "code", Theme.GREEN, "discount.apply(), payment.validate() and user.canManageMenu() behave differently per subclass."));
        oop.add(concept("Abstraction", "target", Theme.TEAL, "Abstract classes Discount, Payment and User; the GUI only knows the AppContext interface."));
        oop.add(concept("Exceptions", "alert", Theme.BERRY, "Custom hierarchy: InvalidInput, ItemNotFound, Payment, Authentication, AccessDenied."));
        oop.add(concept("Generics", "sort", Theme.ORANGE, "Algorithms.mergeSort<T>, binarySearch<T> and SearchResult<T> work for any type."));
        oop.add(concept("Enums with data", "tag", Theme.AMBER, "Category carries a display name and chart colour; MenuSort carries its Comparator."));
        oop.add(concept("Design patterns", "bolt", Theme.GREEN, "Facade (RestaurantSystem), Observer (DataListener), Template method, Null object."));
        content.add(oop);

        content.add(section("CLASS DIAGRAM"));
        RoundedPanel diagram = new RoundedPanel(new BorderLayout(), Theme.WHITE).shadow(10).padding(20, 16, 16, 16);
        diagram.add(new ClassDiagram(), BorderLayout.CENTER);
        content.add(diagram);
        add(Ui.scroll(content), BorderLayout.CENTER);
    }

    private static JLabel live() {
        JLabel l = Ui.label("", Theme.mono(12.5f), Theme.INK);
        l.setIcon(Icons.get("bolt", 14, Theme.ORANGE));
        l.setIconTextGap(6);
        return l;
    }

    private static JComponent section(String title) {
        JLabel l = Ui.label(title, Theme.eyebrow(11.5f), Theme.SLATE);
        l.setBorder(new EmptyBorder(12, 10, 0, 0));
        return l;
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
                double r = getHeight() * 0.78;
                double cx = getWidth() - r * 0.35;
                double cy = getHeight() * 0.5;
                g2.setColor(Theme.COCOA);
                g2.fill(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));
                g2.setColor(Theme.ORANGE);
                g2.setStroke(new BasicStroke((float) (r * 0.13)));
                g2.draw(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));
                g2.dispose();
            }
        };
        hero.shadow(10).padding(28, 32, 28, 32).radius(16);
        JPanel text = Ui.column(6);
        text.add(Ui.label("PROJECT  \u2022  OBJECT-ORIENTED PROGRAMMING", Theme.eyebrow(12f), Theme.AMBER));
        JLabel presents = new JLabel("<html><span style='color:#6D9EEB'>\u201C404 Not Found\u201D</span> represents</html>");
        presents.setFont(Theme.serif(24f));
        presents.setForeground(Theme.WHITE);
        text.add(presents);
        text.add(Ui.label("Restaurant Ordering & Billing System", Theme.serif(34f), Theme.WHITE));
        text.add(Ui.label("A simple, organized way to manage menu items, customer orders, and bills.", Theme.sans(16f), Theme.ON_DARK_MUTED));
        text.add(Ui.vgap(6));
        text.add(Ui.label("Course: Object-Oriented Programming [BIC1224]   \u00B7   Lecturer: Dr. Syed Akhter Hossain",
                Theme.sans(14.5f), Theme.WHITE));
        text.add(Ui.label("Group 4   \u00B7   Java SE, Swing GUI, no external libraries", Theme.sans(14.5f), Theme.ON_DARK_MUTED));
        hero.add(text, BorderLayout.WEST);
        return hero;
    }

    private static JComponent member(String name, String id, String role, String icon, Color color, String... duties) {
        RoundedPanel card = new RoundedPanel(new ColumnLayout(6), Theme.WHITE).shadow(10).padding(20, 20, 20, 20).radius(16);
        JPanel top = Ui.transparent(new BorderLayout(12, 0));
        top.add(IconCircle.icon(icon, 48, color, Theme.WHITE), BorderLayout.WEST);
        JPanel t = Ui.column(0);
        t.add(Ui.label(name, Theme.sansBold(16f), Theme.INK));
        t.add(Ui.label("ID: " + id, Theme.sans(13f), Theme.SLATE));
        top.add(t, BorderLayout.CENTER);
        card.add(top);
        card.add(Ui.vgap(2));
        card.add(Ui.label(role, Theme.sansBold(14f), Theme.mix(color, Theme.INK, 0.15)));
        for (String d : duties) {
            JPanel row = Ui.transparent(new BorderLayout(7, 0));
            JLabel tick = new JLabel(Icons.get("check", 13, color));
            tick.setVerticalAlignment(JLabel.TOP);
            tick.setBorder(new EmptyBorder(3, 0, 0, 0));
            row.add(tick, BorderLayout.WEST);
            row.add(Ui.wrap(d, Theme.sans(13f), Theme.SLATE), BorderLayout.CENTER);
            card.add(row);
        }
        return card;
    }

    private static JComponent structure(String title, String complexity, String icon, Color color, String text, JLabel live) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(16, 0), Theme.WHITE).shadow(10).padding(20, 20, 18, 20).radius(16);
        JPanel iconHolder = Ui.transparent(new BorderLayout());
        iconHolder.add(IconCircle.icon(icon, 50, color, Theme.WHITE), BorderLayout.NORTH);
        card.add(iconHolder, BorderLayout.WEST);
        JPanel body = Ui.column(6);
        JPanel head = Ui.transparent(new BorderLayout(10, 0));
        head.add(Ui.label(title, Theme.sansBold(17f), Theme.INK), BorderLayout.WEST);
        RoundedPanel pill = new RoundedPanel(new BorderLayout(), Theme.WHITE).radius(14).border(color);
        pill.padding(3, 12, 3, 12);
        pill.add(Ui.label(complexity, Theme.sansBold(12f), Theme.mix(color, Theme.INK, 0.2)));
        head.add(pill, BorderLayout.EAST);
        body.add(head);
        body.add(Ui.wrap(text, Theme.sans(13.5f), Theme.SLATE));
        body.add(live);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private static JComponent concept(String title, String icon, Color color, String text) {
        RoundedPanel card = new RoundedPanel(new ColumnLayout(8), Theme.WHITE).shadow(10).padding(18, 18, 18, 18).radius(16);
        JLabel t = Ui.label(title, Theme.sansBold(15.5f), Theme.INK);
        t.setIcon(Icons.get(icon, 18, color));
        t.setIconTextGap(9);
        card.add(t);
        card.add(Ui.wrap(text, Theme.sans(13f), Theme.SLATE));
        return card;
    }

    @Override
    public void refresh() {
        int items = app.system().getMenu().size();
        int queue = app.system().getOrders().getQueueSize();
        int orders = app.system().getOrders().getAllOrders().size();
        hashMapLive.setText("Now: " + items + " items in the HashMap");
        queueLive.setText("Now: " + queue + " orders in the queue, " + orders + " in history");
        int steps = (int) Math.ceil(Math.log(items + 1) / Math.log(2));
        searchLive.setText("Binary search: \u2264 " + steps + " comparisons for " + items + " items");
        billLive.setText("Service " + app.system().getSettings().getServicePercent().toPlainString() + "%  \u00B7  VAT "
                + app.system().getSettings().getVatPercent().toPlainString() + "%");
    }
}
