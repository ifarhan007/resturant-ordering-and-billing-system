package restaurant.ui.components;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;

import javax.swing.JViewport;

/**
 * Stacks children vertically, each stretched to the full width at its preferred height.
 * Width-aware: wrapping text gets its height computed for the real width.
 */
public class ColumnLayout implements LayoutManager {

    private final int gap;

    public ColumnLayout(int gap) {
        this.gap = gap;
    }

    static int heightAt(Component c, int width) {
        if (width > 0 && c.getWidth() != width) {
            c.setSize(width, Math.max(1, c.getHeight()));
        }
        return c.getPreferredSize().height;
    }

    static int availableWidth(Container parent) {
        int w = parent.getWidth();
        if (w <= 0 && parent.getParent() instanceof JViewport) {
            w = parent.getParent().getWidth();
        }
        return w;
    }

    @Override
    public void layoutContainer(Container parent) {
        Insets in = parent.getInsets();
        int w = parent.getWidth() - in.left - in.right;
        int y = in.top;
        for (Component c : parent.getComponents()) {
            if (!c.isVisible()) {
                continue;
            }
            int h = heightAt(c, w);
            c.setBounds(in.left, y, w, h);
            y += h + gap;
        }
    }

    @Override
    public Dimension preferredLayoutSize(Container parent) {
        Insets in = parent.getInsets();
        int total = availableWidth(parent);
        int inner = total > 0 ? total - in.left - in.right : -1;
        int maxW = 0;
        int h = 0;
        int count = 0;
        for (Component c : parent.getComponents()) {
            if (!c.isVisible()) {
                continue;
            }
            Dimension d = inner > 0 ? new Dimension(c.getPreferredSize().width, heightAt(c, inner)) : c.getPreferredSize();
            maxW = Math.max(maxW, d.width);
            h += d.height;
            count++;
        }
        h += Math.max(0, count - 1) * gap;
        return new Dimension(maxW + in.left + in.right, h + in.top + in.bottom);
    }

    @Override
    public Dimension minimumLayoutSize(Container parent) {
        return new Dimension(0, preferredLayoutSize(parent).height);
    }

    @Override
    public void addLayoutComponent(String name, Component comp) {
    }

    @Override
    public void removeLayoutComponent(Component comp) {
    }
}
