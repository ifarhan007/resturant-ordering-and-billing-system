package restaurant.ui.components;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

import javax.swing.JPanel;

import restaurant.ui.Theme;

/**
 * A card: rounded corners, optional border and an optional soft drop shadow (like the white
 * cards on the light slides). The shadow is rendered once into an image and reused.
 */
public class RoundedPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private int radius = 14;
    private int shadow;
    private Color borderColor;
    private Insets padding = new Insets(0, 0, 0, 0);
    private transient BufferedImage shadowCache;
    private int cacheW = -1;
    private int cacheH = -1;

    public RoundedPanel(LayoutManager layout, Color background) {
        super(layout);
        setOpaque(false);
        setBackground(background);
    }

    public RoundedPanel radius(int r) {
        this.radius = r;
        shadowCache = null;
        repaint();
        return this;
    }

    /** Shadow size in pixels (0 = none). */
    public RoundedPanel shadow(int size) {
        this.shadow = size;
        shadowCache = null;
        revalidate();
        return this;
    }

    public RoundedPanel border(Color color) {
        this.borderColor = color;
        repaint();
        return this;
    }

    public RoundedPanel padding(int top, int left, int bottom, int right) {
        this.padding = new Insets(top, left, bottom, right);
        revalidate();
        return this;
    }

    public RoundedPanel padding(int all) {
        return padding(all, all, all, all);
    }

    public Color getBorderColor() {
        return borderColor;
    }

    @Override
    public Insets getInsets() {
        int m = shadow;
        return new Insets(padding.top + m / 2, padding.left + m, padding.bottom + m + m / 2, padding.right + m);
    }

    @Override
    public Insets getInsets(Insets insets) {
        Insets i = getInsets();
        if (insets != null) {
            insets.set(i.top, i.left, i.bottom, i.right);
            return insets;
        }
        return i;
    }

    /** The rectangle of the card body, inside the shadow margin. */
    protected RoundRectangle2D.Float bodyShape() {
        int m = shadow;
        return new RoundRectangle2D.Float(m, m / 2f, getWidth() - 2f * m - 1, getHeight() - 2f * m - 1, radius * 2f, radius * 2f);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        if (shadow > 0) {
            if (shadowCache == null || cacheW != getWidth() || cacheH != getHeight()) {
                shadowCache = renderShadow(getWidth(), getHeight());
                cacheW = getWidth();
                cacheH = getHeight();
            }
            g2.drawImage(shadowCache, 0, 0, null);
        }
        RoundRectangle2D.Float body = bodyShape();
        g2.setColor(getBackground());
        g2.fill(body);
        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.draw(body);
        }
        g2.dispose();
    }

    private BufferedImage renderShadow(int w, int h) {
        BufferedImage img = new BufferedImage(Math.max(1, w), Math.max(1, h), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        Theme.antialias(g);
        int m = shadow;
        float yOffset = Math.max(1f, m / 3f);
        for (int i = m; i >= 1; i--) {
            double t = 1.0 - (double) i / (m + 1);
            int alpha = (int) Math.round(2 + 9 * t * t);
            g.setColor(new Color(23, 16, 14, alpha));
            float x = m - i;
            float y = m / 2f - i + yOffset;
            float ww = w - 2f * m + 2f * i - 1;
            float hh = h - 2f * m + 2f * i - 1;
            float arc = (radius + i) * 2f;
            g.fill(new RoundRectangle2D.Float(x, y, ww, hh, arc, arc));
        }
        g.dispose();
        return img;
    }
}
