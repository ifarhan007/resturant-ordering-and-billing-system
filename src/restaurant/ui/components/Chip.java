package restaurant.ui.components;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;

import restaurant.ui.Theme;

/** A pill-shaped filter chip. Selected chips are orange, like the pills on the slides. */
public class Chip extends JComponent {

    private static final long serialVersionUID = 1L;

    private final List<ActionListener> listeners = new ArrayList<>();
    private String text;
    private boolean selected;
    private boolean hover;
    private Color dot;
    private String count;

    public Chip(String text) {
        this.text = text;
        setFont(Theme.sansBold(13f));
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

            @Override
            public void mouseClicked(MouseEvent e) {
                ActionEvent ev = new ActionEvent(Chip.this, ActionEvent.ACTION_PERFORMED, Chip.this.text);
                for (ActionListener l : listeners) {
                    l.actionPerformed(ev);
                }
            }
        });
    }

    public Chip dot(Color color) {
        this.dot = color;
        return this;
    }

    public void setCount(String count) {
        this.count = count;
        revalidate();
        repaint();
    }

    public String getText() {
        return text;
    }

    public void addActionListener(ActionListener l) {
        listeners.add(l);
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int w = fm.stringWidth(text) + 28 + (dot != null ? 14 : 0);
        if (count != null) {
            w += getFontMetrics(Theme.sansBold(11.5f)).stringWidth(count) + 16;
        }
        return new Dimension(w, 34);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        int w = getWidth() - 1;
        int h = getHeight() - 1;
        RoundRectangle2D.Float shape = new RoundRectangle2D.Float(0, 0, w, h, h, h);
        Color fg;
        if (selected) {
            g2.setColor(hover ? Theme.ORANGE_HOVER : Theme.ORANGE);
            g2.fill(shape);
            fg = Theme.WHITE;
        } else {
            g2.setColor(Theme.WHITE);
            g2.fill(shape);
            g2.setColor(hover ? Theme.ORANGE : Theme.BORDER_STRONG);
            g2.draw(shape);
            fg = hover ? Theme.ORANGE : Theme.INK;
        }
        int x = 14;
        if (dot != null) {
            g2.setColor(selected ? Theme.WHITE : dot);
            g2.fill(new Ellipse2D.Float(x, h / 2f - 4, 8, 8));
            x += 14;
        }
        g2.setFont(getFont());
        g2.setColor(fg);
        FontMetrics fm = g2.getFontMetrics();
        int baseline = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(text, x, baseline);
        if (count != null) {
            x += fm.stringWidth(text) + 6;
            g2.setFont(Theme.sansBold(11.5f));
            FontMetrics cfm = g2.getFontMetrics();
            int cw = cfm.stringWidth(count) + 10;
            g2.setColor(selected ? Theme.alpha(Color.WHITE, 60) : Theme.CLOUD);
            g2.fill(new RoundRectangle2D.Float(x, h / 2f - 9, cw, 18, 18, 18));
            g2.setColor(selected ? Theme.WHITE : Theme.SLATE);
            g2.drawString(count, x + 5, (getHeight() - cfm.getHeight()) / 2 + cfm.getAscent());
        }
        g2.dispose();
    }
}
