package restaurant.ui.screens;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JComponent;

import restaurant.ui.Theme;

/**
 * A simplified UML class diagram of the program, drawn with Java2D. Colours match the module
 * owners on the Team slide: orange = integration, amber = menu, green = orders, teal = billing.
 */
public class ClassDiagram extends JComponent {

    private static final long serialVersionUID = 1L;
    private static final double W = 1040;
    private static final double H = 470;

    /** A class box: x, y, width, title, stereotype, members, colour. */
    private static final class Box {
        final double x;
        final double y;
        final double w;
        final String title;
        final String stereotype;
        final String[] members;
        final Color color;

        Box(double x, double y, double w, String title, String stereotype, Color color, String... members) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.title = title;
            this.stereotype = stereotype;
            this.color = color;
            this.members = members;
        }

        double h() {
            return 44 + members.length * 17;
        }

        double cx() {
            return x + w / 2;
        }
    }

    private final Box gui = new Box(380, 6, 280, "MainFrame + 8 screens", "\u00ABSwing GUI\u00BB", Theme.INK,
            "implements AppContext", "DataListener (observer)");
    private final Box facade = new Box(360, 108, 320, "RestaurantSystem", "\u00ABfacade\u00BB", Theme.ORANGE,
            "login(), checkout(), placeOrder()", "saves + notifies listeners");
    private final Box store = new Box(790, 108, 230, "DataStore", null, Theme.ORANGE,
            "menu.csv, orders.csv", "settings.properties");
    private final Box menuMgr = new Box(10, 228, 190, "MenuManager", null, Theme.AMBER,
            "HashMap<Integer, MenuItem>", "ArrayList<MenuItem>");
    private final Box orderMgr = new Box(220, 228, 190, "OrderManager", null, Theme.GREEN,
            "Queue<Order>  (FIFO)", "HashMap<Integer, Order>");
    private final Box billing = new Box(430, 228, 180, "BillCalculator", null, Theme.TEAL,
            "preview(), generate()", "BigDecimal maths");
    private final Box analytics = new Box(630, 228, 190, "SalesAnalytics", null, Theme.TEAL,
            "revenueByDay(), topItems()", "merge sort ranking");
    private final Box auth = new Box(840, 228, 190, "AuthService", null, Theme.ORANGE,
            "HashMap<String, User>", "SHA-256 passwords");
    private final Box menuItem = new Box(10, 352, 190, "MenuItem", null, Theme.AMBER,
            "validated setters", "enum Category");
    private final Box order = new Box(220, 352, 190, "Order  \u2192  OrderItem", null, Theme.GREEN,
            "ArrayList<OrderItem>", "KitchenStatus, PaymentStatus");
    private final Box discount = new Box(430, 352, 180, "Discount", "\u00ABabstract\u00BB", Theme.TEAL,
            "Percentage \u00B7 Flat \u00B7 None");
    private final Box payment = new Box(630, 352, 190, "Payment", "\u00ABabstract\u00BB", Theme.TEAL,
            "Cash \u00B7 Card \u00B7 Mobile");
    private final Box user = new Box(840, 352, 190, "User", "\u00ABabstract\u00BB", Theme.ORANGE,
            "Manager \u00B7 Staff");

    private double scale() {
        return Math.max(0.55, Math.min(1.15, getWidth() / W));
    }

    @Override
    public Dimension getPreferredSize() {
        int w = getWidth() > 0 ? getWidth() : (int) W;
        double s = Math.max(0.55, Math.min(1.15, w / W));
        return new Dimension((int) (W * 0.55), (int) (H * s) + 4);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        double s = scale();
        g2.translate((getWidth() - W * s) / 2, 0);
        g2.scale(s, s);

        g2.setStroke(new BasicStroke(1.6f));
        g2.setColor(new Color(0xB9BDC4));
        link(g2, gui, facade);
        link(g2, facade, store);
        for (Box b : new Box[]{menuMgr, orderMgr, billing, analytics, auth}) {
            link(g2, facade, b);
        }
        link(g2, menuMgr, menuItem);
        link(g2, orderMgr, order);
        link(g2, billing, discount);
        link(g2, billing, payment);
        link(g2, auth, user);

        for (Box b : new Box[]{gui, facade, store, menuMgr, orderMgr, billing, analytics, auth, menuItem, order, discount, payment, user}) {
            draw(g2, b);
        }
        g2.dispose();
    }

    /** Orthogonal connector: bottom of a to top of b, or side by side when both are on one row. */
    private static void link(Graphics2D g2, Box a, Box b) {
        Path2D.Double p = new Path2D.Double();
        Path2D.Double arrow = new Path2D.Double();
        if (Math.abs(a.y - b.y) < 1) {
            double y = a.y + a.h() / 2;
            p.moveTo(a.x + a.w, y);
            p.lineTo(b.x, y);
            arrow.moveTo(b.x - 8, y - 5);
            arrow.lineTo(b.x, y);
            arrow.lineTo(b.x - 8, y + 5);
        } else {
            double x1 = a.cx();
            double y1 = a.y + a.h();
            double x2 = b.cx();
            double y2 = b.y;
            double mid = (y1 + y2) / 2;
            p.moveTo(x1, y1);
            p.lineTo(x1, mid);
            p.lineTo(x2, mid);
            p.lineTo(x2, y2);
            arrow.moveTo(x2 - 5, y2 - 8);
            arrow.lineTo(x2, y2);
            arrow.lineTo(x2 + 5, y2 - 8);
        }
        g2.draw(p);
        g2.draw(arrow);
    }

    private static void draw(Graphics2D g2, Box b) {
        double h = b.h();
        g2.setColor(new Color(23, 16, 14, 16));
        g2.fill(new RoundRectangle2D.Double(b.x, b.y + 3, b.w, h, 14, 14));
        boolean dark = b.color.equals(Theme.INK);
        g2.setColor(dark ? Theme.INK : Theme.mix(b.color, Theme.WHITE, 0.88));
        g2.fill(new RoundRectangle2D.Double(b.x, b.y, b.w, h, 14, 14));
        g2.setColor(dark ? Theme.INK : Theme.mix(b.color, Theme.WHITE, 0.35));
        g2.setStroke(new BasicStroke(1.3f));
        g2.draw(new RoundRectangle2D.Double(b.x, b.y, b.w, h, 14, 14));
        double y = b.y + 8;
        if (b.stereotype != null) {
            g2.setFont(Theme.sans(10.5f));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(dark ? Theme.ON_DARK_MUTED : Theme.SLATE);
            g2.drawString(b.stereotype, (float) (b.cx() - fm.stringWidth(b.stereotype) / 2.0), (float) (y + fm.getAscent() - 2));
            y += 12;
        } else {
            y += 5;
        }
        g2.setFont(Theme.sansBold(14f));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(dark ? Theme.WHITE : Theme.INK);
        g2.drawString(b.title, (float) (b.cx() - fm.stringWidth(b.title) / 2.0), (float) (y + fm.getAscent()));
        y += fm.getHeight() + 2;
        g2.setColor(dark ? new Color(0x55433D) : Theme.mix(b.color, Theme.WHITE, 0.55));
        g2.drawLine((int) b.x + 10, (int) y, (int) (b.x + b.w - 10), (int) y);
        y += 4;
        g2.setFont(Theme.mono(11f));
        fm = g2.getFontMetrics();
        g2.setColor(dark ? Theme.ON_DARK_MUTED : Theme.SLATE);
        for (String m : b.members) {
            g2.drawString(m, (float) (b.cx() - fm.stringWidth(m) / 2.0), (float) (y + fm.getAscent()));
            y += 17;
        }
    }
}
