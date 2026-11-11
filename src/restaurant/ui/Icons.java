package restaurant.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.Icon;

/**
 * A small vector icon set drawn with Java2D on a 24 x 24 grid, so icons are crisp at any size
 * and the program needs no image files. Line icons use rounded 2px strokes.
 */
public final class Icons {

    private static final Map<String, Shape[]> STROKES = new HashMap<>();
    private static final Map<String, Shape[]> FILLS = new HashMap<>();
    private static final Pattern TOKEN = Pattern.compile("[MLHVCQZ]|-?\\d*\\.?\\d+");

    private Icons() {
    }

    public static Icon get(String name, int size, Color color) {
        return new VectorIcon(name, size, color, 2f);
    }

    public static Icon get(String name, int size, Color color, float stroke) {
        return new VectorIcon(name, size, color, stroke);
    }

    public static void paint(Graphics2D g, String name, double x, double y, double size, Color color) {
        paint(g, name, x, y, size, color, 2f);
    }

    public static void paint(Graphics2D g, String name, double x, double y, double size, Color color, float stroke) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        AffineTransform at = new AffineTransform();
        at.translate(x, y);
        at.scale(size / 24.0, size / 24.0);
        g2.transform(at);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Shape[] strokes = STROKES.get(name);
        if (strokes != null) {
            for (Shape s : strokes) {
                g2.draw(s);
            }
        }
        Shape[] fills = FILLS.get(name);
        if (fills != null) {
            for (Shape s : fills) {
                g2.fill(s);
            }
        }
        g2.dispose();
    }

    /** The app logo: white fork and knife in an orange circle (as on the slides). */
    public static BufferedImage logo(int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        Theme.antialias(g);
        g.setColor(Theme.ORANGE);
        g.fill(new Ellipse2D.Double(0, 0, size, size));
        double inner = size * 0.6;
        paint(g, "utensils", (size - inner) / 2, (size - inner) / 2, inner, Color.WHITE, 2.6f);
        g.dispose();
        return img;
    }

    /** Swing Icon wrapper. */
    public static final class VectorIcon implements Icon {
        private final String name;
        private final int size;
        private final Color color;
        private final float stroke;

        public VectorIcon(String name, int size, Color color, float stroke) {
            this.name = name;
            this.size = size;
            this.color = color;
            this.stroke = stroke;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            paint((Graphics2D) g, name, x, y, size, color, stroke);
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }

    // ================================================================ geometry helpers

    private static Shape p(String d) {
        Path2D.Double path = new Path2D.Double();
        List<String> tokens = new ArrayList<>();
        Matcher m = TOKEN.matcher(d);
        while (m.find()) {
            tokens.add(m.group());
        }
        char cmd = 'M';
        double cx = 0;
        double cy = 0;
        int i = 0;
        while (i < tokens.size()) {
            String t = tokens.get(i);
            if (Character.isLetter(t.charAt(0))) {
                cmd = t.charAt(0);
                i++;
                if (cmd == 'Z') {
                    path.closePath();
                }
                continue;
            }
            switch (cmd) {
                case 'M':
                    cx = num(tokens, i++);
                    cy = num(tokens, i++);
                    path.moveTo(cx, cy);
                    cmd = 'L';
                    break;
                case 'L':
                    cx = num(tokens, i++);
                    cy = num(tokens, i++);
                    path.lineTo(cx, cy);
                    break;
                case 'H':
                    cx = num(tokens, i++);
                    path.lineTo(cx, cy);
                    break;
                case 'V':
                    cy = num(tokens, i++);
                    path.lineTo(cx, cy);
                    break;
                case 'C': {
                    double x1 = num(tokens, i++);
                    double y1 = num(tokens, i++);
                    double x2 = num(tokens, i++);
                    double y2 = num(tokens, i++);
                    cx = num(tokens, i++);
                    cy = num(tokens, i++);
                    path.curveTo(x1, y1, x2, y2, cx, cy);
                    break;
                }
                case 'Q': {
                    double x1 = num(tokens, i++);
                    double y1 = num(tokens, i++);
                    cx = num(tokens, i++);
                    cy = num(tokens, i++);
                    path.quadTo(x1, y1, cx, cy);
                    break;
                }
                default:
                    i++;
            }
        }
        return path;
    }

    private static double num(List<String> tokens, int i) {
        return Double.parseDouble(tokens.get(i));
    }

    private static Shape c(double cx, double cy, double r) {
        return new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r);
    }

    private static Shape e(double x, double y, double w, double h) {
        return new Ellipse2D.Double(x, y, w, h);
    }

    private static Shape r(double x, double y, double w, double h, double radius) {
        return new RoundRectangle2D.Double(x, y, w, h, radius * 2, radius * 2);
    }

    private static Shape l(double x1, double y1, double x2, double y2) {
        return new Line2D.Double(x1, y1, x2, y2);
    }

    private static void s(String name, Shape... shapes) {
        STROKES.put(name, shapes);
    }

    private static void f(String name, Shape... shapes) {
        FILLS.put(name, shapes);
    }

    private static Shape gear() {
        Path2D.Double path = new Path2D.Double();
        boolean first = true;
        for (int k = 0; k < 8; k++) {
            double[] angles = {k * 45 - 13, k * 45 - 7, k * 45 + 7, k * 45 + 13};
            double[] radii = {7.4, 10, 10, 7.4};
            for (int j = 0; j < 4; j++) {
                double a = Math.toRadians(angles[j]);
                double x = 12 + radii[j] * Math.cos(a);
                double y = 12 + radii[j] * Math.sin(a);
                if (first) {
                    path.moveTo(x, y);
                    first = false;
                } else {
                    path.lineTo(x, y);
                }
            }
        }
        path.closePath();
        return path;
    }

    // ================================================================ the icon set

    static {
        s("grid", r(3, 3, 7.5, 7.5, 2), r(13.5, 3, 7.5, 7.5, 2), r(3, 13.5, 7.5, 7.5, 2), r(13.5, 13.5, 7.5, 7.5, 2));
        s("cart", p("M2.5 3.5 H5.2 L7.6 15 H18.2 L20.6 7.2 H6.1"));
        f("cart", c(9.2, 19.6, 1.6), c(17, 19.6, 1.6));
        s("flame", p("M12 2.8 C12.6 6.2 16.8 8.6 16.8 13.6 C16.8 17.9 14.6 21 12 21 C9.4 21 7.2 18.9 7.2 15.6 "
                + "C7.2 13.2 8.4 11.6 9.6 10.6 C9.7 12.4 10.4 13.6 11.6 14 C11 10.6 11.4 6 12 2.8 Z"));
        s("receipt", p("M5.5 2.8 H18.5 V21.2 L16.3 19.8 L14.1 21.2 L12 19.8 L9.9 21.2 L7.7 19.8 L5.5 21.2 Z"),
                l(9, 8, 15, 8), l(9, 12, 15, 12), l(9, 16, 12.5, 16));
        s("book", p("M4.5 5 C4.5 3.9 5.4 3 6.5 3 H19.5 V17.5 H6.5 C5.4 17.5 4.5 18.4 4.5 19.5 C4.5 20.6 5.4 21.5 6.5 21.5 H19.5 V17.5"),
                l(4.5, 5, 4.5, 19.5), l(9, 7.5, 15, 7.5), l(9, 11, 13.5, 11));
        s("flask", l(9, 3, 15, 3), p("M10 3 V9.2 L4.6 18.4 C3.9 19.7 4.8 21.2 6.3 21.2 H17.7 C19.2 21.2 20.1 19.7 19.4 18.4 L14 9.2 V3"),
                l(7.2, 15, 16.8, 15));
        s("users", c(9, 7.5, 3.5), p("M2.5 20.5 C2.5 16.6 5.4 14 9 14 C12.6 14 15.5 16.6 15.5 20.5"),
                p("M15.5 4.3 C17.1 4.7 18.3 6 18.3 7.6 C18.3 9.2 17.1 10.6 15.5 11"), p("M17.5 14.3 C19.9 15 21.5 17.3 21.5 20.5"));
        s("gear", gear(), c(12, 12, 3));
        s("logout", p("M9.5 21 H5.5 C4.4 21 3.5 20.1 3.5 19 V5 C3.5 3.9 4.4 3 5.5 3 H9.5"),
                p("M16 16.5 L20.5 12 L16 7.5"), l(20.5, 12, 9.5, 12));
        s("search", c(10.8, 10.8, 6.8), l(15.8, 15.8, 20.8, 20.8));
        s("plus", l(12, 5, 12, 19), l(5, 12, 19, 12));
        s("minus", l(5, 12, 19, 12));
        s("x", l(6.5, 6.5, 17.5, 17.5), l(17.5, 6.5, 6.5, 17.5));
        s("trash", l(3.5, 6.5, 20.5, 6.5), p("M8.5 6.5 V4.5 C8.5 3.7 9.2 3 10 3 H14 C14.8 3 15.5 3.7 15.5 4.5 V6.5"),
                p("M5.8 6.5 L6.7 19.4 C6.8 20.4 7.6 21 8.5 21 H15.5 C16.4 21 17.2 20.4 17.3 19.4 L18.2 6.5"),
                l(10, 10.5, 10, 17), l(14, 10.5, 14, 17));
        s("edit", p("M15.8 4.2 C16.6 3.4 17.9 3.4 18.7 4.2 L19.8 5.3 C20.6 6.1 20.6 7.4 19.8 8.2 L8.5 19.5 L3.8 20.2 L4.5 15.5 Z"),
                l(14, 6, 18, 10));
        s("check", p("M4.5 12.5 L9.5 17.5 L19.5 6.5"));
        s("check-circle", c(12, 12, 9.2), p("M8 12.4 L10.8 15.2 L16.2 9.4"));
        s("x-circle", c(12, 12, 9.2), l(9, 9, 15, 15), l(15, 9, 9, 15));
        s("utensils", l(5.5, 3, 5.5, 8), l(8.25, 3, 8.25, 8), l(11, 3, 11, 8),
                p("M5.5 8 C5.5 10.2 6.7 11.5 8.25 11.5 C9.8 11.5 11 10.2 11 8"), l(8.25, 11.5, 8.25, 21),
                p("M17.5 21 V3 C15.6 3.8 14.5 6.8 14.5 10.5 V13.5 H17.5"));
        s("user", c(12, 8, 4), p("M4.5 21 C4.5 17 7.9 14.3 12 14.3 C16.1 14.3 19.5 17 19.5 21"));
        s("bag", p("M5.5 7.5 H18.5 L19.5 21 H4.5 Z"), p("M8.8 10.5 V6.5 C8.8 4.7 10.2 3.3 12 3.3 C13.8 3.3 15.2 4.7 15.2 6.5 V10.5"));
        s("cash", r(2.5, 6, 19, 12, 2), c(12, 12, 2.8));
        f("cash", c(6.3, 12, 1.1), c(17.7, 12, 1.1));
        s("card", r(2.5, 5, 19, 14, 2.5), l(2.5, 10, 21.5, 10), l(6.5, 15, 10.5, 15));
        s("phone", r(6.5, 2.5, 11, 19, 2.5), l(10.5, 18, 13.5, 18));
        s("printer", p("M6.5 9 V3.5 H17.5 V9"),
                p("M6.5 17.5 H4.5 C3.4 17.5 2.5 16.6 2.5 15.5 V11 C2.5 9.9 3.4 9 4.5 9 H19.5 C20.6 9 21.5 9.9 21.5 11 V15.5 C21.5 16.6 20.6 17.5 19.5 17.5 H17.5"),
                r(6.5, 14, 11, 7, 1));
        s("download", l(12, 3.5, 12, 15), p("M7 10 L12 15 L17 10"), p("M4 16.5 V19 C4 20.1 4.9 21 6 21 H18 C19.1 21 20 20.1 20 19 V16.5"));
        s("arrow-right", l(4.5, 12, 19.5, 12), p("M13.5 6 L19.5 12 L13.5 18"));
        s("chevron-right", p("M9 5.5 L15.5 12 L9 18.5"));
        s("chevron-left", p("M15 5.5 L8.5 12 L15 18.5"));
        s("chevron-down", p("M5.5 9 L12 15.5 L18.5 9"));
        s("clock", c(12, 12, 9.2), p("M12 7 V12 L15.5 14"));
        s("trend-up", p("M3 17 L9 11 L13 15 L21 7"), p("M15 7 H21 V13"));
        s("trend-down", p("M3 7 L9 13 L13 9 L21 17"), p("M15 17 H21 V11"));
        s("tag", p("M12.2 3 H4.5 C3.7 3 3 3.7 3 4.5 V12.2 L11.8 21 C12.4 21.6 13.3 21.6 13.9 21 L21 13.9 C21.6 13.3 21.6 12.4 21 11.8 Z"));
        f("tag", c(7.8, 7.8, 1.5));
        f("play", p("M7 4.5 L19 12 L7 19.5 Z"));
        s("info", c(12, 12, 9.2), l(12, 11, 12, 16.5));
        f("info", c(12, 7.7, 1.2));
        s("lock", r(4.5, 10.5, 15, 10.5, 2.5), p("M8 10.5 V7.5 C8 5.3 9.8 3.5 12 3.5 C14.2 3.5 16 5.3 16 7.5 V10.5"));
        s("database", e(4.5, 2.8, 15, 5.4), p("M4.5 5.5 V18.5 C4.5 20 7.9 21.2 12 21.2 C16.1 21.2 19.5 20 19.5 18.5 V5.5"),
                p("M4.5 12 C4.5 13.5 7.9 14.7 12 14.7 C16.1 14.7 19.5 13.5 19.5 12"));
        s("list", l(10, 6, 20.5, 6), l(10, 12, 20.5, 12), l(10, 18, 20.5, 18));
        f("list", c(5, 6, 1.5), c(5, 12, 1.5), c(5, 18, 1.5));
        s("calculator", r(5, 2.5, 14, 19, 2.5), r(8, 5.5, 8, 4, 1));
        f("calculator", c(8.8, 13.5, 1.1), c(12, 13.5, 1.1), c(15.2, 13.5, 1.1), c(8.8, 17.5, 1.1), c(12, 17.5, 1.1), c(15.2, 17.5, 1.1));
        s("sort", l(7, 4, 7, 20), p("M3.5 16.5 L7 20 L10.5 16.5"), l(17, 20, 17, 4), p("M13.5 7.5 L17 4 L20.5 7.5"));
        s("eye", p("M2 12 C4.5 7 8 5 12 5 C16 5 19.5 7 22 12 C19.5 17 16 19 12 19 C8 19 4.5 17 2 12 Z"), c(12, 12, 3));
        s("target", c(12, 12, 9.2), c(12, 12, 5.5));
        f("target", c(12, 12, 1.8));
        s("code", p("M8 7 L3 12 L8 17"), p("M16 7 L21 12 L16 17"));
        s("layers", p("M12 3 L21 7.8 L12 12.6 L3 7.8 Z"), p("M3 12.2 L12 17 L21 12.2"), p("M3 16.6 L12 21.4 L21 16.6"));
        s("save", p("M5 3 H16 L21 8 V19 C21 20.1 20.1 21 19 21 H5 C3.9 21 3 20.1 3 19 V5 C3 3.9 3.9 3 5 3 Z"),
                p("M7.5 3 V7.5 H14.5"), r(7, 13, 10, 8, 1));
        s("percent", c(7, 7, 2.6), c(17, 17, 2.6), l(19, 5, 5, 19));
        s("hash", l(4.5, 9, 19.5, 9), l(4.5, 15, 19.5, 15), l(10, 3.5, 8.5, 20.5), l(15.5, 3.5, 14, 20.5));
        s("alert", p("M10.3 4 C11 2.7 13 2.7 13.7 4 L21.3 18 C22 19.3 21 21 19.5 21 H4.5 C3 21 2 19.3 2.7 18 Z"), l(12, 9, 12, 13.5));
        f("alert", c(12, 17, 1.2));
        s("bolt", p("M13 2.5 L4.5 13.5 H11.5 L10.5 21.5 L19.5 10.5 H12.5 Z"));
        s("org", r(9, 2.5, 6, 5, 1.2), r(2.5, 16.5, 6, 5, 1.2), r(9, 16.5, 6, 5, 1.2), r(15.5, 16.5, 6, 5, 1.2),
                l(12, 7.5, 12, 16.5), p("M5.5 16.5 V12 H18.5 V16.5"));
        s("clipboard", r(5, 4, 14, 17.5, 2), r(8.5, 2.5, 7, 3.5, 1), l(9, 11, 15, 11), l(9, 15, 13, 15));
        s("bill", p("M14 2.5 H6.5 C5.4 2.5 4.5 3.4 4.5 4.5 V19.5 C4.5 20.6 5.4 21.5 6.5 21.5 H17.5 C18.6 21.5 19.5 20.6 19.5 19.5 V8 Z"),
                p("M14 2.5 V8 H19.5"), l(12, 10.2, 12, 19.2),
                p("M14.5 12.2 C14 11.5 13.1 11.2 12 11.2 C10.6 11.2 9.6 11.9 9.6 12.9 C9.6 15 14.5 14 14.5 16.3 C14.5 17.3 13.4 18.1 12 18.1 C10.8 18.1 9.8 17.6 9.4 16.8"));
        s("calendar", r(3.5, 5, 17, 16, 2.5), l(3.5, 10, 20.5, 10), l(8, 3, 8, 7), l(16, 3, 16, 7));
        s("chart", l(3.5, 20.5, 20.5, 20.5), r(5.5, 12, 3, 6.5, 0.6), r(10.5, 6.5, 3, 12, 0.6), r(15.5, 9.5, 3, 9, 0.6));
    }
}
