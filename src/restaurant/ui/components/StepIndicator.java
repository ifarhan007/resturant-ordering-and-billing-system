package restaurant.ui.components;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;

import javax.swing.JComponent;

import restaurant.ui.Icons;
import restaurant.ui.Theme;

/**
 * The 4-step "Demo scenario" from our Expected Outcomes slide:
 * Select menu items, Enter quantities, Review order, Generate final bill.
 */
public class StepIndicator extends JComponent {

    private static final long serialVersionUID = 1L;
    private static final int CIRCLE = 26;
    private static final int CONNECTOR = 34;

    private final String[] steps;
    private int current;

    public StepIndicator(String... steps) {
        this.steps = steps;
        setFont(Theme.sansBold(13f));
    }

    public void setCurrent(int index) {
        if (index != current) {
            current = index;
            repaint();
        }
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int w = 0;
        for (String s : steps) {
            w += CIRCLE + 8 + fm.stringWidth(s);
        }
        w += (steps.length - 1) * (CONNECTOR + 16);
        return new Dimension(w, 34);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int x = 0;
        int cy = getHeight() / 2;
        for (int i = 0; i < steps.length; i++) {
            boolean done = i < current;
            boolean active = i == current;
            if (active) {
                g2.setColor(Theme.alpha(Theme.ORANGE, 40));
                g2.fill(new Ellipse2D.Float(x - 4, cy - CIRCLE / 2f - 4, CIRCLE + 8, CIRCLE + 8));
            }
            Ellipse2D.Float circle = new Ellipse2D.Float(x, cy - CIRCLE / 2f, CIRCLE, CIRCLE);
            if (done || active) {
                g2.setColor(Theme.ORANGE);
                g2.fill(circle);
            } else {
                g2.setColor(Theme.WHITE);
                g2.fill(circle);
                g2.setColor(Theme.BORDER_STRONG);
                g2.setStroke(new BasicStroke(1.5f));
                g2.draw(circle);
            }
            if (done) {
                Icons.paint(g2, "check", x + 6, cy - 7, 14, Theme.WHITE, 2.8f);
            } else {
                String n = String.valueOf(i + 1);
                g2.setColor(active ? Theme.WHITE : Theme.SLATE);
                g2.drawString(n, x + (CIRCLE - fm.stringWidth(n)) / 2f, cy - fm.getHeight() / 2f + fm.getAscent());
            }
            x += CIRCLE + 8;
            g2.setColor(active ? Theme.INK : done ? Theme.INK : Theme.MUTED);
            g2.drawString(steps[i], x, cy - fm.getHeight() / 2f + fm.getAscent());
            x += fm.stringWidth(steps[i]) + 8;
            if (i < steps.length - 1) {
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(done ? Theme.ORANGE : new Color(0xD8DBE0));
                g2.drawLine(x, cy, x + CONNECTOR, cy);
                x += CONNECTOR + 8;
            }
        }
        g2.dispose();
    }
}
