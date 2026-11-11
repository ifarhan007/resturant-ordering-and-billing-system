package restaurant.ui.components;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.ListCellRenderer;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;

import restaurant.ui.Icons;
import restaurant.ui.Theme;

/** A rounded drop-down matching the text fields. */
public class UIComboBox<E> extends JComboBox<E> {

    private static final long serialVersionUID = 1L;
    private boolean hover;

    public UIComboBox(E[] items) {
        super(items);
        setUI(new Skin());
        setOpaque(false);
        setFont(Theme.sans(14.5f));
        setForeground(Theme.INK);
        setBackground(Theme.WHITE);
        setBorder(new EmptyBorder(0, 12, 0, 4));
        setMaximumRowCount(12);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setRenderer(new ItemRenderer());
        MouseAdapter m = new MouseAdapter() {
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
        };
        addMouseListener(m);
        for (Component c : getComponents()) {
            c.addMouseListener(m);
        }
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width + 8, 40);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        RoundRectangle2D.Float shape = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 2, getHeight() - 2, 20, 20);
        g2.setColor(isEnabled() ? Theme.WHITE : new Color(0xF7F7F8));
        g2.fill(shape);
        g2.setColor(isPopupVisible() || hasFocus() ? Theme.ORANGE : hover ? Theme.MUTED : Theme.BORDER_STRONG);
        g2.draw(shape);
        g2.dispose();
        super.paintComponent(g);
    }

    /** List item renderer with comfortable padding. */
    static class ItemRenderer extends DefaultListCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected, boolean focus) {
            super.getListCellRendererComponent(list, value, index, selected, focus);
            setFont(Theme.sans(14.5f));
            if (index == -1) {
                setBorder(new EmptyBorder(0, 0, 0, 0));
                setOpaque(false);
                setForeground(Theme.INK);
            } else {
                setBorder(new EmptyBorder(8, 12, 8, 12));
                setOpaque(true);
                setBackground(selected ? Theme.ORANGE_SOFT : Theme.WHITE);
                setForeground(selected ? Theme.ORANGE_PRESS : Theme.INK);
            }
            return this;
        }
    }

    /** Flat UI: no background box, chevron arrow, styled popup. */
    private static class Skin extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton b = new JButton(Icons.get("chevron-down", 16, Theme.SLATE));
            b.setBorder(new EmptyBorder(0, 6, 0, 10));
            b.setContentAreaFilled(false);
            b.setFocusPainted(false);
            b.setOpaque(false);
            b.setBorderPainted(false);
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            return b;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            // painted by the combo box itself
        }

        @Override
        @SuppressWarnings({"unchecked", "rawtypes"})
        public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
            ListCellRenderer renderer = comboBox.getRenderer();
            Component c = renderer.getListCellRendererComponent(listBox, comboBox.getSelectedItem(), -1, false, false);
            c.setFont(comboBox.getFont());
            c.setForeground(comboBox.isEnabled() ? Theme.INK : Theme.MUTED);
            if (c instanceof JComponent) {
                ((JComponent) c).setOpaque(false);
            }
            currentValuePane.paintComponent(g, c, comboBox, bounds.x, bounds.y, bounds.width, bounds.height, false);
        }

        @Override
        protected ComboPopup createPopup() {
            BasicComboPopup popup = new BasicComboPopup(comboBox) {
                private static final long serialVersionUID = 1L;

                @Override
                protected JScrollPane createScroller() {
                    JScrollPane sp = super.createScroller();
                    sp.getVerticalScrollBar().setUI(new SlimScrollBarUI());
                    sp.setBorder(null);
                    return sp;
                }
            };
            popup.setBorder(BorderFactory.createLineBorder(Theme.BORDER_STRONG));
            return popup;
        }
    }
}
