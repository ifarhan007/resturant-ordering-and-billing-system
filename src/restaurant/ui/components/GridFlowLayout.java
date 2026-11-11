package restaurant.ui.components;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.util.ArrayList;
import java.util.List;

/**
 * A responsive grid: as many equal-width columns as fit (each at least {@code minCellWidth}),
 * rows as tall as their tallest child. Used for menu cards, tickets and stat tiles.
 */
public class GridFlowLayout implements LayoutManager {

    private final int minCellWidth;
    private final int hgap;
    private final int vgap;
    private final int maxColumns;

    public GridFlowLayout(int minCellWidth, int hgap, int vgap) {
        this(minCellWidth, hgap, vgap, Integer.MAX_VALUE);
    }

    public GridFlowLayout(int minCellWidth, int hgap, int vgap, int maxColumns) {
        this.minCellWidth = minCellWidth;
        this.hgap = hgap;
        this.vgap = vgap;
        this.maxColumns = maxColumns;
    }

    private int columns(int width) {
        return Math.max(1, Math.min(maxColumns, (width + hgap) / (minCellWidth + hgap)));
    }

    private List<Component> visible(Container parent) {
        List<Component> list = new ArrayList<>();
        for (Component c : parent.getComponents()) {
            if (c.isVisible()) {
                list.add(c);
            }
        }
        return list;
    }

    @Override
    public void layoutContainer(Container parent) {
        Insets in = parent.getInsets();
        int width = parent.getWidth() - in.left - in.right;
        List<Component> comps = visible(parent);
        int cols = columns(width);
        int cellW = (width - (cols - 1) * hgap) / cols;
        int y = in.top;
        for (int i = 0; i < comps.size(); i += cols) {
            int rowH = 0;
            for (int j = i; j < Math.min(i + cols, comps.size()); j++) {
                rowH = Math.max(rowH, ColumnLayout.heightAt(comps.get(j), cellW));
            }
            for (int j = i; j < Math.min(i + cols, comps.size()); j++) {
                int col = j - i;
                comps.get(j).setBounds(in.left + col * (cellW + hgap), y, cellW, rowH);
            }
            y += rowH + vgap;
        }
    }

    @Override
    public Dimension preferredLayoutSize(Container parent) {
        Insets in = parent.getInsets();
        List<Component> comps = visible(parent);
        int total = ColumnLayout.availableWidth(parent);
        int width = total > 0 ? total - in.left - in.right : minCellWidth * Math.min(3, Math.max(1, comps.size()));
        int cols = columns(width);
        int cellW = (width - (cols - 1) * hgap) / cols;
        int h = 0;
        int rows = 0;
        for (int i = 0; i < comps.size(); i += cols) {
            int rowH = 0;
            for (int j = i; j < Math.min(i + cols, comps.size()); j++) {
                rowH = Math.max(rowH, ColumnLayout.heightAt(comps.get(j), cellW));
            }
            h += rowH;
            rows++;
        }
        h += Math.max(0, rows - 1) * vgap;
        return new Dimension(minCellWidth + in.left + in.right, h + in.top + in.bottom);
    }

    @Override
    public Dimension minimumLayoutSize(Container parent) {
        return preferredLayoutSize(parent);
    }

    @Override
    public void addLayoutComponent(String name, Component comp) {
    }

    @Override
    public void removeLayoutComponent(Component comp) {
    }
}
