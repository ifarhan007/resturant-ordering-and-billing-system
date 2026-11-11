package restaurant.ui.components;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicScrollBarUI;

import restaurant.ui.Theme;

/** Thin rounded scroll bar without arrow buttons. */
public class SlimScrollBarUI extends BasicScrollBarUI {

    @Override
    protected void configureScrollBarColors() {
        thumbColor = new Color(0xC9CCD1);
        trackColor = new Color(0, 0, 0, 0);
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return zeroButton();
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return zeroButton();
    }

    private JButton zeroButton() {
        JButton b = new JButton();
        b.setPreferredSize(new Dimension(0, 0));
        b.setMinimumSize(new Dimension(0, 0));
        b.setMaximumSize(new Dimension(0, 0));
        return b;
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
        // transparent track
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
        if (r.isEmpty() || !scrollbar.isEnabled()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        g2.setColor(isThumbRollover() ? new Color(0xA9AEB6) : thumbColor);
        boolean vertical = r.height > r.width;
        int thickness = 6;
        if (vertical) {
            g2.fillRoundRect(r.x + (r.width - thickness) / 2, r.y + 2, thickness, r.height - 4, thickness, thickness);
        } else {
            g2.fillRoundRect(r.x + 2, r.y + (r.height - thickness) / 2, r.width - 4, thickness, thickness, thickness);
        }
        g2.dispose();
    }
}
