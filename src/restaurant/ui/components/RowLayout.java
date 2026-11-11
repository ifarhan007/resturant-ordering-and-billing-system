package restaurant.ui.components;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager2;

/**
 * Lays children out left to right at their preferred widths, vertically centred.
 * Children added with the constraint {@link #GROW} share any remaining width.
 */
public class RowLayout implements LayoutManager2 {

    public static final String GROW = "grow";

    private final int gap;
    private final java.util.Set<Component> growing = new java.util.HashSet<>();

    public RowLayout(int gap) {
        this.gap = gap;
    }

    @Override
    public void addLayoutComponent(Component comp, Object constraints) {
        if (GROW.equals(constraints)) {
            growing.add(comp);
        }
    }

    @Override
    public void addLayoutComponent(String name, Component comp) {
        if (GROW.equals(name)) {
            growing.add(comp);
        }
    }

    @Override
    public void removeLayoutComponent(Component comp) {
        growing.remove(comp);
    }

    @Override
    public void layoutContainer(Container parent) {
        Insets in = parent.getInsets();
        int width = parent.getWidth() - in.left - in.right;
        int height = parent.getHeight() - in.top - in.bottom;
        int fixed = 0;
        int growCount = 0;
        int count = 0;
        for (Component c : parent.getComponents()) {
            if (!c.isVisible()) {
                continue;
            }
            count++;
            if (growing.contains(c)) {
                growCount++;
            } else {
                fixed += c.getPreferredSize().width;
            }
        }
        int extra = Math.max(0, width - fixed - Math.max(0, count - 1) * gap);
        int x = in.left;
        for (Component c : parent.getComponents()) {
            if (!c.isVisible()) {
                continue;
            }
            int w = growing.contains(c) ? extra / Math.max(1, growCount) : c.getPreferredSize().width;
            int h = Math.min(height, ColumnLayout.heightAt(c, w));
            if (growing.contains(c) && c instanceof javax.swing.JScrollPane) {
                h = height;
            }
            c.setBounds(x, in.top + (height - h) / 2, w, h);
            x += w + gap;
        }
    }

    @Override
    public Dimension preferredLayoutSize(Container parent) {
        Insets in = parent.getInsets();
        int w = 0;
        int h = 0;
        int count = 0;
        for (Component c : parent.getComponents()) {
            if (!c.isVisible()) {
                continue;
            }
            Dimension d = c.getPreferredSize();
            w += d.width;
            h = Math.max(h, d.height);
            count++;
        }
        w += Math.max(0, count - 1) * gap;
        return new Dimension(w + in.left + in.right, h + in.top + in.bottom);
    }

    @Override
    public Dimension minimumLayoutSize(Container parent) {
        return new Dimension(0, preferredLayoutSize(parent).height);
    }

    @Override
    public Dimension maximumLayoutSize(Container target) {
        return new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE);
    }

    @Override
    public float getLayoutAlignmentX(Container target) {
        return 0;
    }

    @Override
    public float getLayoutAlignmentY(Container target) {
        return 0.5f;
    }

    @Override
    public void invalidateLayout(Container target) {
    }
}
