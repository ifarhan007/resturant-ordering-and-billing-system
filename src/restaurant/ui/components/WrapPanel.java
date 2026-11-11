package restaurant.ui.components;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;

import javax.swing.JPanel;

/** Lays children left to right and wraps them onto new lines when the row is full (chips, tags). */
public class WrapPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    public WrapPanel(int hgap, int vgap) {
        super();
        setOpaque(false);
        setLayout(new Layout(hgap, vgap));
    }

    private static final class Layout implements LayoutManager {
        private final int hgap;
        private final int vgap;

        Layout(int hgap, int vgap) {
            this.hgap = hgap;
            this.vgap = vgap;
        }

        private int arrange(Container parent, int width, boolean apply) {
            Insets in = parent.getInsets();
            int x = in.left;
            int y = in.top;
            int rowH = 0;
            int max = width - in.right;
            for (Component c : parent.getComponents()) {
                if (!c.isVisible()) {
                    continue;
                }
                Dimension d = c.getPreferredSize();
                if (x > in.left && x + d.width > max) {
                    x = in.left;
                    y += rowH + vgap;
                    rowH = 0;
                }
                if (apply) {
                    c.setBounds(x, y, d.width, d.height);
                }
                x += d.width + hgap;
                rowH = Math.max(rowH, d.height);
            }
            return y + rowH + in.bottom;
        }

        @Override
        public void layoutContainer(Container parent) {
            arrange(parent, parent.getWidth(), true);
        }

        @Override
        public Dimension preferredLayoutSize(Container parent) {
            int w = ColumnLayout.availableWidth(parent);
            if (w <= 0) {
                w = 10000;
            }
            int width = 0;
            for (Component c : parent.getComponents()) {
                width += c.getPreferredSize().width + hgap;
            }
            return new Dimension(Math.min(width, w), arrange(parent, w, false));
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
}
