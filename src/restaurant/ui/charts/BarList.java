package restaurant.ui.charts;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;

import restaurant.ui.Theme;

/** Horizontal ranked bars (top sellers): name, sub-label, bar and value on each row. */
public class BarList extends JComponent {

    private static final long serialVersionUID = 1L;
    private static final int ROW = 48;

    /** One row of data. */
    public static final class Row {
        final String name;
        final String sub;
        final double value;
        final String valueLabel;

        public Row(String name, String sub, double value, String valueLabel) {
            this.name = name;
            this.sub = sub;
            this.value = value;
            this.valueLabel = valueLabel;
        }
    }

    private final List<Row> rows = new ArrayList<>();
    private int hover = -1;

    public BarList() {
        MouseAdapter m = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int i = e.getY() / ROW;
                int h = i >= 0 && i < rows.size() ? i : -1;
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

    public void setRows(List<Row> data) {
        rows.clear();
        rows.addAll(data);
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(300, Math.max(ROW, rows.size() * ROW));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        double max = 0;
        for (Row r : rows) {
            max = Math.max(max, r.value);
        }
        int w = getWidth();
        int nameW = Math.min(170, w / 3);
        int valueW = 70;
        int barX = nameW + 12;
        int barMax = Math.max(10, w - barX - valueW);
        for (int i = 0; i < rows.size(); i++) {
            Row r = rows.get(i);
            int y = i * ROW;
            if (i == hover) {
                g2.setColor(new Color(0xFAF7F6));
                g2.fill(new RoundRectangle2D.Float(0, y + 2, w, ROW - 4, 12, 12));
            }
            g2.setFont(Theme.sansBold(13.5f));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(Theme.INK);
            g2.drawString(fit(r.name, fm, nameW - 6), 6, y + 20);
            g2.setFont(Theme.sans(11.5f));
            g2.setColor(Theme.MUTED);
            g2.drawString(r.sub, 6, y + 37);
            g2.setColor(new Color(0xF1F2F4));
            g2.fill(new RoundRectangle2D.Float(barX, y + 18, barMax, 12, 8, 8));
            double len = max == 0 ? 0 : barMax * r.value / max;
            g2.setColor(i == hover ? Theme.ORANGE_HOVER : Theme.ORANGE);
            g2.fill(new RoundRectangle2D.Float(barX, y + 18, (float) Math.max(8, len), 12, 8, 8));
            g2.setFont(Theme.sansBold(13f));
            fm = g2.getFontMetrics();
            g2.setColor(Theme.INK);
            g2.drawString(r.valueLabel, w - fm.stringWidth(r.valueLabel) - 4, y + 29);
        }
        g2.dispose();
    }

    private static String fit(String text, FontMetrics fm, int max) {
        if (fm.stringWidth(text) <= max) {
            return text;
        }
        String t = text;
        while (t.length() > 1 && fm.stringWidth(t + "\u2026") > max) {
            t = t.substring(0, t.length() - 1);
        }
        return t + "\u2026";
    }
}
