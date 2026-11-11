package restaurant.ui.components;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JComponent;

import restaurant.model.KitchenStatus;
import restaurant.model.PaymentStatus;
import restaurant.ui.Theme;

/** A small status pill with a coloured dot, e.g. "Paid" or "In kitchen". */
public class Badge extends JComponent {

    private static final long serialVersionUID = 1L;

    private String text;
    private Color fg;
    private Color bg;

    public Badge(String text, Color fg, Color bg) {
        this.text = text;
        this.fg = fg;
        this.bg = bg;
        setFont(Theme.sansBold(12f));
    }

    public void set(String text, Color fg, Color bg) {
        this.text = text;
        this.fg = fg;
        this.bg = bg;
        revalidate();
        repaint();
    }

    public void copyFrom(Badge other) {
        set(other.text, other.fg, other.bg);
    }

    public static Badge kitchen(KitchenStatus s) {
        Badge b = new Badge("", Theme.INK, Theme.CLOUD);
        b.setKitchen(s);
        return b;
    }

    public static Badge payment(PaymentStatus s) {
        Badge b = new Badge("", Theme.INK, Theme.CLOUD);
        b.setPayment(s);
        return b;
    }

    public void setKitchen(KitchenStatus s) {
        switch (s) {
            case IN_QUEUE:
                set(s.toString(), Theme.AMBER_TEXT, Theme.AMBER_SOFT);
                break;
            case SERVED:
                set(s.toString(), Theme.TEAL, Theme.TEAL_SOFT);
                break;
            default:
                set(s.toString(), Theme.SLATE, Theme.CLOUD);
        }
    }

    public void setPayment(PaymentStatus s) {
        if (s == PaymentStatus.PAID) {
            set(s.toString(), Theme.GREEN, Theme.GREEN_SOFT);
        } else {
            set(s.toString(), Theme.ORANGE_PRESS, Theme.ORANGE_SOFT);
        }
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(fm.stringWidth(text) + 30, 24);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        Dimension d = getPreferredSize();
        int y = (getHeight() - d.height) / 2;
        g2.setColor(bg);
        g2.fill(new RoundRectangle2D.Float(0, y, d.width, d.height, d.height, d.height));
        g2.setColor(fg);
        g2.fill(new Ellipse2D.Float(10, y + d.height / 2f - 3, 6, 6));
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, 21, y + (d.height - fm.getHeight()) / 2f + fm.getAscent());
        g2.dispose();
    }
}
