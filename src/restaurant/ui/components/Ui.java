package restaurant.ui.components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.LayoutManager;

import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ScrollPaneConstants;
import javax.swing.border.EmptyBorder;

import restaurant.ui.Theme;

/** Small factory helpers so screen code stays short and consistent. */
public final class Ui {

    private Ui() {
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    /** A multi-line label that wraps to the available width. */
    public static JTextArea wrap(String text, Font font, Color color) {
        JTextArea area = new JTextArea();
        // never scroll the page to this label's caret (set before the text is inserted)
        ((javax.swing.text.DefaultCaret) area.getCaret()).setUpdatePolicy(javax.swing.text.DefaultCaret.NEVER_UPDATE);
        area.setText(text);
        area.setFont(font);
        area.setForeground(color);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setBorder(null);
        area.setHighlighter(null);
        area.setColumns(1);
        return area;
    }

    public static JPanel transparent(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    public static JPanel column(int gap) {
        return transparent(new ColumnLayout(gap));
    }

    public static JPanel border(Component center) {
        JPanel p = transparent(new BorderLayout());
        p.add(center, BorderLayout.CENTER);
        return p;
    }

    public static Component vgap(int h) {
        return Box.createRigidArea(new Dimension(0, h));
    }

    public static Component hgap(int w) {
        return Box.createRigidArea(new Dimension(w, 0));
    }

    public static EmptyBorder pad(int top, int left, int bottom, int right) {
        return new EmptyBorder(top, left, bottom, right);
    }

    /** A borderless scroll pane with slim scroll bars and smooth wheel scrolling. */
    public static JScrollPane scroll(JComponent view, Color background) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(new EmptyBorder(0, 0, 0, 0));
        sp.setViewportBorder(null);
        sp.getViewport().setBackground(background);
        sp.setBackground(background);
        sp.setOpaque(background.getAlpha() == 255);
        sp.getViewport().setOpaque(background.getAlpha() == 255);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.getVerticalScrollBar().setUI(new SlimScrollBarUI());
        sp.getVerticalScrollBar().setUnitIncrement(18);
        sp.getVerticalScrollBar().setOpaque(false);
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(10, 10));
        sp.getHorizontalScrollBar().setUI(new SlimScrollBarUI());
        return sp;
    }

    public static JScrollPane scroll(JComponent view) {
        return scroll(view, Theme.CLOUD);
    }

    /** "1 item", "3 items". */
    public static String plural(int n, String word) {
        return n + " " + word + (n == 1 ? "" : "s");
    }

    /** "Bold label" over a form control. */
    public static JLabel fieldLabel(String text) {
        JLabel l = label(text, Theme.sansBold(13f), Theme.INK);
        l.setBorder(new EmptyBorder(0, 2, 6, 0));
        return l;
    }

    /** Letter-spaced section label ("PAYMENT METHOD"). */
    public static JLabel eyebrow(String text, Color color) {
        return label(text, Theme.eyebrow(11.5f), color);
    }

    /** A white card with soft shadow and padding. */
    public static RoundedPanel card(LayoutManager layout) {
        return new RoundedPanel(layout, Theme.WHITE).shadow(10).padding(20, 22, 20, 22);
    }
}
