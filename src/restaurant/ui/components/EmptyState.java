package restaurant.ui.components;

import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JComponent;

import restaurant.ui.Theme;

/** Friendly placeholder shown when a list is empty. */
public class EmptyState extends JComponent {

    private static final long serialVersionUID = 1L;

    private final String icon;
    private String title;
    private String message;

    public EmptyState(String icon, String title, String message) {
        this.icon = icon;
        this.title = title;
        this.message = message;
    }

    public void setText(String title, String message) {
        this.title = title;
        this.message = message;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(260, 170);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        int cx = getWidth() / 2;
        int y = Math.max(0, (getHeight() - 150) / 2);
        IconCircle.paintCircle(g2, cx - 32, y, 64, Theme.ORANGE_SOFT, Theme.ORANGE, icon, null);
        y += 64 + 16;
        g2.setFont(Theme.sansBold(15.5f));
        g2.setColor(Theme.INK);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(title, cx - fm.stringWidth(title) / 2f, y + fm.getAscent());
        y += fm.getHeight() + 4;
        g2.setFont(Theme.sans(13.5f));
        g2.setColor(Theme.SLATE);
        fm = g2.getFontMetrics();
        g2.drawString(message, cx - fm.stringWidth(message) / 2f, y + fm.getAscent());
        g2.dispose();
    }
}
