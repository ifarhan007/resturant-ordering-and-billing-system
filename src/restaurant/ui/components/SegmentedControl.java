package restaurant.ui.components;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.function.IntConsumer;

import javax.swing.JComponent;

import restaurant.ui.Icons;
import restaurant.ui.Theme;

/** A segmented switch (e.g. Dine-in | Takeaway, Cash | Card | Mobile). */
public class SegmentedControl extends JComponent {

    private static final long serialVersionUID = 1L;
    private static final int PAD = 4;

    private final String[] labels;
    private final String[] icons;
    private int selected;
    private int hover = -1;
    private IntConsumer listener;

    public SegmentedControl(String[] labels, String[] icons) {
        this.labels = labels;
        this.icons = icons;
        setFont(Theme.sansBold(13.5f));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        MouseAdapter mouse = new MouseAdapter() {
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

            @Override
            public void mousePressed(MouseEvent e) {
                if (isEnabled()) {
                    setSelectedIndex(indexAt(e.getX()), true);
                }
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    public SegmentedControl(String... labels) {
        this(labels, null);
    }

    private int indexAt(int x) {
        double segW = (getWidth() - 2.0 * PAD) / labels.length;
        return (int) Math.max(0, Math.min(labels.length - 1, (x - PAD) / segW));
    }

    public void setOnChange(IntConsumer listener) {
        this.listener = listener;
    }

    public int getSelectedIndex() {
        return selected;
    }

    public void setSelectedIndex(int index, boolean notify) {
        boolean changed = index != selected;
        selected = index;
        repaint();
        if (notify && changed && listener != null) {
            listener.accept(index);
        }
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int max = 0;
        for (int i = 0; i < labels.length; i++) {
            int w = fm.stringWidth(labels[i]) + 28 + (icons != null && icons[i] != null ? 24 : 0);
            max = Math.max(max, w);
        }
        return new Dimension(max * labels.length + 2 * PAD, 40);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        int w = getWidth();
        int h = getHeight();
        g2.setColor(new Color(0xECEDF0));
        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 22, 22));
        float segW = (w - 2f * PAD) / labels.length;
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i < labels.length; i++) {
            float x = PAD + i * segW;
            if (i == selected) {
                g2.setColor(new Color(23, 16, 14, 18));
                g2.fill(new RoundRectangle2D.Float(x, PAD + 1, segW, h - 2f * PAD, 16, 16));
                g2.setColor(Theme.WHITE);
                g2.fill(new RoundRectangle2D.Float(x, PAD, segW, h - 2f * PAD, 16, 16));
            } else if (i == hover && isEnabled()) {
                g2.setColor(new Color(0xE2E4E8));
                g2.fill(new RoundRectangle2D.Float(x, PAD, segW, h - 2f * PAD, 16, 16));
            }
            Color fg = i == selected ? Theme.INK : Theme.SLATE;
            boolean hasIcon = icons != null && icons[i] != null;
            int textW = fm.stringWidth(labels[i]);
            float contentW = textW + (hasIcon ? 24 : 0);
            float cx = x + (segW - contentW) / 2;
            if (hasIcon) {
                Icons.paint(g2, icons[i], cx, (h - 17) / 2.0, 17, i == selected ? Theme.ORANGE : Theme.SLATE);
                cx += 24;
            }
            g2.setColor(fg);
            g2.drawString(labels[i], cx, (h - fm.getHeight()) / 2f + fm.getAscent());
        }
        g2.dispose();
    }
}
