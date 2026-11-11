package restaurant.ui.components;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JButton;
import javax.swing.border.EmptyBorder;

import restaurant.ui.Icons;
import restaurant.ui.Theme;

/** A flat, rounded button with hover and press states, painted entirely by hand. */
public class UIButton extends JButton {

    private static final long serialVersionUID = 1L;

    /** Visual variants. */
    public enum Kind { PRIMARY, SECONDARY, DARK, GHOST, DANGER, SUCCESS, ON_DARK }

    private Kind kind;
    private String iconName;
    private boolean hover;
    private boolean pressed;
    private int radius = 10;
    private int iconSize = 18;

    public UIButton(String text, Kind kind) {
        this(text, null, kind);
    }

    public UIButton(String text, String iconName, Kind kind) {
        super(text);
        this.kind = kind;
        this.iconName = iconName;
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(Theme.sansBold(14f));
        setBorder(new EmptyBorder(10, 18, 10, 18));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                pressed = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                pressed = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                pressed = false;
                repaint();
            }
        });
    }

    public UIButton small() {
        setFont(Theme.sansBold(13f));
        setBorder(new EmptyBorder(7, 12, 7, 12));
        radius = 8;
        iconSize = 16;
        return this;
    }

    public UIButton large() {
        setFont(Theme.sansBold(15f));
        setBorder(new EmptyBorder(13, 22, 13, 22));
        radius = 12;
        iconSize = 19;
        return this;
    }

    public void setKind(Kind kind) {
        this.kind = kind;
        repaint();
    }

    public void setIconName(String iconName) {
        this.iconName = iconName;
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        String text = getText() == null ? "" : getText();
        int textW = text.isEmpty() ? 0 : fm.stringWidth(text);
        int iconW = iconName == null ? 0 : iconSize + (text.isEmpty() ? 0 : 8);
        Insets in = getInsets();
        int h = in.top + Math.max(fm.getAscent() + fm.getDescent(), iconSize) + in.bottom;
        int w = in.left + iconW + textW + in.right;
        if (text.isEmpty()) {
            w = Math.max(w, h);
        }
        return new Dimension(w, h);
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
        if (!isEnabled()) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
        }
        boolean h = hover && isEnabled();
        boolean p = pressed && isEnabled();
        Color bg;
        Color fg;
        Color border = null;
        switch (kind) {
            case SECONDARY:
                bg = p ? new Color(0xE9EAED) : h ? new Color(0xF6F6F7) : Theme.WHITE;
                fg = Theme.INK;
                border = h ? Theme.MUTED : Theme.BORDER_STRONG;
                break;
            case DARK:
                bg = p ? Theme.INK : h ? Theme.COCOA_HOVER : Theme.COCOA;
                fg = Theme.WHITE;
                break;
            case GHOST:
                bg = p ? new Color(0xFADBD0) : h ? Theme.ORANGE_SOFT : new Color(0, 0, 0, 0);
                fg = Theme.ORANGE;
                break;
            case DANGER:
                bg = p ? new Color(0xF4CFC3) : h ? new Color(0xF9DED6) : new Color(0xFCEDE8);
                fg = Theme.ERROR;
                break;
            case SUCCESS:
                bg = p ? new Color(0x2F7347) : h ? new Color(0x367F50) : Theme.GREEN;
                fg = Theme.WHITE;
                break;
            case ON_DARK:
                bg = p ? new Color(0x55413A) : h ? Theme.COCOA_HOVER : Theme.COCOA;
                fg = Theme.WHITE;
                break;
            case PRIMARY:
            default:
                bg = p ? Theme.ORANGE_PRESS : h ? Theme.ORANGE_HOVER : Theme.ORANGE;
                fg = Theme.WHITE;
                break;
        }
        RoundRectangle2D.Float shape = new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, radius * 2, radius * 2);
        g2.setColor(bg);
        g2.fill(shape);
        if (border != null) {
            g2.setColor(border);
            g2.draw(shape);
        }
        if (isFocusOwner()) {
            g2.setColor(Theme.alpha(Theme.ORANGE, 110));
            g2.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 3, getHeight() - 3, radius * 2 - 2, radius * 2 - 2));
        }
        FontMetrics fm = g2.getFontMetrics(getFont());
        String text = getText() == null ? "" : getText();
        int textW = text.isEmpty() ? 0 : fm.stringWidth(text);
        int iconW = iconName == null ? 0 : iconSize + (text.isEmpty() ? 0 : 8);
        int x = (getWidth() - textW - iconW) / 2;
        if (iconName != null) {
            Icons.paint(g2, iconName, x, (getHeight() - iconSize) / 2.0, iconSize, fg);
            x += iconW;
        }
        if (!text.isEmpty()) {
            g2.setFont(getFont());
            g2.setColor(fg);
            int y = (getHeight() - fm.getAscent() - fm.getDescent()) / 2 + fm.getAscent();
            g2.drawString(text, x, y);
        }
        g2.dispose();
    }
}
