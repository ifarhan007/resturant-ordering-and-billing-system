package restaurant.ui.components;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JButton;

import restaurant.ui.Icons;
import restaurant.ui.Theme;

/** A small square icon-only button (remove, plus/minus, edit...). */
public class IconButton extends JButton {

    private static final long serialVersionUID = 1L;

    private final String iconName;
    private final int box;
    private Color color;
    private Color hoverBackground;
    private Color background;
    private boolean hover;

    public IconButton(String iconName, int box, Color color, Color hoverBackground, String tooltip) {
        this.iconName = iconName;
        this.box = box;
        this.color = color;
        this.hoverBackground = hoverBackground;
        setToolTipText(tooltip);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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
        });
    }

    public IconButton background(Color bg) {
        this.background = bg;
        return this;
    }

    public void setColor(Color color) {
        this.color = color;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(box, box);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        Color bg = hover && isEnabled() ? hoverBackground : background;
        if (bg != null) {
            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), box * 0.6f, box * 0.6f));
        }
        float icon = box * 0.56f;
        Icons.paint(g2, iconName, (getWidth() - icon) / 2.0, (getHeight() - icon) / 2.0, icon,
                isEnabled() ? color : Theme.alpha(color, 90), 2.2f);
        g2.dispose();
    }
}
