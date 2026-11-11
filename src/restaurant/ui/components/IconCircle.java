package restaurant.ui.components;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;

import javax.swing.JComponent;

import restaurant.ui.Icons;
import restaurant.ui.Theme;

/** A coloured circle holding an icon or short text - the slides' signature motif. */
public class IconCircle extends JComponent {

    private static final long serialVersionUID = 1L;

    private final int diameter;
    private Color background;
    private Color foreground;
    private String icon;
    private String text;

    private IconCircle(int diameter, Color background, Color foreground) {
        this.diameter = diameter;
        this.background = background;
        this.foreground = foreground;
    }

    public static IconCircle icon(String icon, int diameter, Color background, Color foreground) {
        IconCircle c = new IconCircle(diameter, background, foreground);
        c.icon = icon;
        return c;
    }

    public static IconCircle text(String text, int diameter, Color background, Color foreground) {
        IconCircle c = new IconCircle(diameter, background, foreground);
        c.text = text;
        return c;
    }

    public void setColors(Color background, Color foreground) {
        this.background = background;
        this.foreground = foreground;
        repaint();
    }

    public void setText(String text) {
        this.text = text;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(diameter, diameter);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        paintCircle((Graphics2D) g, 0, (getHeight() - diameter) / 2, diameter, background, foreground, icon, text);
    }

    /** Also used directly by custom-painted components. */
    public static void paintCircle(Graphics2D g, int x, int y, int d, Color bg, Color fg, String icon, String text) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        g2.setColor(bg);
        g2.fill(new Ellipse2D.Float(x, y, d, d));
        if (icon != null) {
            double s = d * 0.5;
            Icons.paint(g2, icon, x + (d - s) / 2, y + (d - s) / 2, s, fg, 2.2f);
        } else if (text != null) {
            g2.setFont(Theme.sansBold(d * 0.4f));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(fg);
            g2.drawString(text, x + (d - fm.stringWidth(text)) / 2f, y + (d - fm.getHeight()) / 2f + fm.getAscent());
        }
        g2.dispose();
    }
}
