package restaurant.ui.charts;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;

import restaurant.ui.Theme;

/**
 * Donut chart with a legend that always shows name, share and value (so colour is never the
 * only way to tell categories apart). Segments are separated by small gaps; hover to focus one.
 */
public class DonutChart extends JComponent {

    private static final long serialVersionUID = 1L;
    private static final int DIAMETER = 156;
    private static final int THICKNESS = 24;
    private static final int LEGEND_ROW = 26;

    /** One slice. */
    public static final class Slice {
        final String label;
        final double value;
        final Color color;
        final String valueLabel;

        public Slice(String label, double value, Color color, String valueLabel) {
            this.label = label;
            this.value = value;
            this.color = color;
            this.valueLabel = valueLabel;
        }
    }

    private final List<Slice> slices = new ArrayList<>();
    private String centerValue = "";
    private String centerLabel = "";
    private int hover = -1;

    public DonutChart() {
        MouseAdapter m = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int h = hitTest(e.getX(), e.getY());
                if (h != hover) {
                    hover = h;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = -1;
                repaint();
            }
        };
        addMouseListener(m);
        addMouseMotionListener(m);
    }

    public void setData(List<Slice> data, String centerValue, String centerLabel) {
        slices.clear();
        slices.addAll(data);
        this.centerValue = centerValue;
        this.centerLabel = centerLabel;
        repaint();
    }

    private double total() {
        double t = 0;
        for (Slice s : slices) {
            t += s.value;
        }
        return t;
    }

    private int legendX() {
        return DIAMETER + 34;
    }

    private int legendTop() {
        return Math.max(0, (getHeight() - slices.size() * LEGEND_ROW) / 2);
    }

    private int hitTest(int x, int y) {
        if (x >= legendX()) {
            int i = (y - legendTop()) / LEGEND_ROW;
            return y >= legendTop() && i < slices.size() ? i : -1;
        }
        double cx = DIAMETER / 2.0 + 4;
        double cy = getHeight() / 2.0;
        double dx = x - cx;
        double dy = y - cy;
        double dist = Math.sqrt(dx * dx + dy * dy);
        if (dist < DIAMETER / 2.0 - THICKNESS - 4 || dist > DIAMETER / 2.0 + 6) {
            return -1;
        }
        double angle = Math.toDegrees(Math.atan2(-dy, dx));
        double fromTop = (90 - angle + 360) % 360; // clockwise from 12 o'clock
        double total = total();
        double acc = 0;
        for (int i = 0; i < slices.size(); i++) {
            acc += 360 * slices.get(i).value / total;
            if (fromTop <= acc) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(DIAMETER + 300, Math.max(DIAMETER + 20, slices.size() * LEGEND_ROW + 10));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        double total = total();
        int cx = DIAMETER / 2 + 4;
        int cy = getHeight() / 2;
        double r = (DIAMETER - THICKNESS) / 2.0;
        if (total <= 0) {
            g2.setColor(new Color(0xEEF0F2));
            g2.setStroke(new BasicStroke(THICKNESS));
            g2.draw(new Arc2D.Double(cx - r, cy - r, 2 * r, 2 * r, 0, 360, Arc2D.OPEN));
        } else {
            double start = 90;
            for (int i = 0; i < slices.size(); i++) {
                Slice s = slices.get(i);
                double extent = 360 * s.value / total;
                if (extent <= 0) {
                    continue;
                }
                double gap = Math.min(1.6, extent / 3);
                boolean focus = i == hover;
                boolean dim = hover >= 0 && !focus;
                g2.setColor(dim ? Theme.mix(s.color, Theme.WHITE, 0.55) : s.color);
                g2.setStroke(new BasicStroke(focus ? THICKNESS + 6 : THICKNESS, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));
                g2.draw(new Arc2D.Double(cx - r, cy - r, 2 * r, 2 * r, start - gap / 2, -(extent - gap), Arc2D.OPEN));
                start -= extent;
            }
        }
        // centre text
        String value = hover >= 0 ? slices.get(hover).valueLabel : centerValue;
        String label = hover >= 0 ? slices.get(hover).label : centerLabel;
        g2.setFont(Theme.serif(19f));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Theme.INK);
        g2.drawString(value, cx - fm.stringWidth(value) / 2f, cy + 2);
        g2.setFont(Theme.sans(11.5f));
        fm = g2.getFontMetrics();
        g2.setColor(Theme.SLATE);
        String shortLabel = label.length() > 16 ? label.substring(0, 15) + "\u2026" : label;
        g2.drawString(shortLabel, cx - fm.stringWidth(shortLabel) / 2f, cy + 19);

        // legend: swatch, name, share, value (text in ink, not series colour)
        int lx = legendX();
        int y = legendTop();
        int right = getWidth() - 4;
        for (int i = 0; i < slices.size(); i++) {
            Slice s = slices.get(i);
            if (i == hover) {
                g2.setColor(new Color(0xFAF7F6));
                g2.fill(new RoundRectangle2D.Float(lx - 8, y, right - lx + 10, LEGEND_ROW - 2, 10, 10));
            }
            g2.setColor(s.color);
            g2.fill(new RoundRectangle2D.Float(lx, y + 8, 10, 10, 4, 4));
            g2.setFont(Theme.sans(13f));
            fm = g2.getFontMetrics();
            g2.setColor(Theme.INK);
            g2.drawString(s.label, lx + 18, y + 17);
            String share = total <= 0 ? "0%" : Math.round(100 * s.value / total) + "%";
            g2.setFont(Theme.sansBold(13f));
            fm = g2.getFontMetrics();
            g2.drawString(share, right - fm.stringWidth(share), y + 17);
            g2.setFont(Theme.sans(12.5f));
            FontMetrics vfm = g2.getFontMetrics();
            g2.setColor(Theme.SLATE);
            g2.drawString(s.valueLabel, right - 46 - vfm.stringWidth(s.valueLabel), y + 17);
            y += LEGEND_ROW;
        }
        g2.dispose();
    }
}
