package restaurant.ui.charts;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;

import restaurant.ui.Theme;
import restaurant.util.Money;

/**
 * Single-series column chart (revenue per day). One colour; the highlighted column (today) is
 * full orange, the rest a lighter tint. Hover any column for its exact values.
 */
public class ColumnChart extends JComponent {

    private static final long serialVersionUID = 1L;
    private static final int LEFT = 46;
    private static final int RIGHT = 8;
    private static final int TOP = 26;
    private static final int BOTTOM = 34;

    private final List<String> labels = new ArrayList<>();
    private final List<Double> values = new ArrayList<>();
    private final List<String> tooltips = new ArrayList<>();
    private int highlight = -1;
    private int hover = -1;

    public ColumnChart() {
        MouseAdapter m = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int i = indexAt(e.getX());
                if (i != hover) {
                    hover = i;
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

    public void setData(List<String> labels, List<Double> values, List<String> tooltips, int highlight) {
        this.labels.clear();
        this.labels.addAll(labels);
        this.values.clear();
        this.values.addAll(values);
        this.tooltips.clear();
        this.tooltips.addAll(tooltips);
        this.highlight = highlight;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(420, 250);
    }

    private double slot() {
        return values.isEmpty() ? 1 : (getWidth() - LEFT - RIGHT) / (double) values.size();
    }

    private int indexAt(int x) {
        if (values.isEmpty() || x < LEFT) {
            return -1;
        }
        int i = (int) ((x - LEFT) / slot());
        return i >= 0 && i < values.size() ? i : -1;
    }

    static double niceStep(double max, int intervals) {
        double raw = Math.max(1, max) / intervals;
        double mag = Math.pow(10, Math.floor(Math.log10(raw)));
        double[] steps = {1, 2, 2.5, 5, 10};
        for (double s : steps) {
            if (s * mag >= raw) {
                return s * mag;
            }
        }
        return 10 * mag;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        int w = getWidth();
        int h = getHeight();
        int plotH = h - TOP - BOTTOM;
        double max = 0;
        for (double v : values) {
            max = Math.max(max, v);
        }
        double step = niceStep(max, 4);
        double yMax = step * 4;

        // recessive grid + y labels
        g2.setFont(Theme.sans(11.5f));
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i <= 4; i++) {
            int y = TOP + plotH - (int) Math.round(plotH * i / 4.0);
            g2.setColor(i == 0 ? Theme.BORDER_STRONG : new Color(0xEEF0F2));
            g2.drawLine(LEFT, y, w - RIGHT, y);
            String label = Money.axis(step * i);
            g2.setColor(Theme.MUTED);
            g2.drawString(label, LEFT - 10 - fm.stringWidth(label), y + fm.getAscent() / 2 - 1);
        }

        double slot = slot();
        double barW = Math.min(44, slot * 0.58);
        int maxIndex = -1;
        for (int i = 0; i < values.size(); i++) {
            if (maxIndex < 0 || values.get(i) > values.get(maxIndex)) {
                maxIndex = i;
            }
        }
        for (int i = 0; i < values.size(); i++) {
            double v = values.get(i);
            double barH = yMax == 0 ? 0 : plotH * v / yMax;
            double x = LEFT + slot * i + (slot - barW) / 2;
            double y = TOP + plotH - barH;
            boolean strong = i == highlight || i == hover;
            g2.setColor(strong ? Theme.ORANGE : Theme.mix(Theme.ORANGE, Theme.WHITE, 0.55));
            if (barH > 0.5) {
                g2.fill(topRounded(x, y, barW, barH, Math.min(4, barH)));
            }
            // x labels
            g2.setFont(i == highlight ? Theme.sansBold(12f) : Theme.sans(12f));
            fm = g2.getFontMetrics();
            g2.setColor(i == highlight ? Theme.INK : Theme.SLATE);
            String lbl = labels.get(i);
            g2.drawString(lbl, (float) (LEFT + slot * i + (slot - fm.stringWidth(lbl)) / 2), h - BOTTOM + 20);
            // selective direct labels: today and the best day
            if ((i == highlight || i == maxIndex) && hover < 0 && v > 0) {
                g2.setFont(Theme.sansBold(12f));
                fm = g2.getFontMetrics();
                String val = Money.compact(java.math.BigDecimal.valueOf(v));
                g2.setColor(Theme.INK);
                g2.drawString(val, (float) (x + (barW - fm.stringWidth(val)) / 2), (float) y - 7);
            }
        }

        if (hover >= 0 && hover < tooltips.size()) {
            paintTooltip(g2, hover, slot, plotH, yMax);
        }
        g2.dispose();
    }

    private void paintTooltip(Graphics2D g2, int i, double slot, int plotH, double yMax) {
        String[] lines = tooltips.get(i).split("\n");
        g2.setFont(Theme.sansBold(12.5f));
        FontMetrics bold = g2.getFontMetrics();
        FontMetrics plain = g2.getFontMetrics(Theme.sans(12.5f));
        int tw = 0;
        for (int k = 0; k < lines.length; k++) {
            tw = Math.max(tw, (k == 0 ? bold : plain).stringWidth(lines[k]));
        }
        int boxW = tw + 22;
        int boxH = lines.length * 18 + 14;
        double barH = yMax == 0 ? 0 : plotH * values.get(i) / yMax;
        double cx = LEFT + slot * i + slot / 2;
        int x = (int) Math.max(4, Math.min(getWidth() - boxW - 4, cx - boxW / 2.0));
        int y = (int) Math.max(2, TOP + plotH - barH - boxH - 10);
        g2.setColor(Theme.INK);
        g2.fill(new RoundRectangle2D.Float(x, y, boxW, boxH, 12, 12));
        for (int k = 0; k < lines.length; k++) {
            g2.setFont(k == 0 ? Theme.sansBold(12.5f) : Theme.sans(12.5f));
            g2.setColor(k == 0 ? Theme.WHITE : new Color(0xE3DCD9));
            g2.drawString(lines[k], x + 11, y + 7 + 18 * k + bold.getAscent());
        }
        g2.setStroke(new BasicStroke(1f));
    }

    static Path2D topRounded(double x, double y, double w, double h, double r) {
        Path2D.Double p = new Path2D.Double();
        p.moveTo(x, y + h);
        p.lineTo(x, y + r);
        p.quadTo(x, y, x + r, y);
        p.lineTo(x + w - r, y);
        p.quadTo(x + w, y, x + w, y + r);
        p.lineTo(x + w, y + h);
        p.closePath();
        return p;
    }
}
