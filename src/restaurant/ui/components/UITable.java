package restaurant.ui.components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.util.function.Function;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableModel;

import restaurant.model.Category;
import restaurant.ui.Theme;

/** A clean table: tall rows, no grid, hover highlight, letter-spaced header. */
public class UITable extends JTable {

    private static final long serialVersionUID = 1L;
    static final Color HOVER = new Color(0xFAF7F6);
    static final Color ROW_LINE = new Color(0xEFF0F2);

    private int hoverRow = -1;

    public UITable(TableModel model) {
        super(model);
        setRowHeight(48);
        setShowGrid(false);
        setIntercellSpacing(new Dimension(0, 0));
        setFillsViewportHeight(true);
        setBackground(Theme.WHITE);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setFont(Theme.sans(14.5f));
        getTableHeader().setDefaultRenderer(new HeaderRenderer());
        getTableHeader().setPreferredSize(new Dimension(0, 42));
        getTableHeader().setReorderingAllowed(false);
        getTableHeader().setBackground(Theme.WHITE);
        getTableHeader().setBorder(null);
        setDefaultRenderer(Object.class, new TextRenderer(SwingConstants.LEFT, false));
        setDefaultRenderer(Integer.class, new TextRenderer(SwingConstants.LEFT, false));
        MouseAdapter hover = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int r = rowAtPoint(e.getPoint());
                if (r != hoverRow) {
                    hoverRow = r;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hoverRow = -1;
                repaint();
            }
        };
        addMouseListener(hover);
        addMouseMotionListener(hover);
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }

    @Override
    public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
        Component c = super.prepareRenderer(renderer, row, column);
        if (isRowSelected(row)) {
            c.setBackground(Theme.ORANGE_SOFT);
        } else {
            c.setBackground(row == hoverRow ? HOVER : Theme.WHITE);
        }
        return c;
    }

    public void setColumnWidths(int... widths) {
        for (int i = 0; i < widths.length && i < getColumnCount(); i++) {
            if (widths[i] > 0) {
                getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
                getColumnModel().getColumn(i).setMaxWidth(widths[i] * 2);
            }
        }
    }

    static Border cellBorder() {
        return BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, ROW_LINE),
                BorderFactory.createEmptyBorder(0, 16, 0, 10));
    }

    /** Uppercase, letter-spaced, muted header. */
    static class HeaderRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            super.getTableCellRendererComponent(t, v == null ? "" : v.toString().toUpperCase(), false, false, r, c);
            setFont(Theme.eyebrow(11f));
            setForeground(Theme.SLATE);
            setBackground(Theme.WHITE);
            setOpaque(true);
            int align = t.getColumnModel().getColumn(c).getCellRenderer() instanceof TextRenderer
                    ? ((TextRenderer) t.getColumnModel().getColumn(c).getCellRenderer()).getHorizontalAlignment()
                    : SwingConstants.LEFT;
            setHorizontalAlignment(align);
            setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                    BorderFactory.createEmptyBorder(0, 16, 0, align == SwingConstants.RIGHT ? 18 : 6)));
            return this;
        }
    }

    /** Plain text cell; optionally bold. */
    public static class TextRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        private final boolean bold;
        private Color color = Theme.INK;

        public TextRenderer(int alignment, boolean bold) {
            this.bold = bold;
            setHorizontalAlignment(alignment);
        }

        public TextRenderer color(Color c) {
            this.color = c;
            return this;
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            super.getTableCellRendererComponent(t, v, s, false, r, c);
            setFont(bold ? Theme.sansBold(14.5f) : Theme.sans(14.5f));
            setForeground(color);
            setBorder(getHorizontalAlignment() == SwingConstants.RIGHT
                    ? BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, ROW_LINE),
                    BorderFactory.createEmptyBorder(0, 10, 0, 18))
                    : cellBorder());
            return this;
        }
    }

    /** Category with its colour dot. */
    public static class CategoryRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        private Color dot = Theme.SLATE;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            super.getTableCellRendererComponent(t, v, s, false, r, c);
            if (v instanceof Category) {
                dot = Theme.category((Category) v);
            }
            setFont(Theme.sans(14.5f));
            setForeground(Theme.INK);
            setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, ROW_LINE),
                    BorderFactory.createEmptyBorder(0, 34, 0, 10)));
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.antialias(g2);
            g2.setColor(dot);
            g2.fill(new Ellipse2D.Float(16, getHeight() / 2f - 5, 10, 10));
            g2.dispose();
        }
    }

    /** Renders a status Badge chosen by a function. */
    public static class BadgeRenderer implements TableCellRenderer {
        private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 12));
        private final Badge badge = new Badge("", Theme.INK, Theme.CLOUD);
        private final Function<Object, Badge> styler;

        public BadgeRenderer(Function<Object, Badge> styler) {
            this.styler = styler;
            panel.add(badge);
            panel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, ROW_LINE));
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            Badge source = styler.apply(v);
            badge.setVisible(source != null);
            if (source != null) {
                badge.copyFrom(source);
            }
            return panel;
        }
    }

    /** Simple wrapper giving tables a white rounded card with a header row. */
    public static JComponent inCard(UITable table) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(), Theme.WHITE).shadow(10).padding(6, 4, 8, 4);
        card.add(Ui.scroll(table, Theme.WHITE), BorderLayout.CENTER);
        return card;
    }

    /** A label-like JLabel used in empty table areas. */
    public static JLabel note(String text) {
        JLabel l = Ui.label(text, Theme.sans(14f), Theme.MUTED);
        l.setHorizontalAlignment(SwingConstants.CENTER);
        return l;
    }
}
