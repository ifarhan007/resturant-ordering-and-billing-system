package restaurant.ui.components;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JLabel;
import javax.swing.JPanel;

import restaurant.ui.Theme;

/**
 * Page header in the style of the slides: a letter-spaced orange label ("02 / NEW ORDER"),
 * a big serif title, an optional subtitle, and action buttons on the right.
 */
public class ScreenHeader extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JLabel title;
    private final JLabel subtitle;
    private final JPanel actions;

    public ScreenHeader(String eyebrow, String title, String subtitleText) {
        super(new BorderLayout(20, 0));
        setOpaque(false);
        setBorder(new javax.swing.border.EmptyBorder(0, 10, 0, 10));
        JPanel left = Ui.column(4);
        left.add(Ui.label(eyebrow.toUpperCase(), Theme.eyebrow(12f), Theme.ORANGE));
        this.title = Ui.label(title, Theme.serif(31f), Theme.INK);
        left.add(this.title);
        subtitle = Ui.label(subtitleText == null ? "" : subtitleText, Theme.sans(14.5f), Theme.SLATE);
        subtitle.setVisible(subtitleText != null);
        left.add(subtitle);
        actions = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JPanel east = Ui.transparent(new BorderLayout());
        east.add(actions, BorderLayout.SOUTH);
        add(left, BorderLayout.CENTER);
        add(east, BorderLayout.EAST);
    }

    public JPanel getActions() {
        return actions;
    }

    public void setTitle(String text) {
        title.setText(text);
    }

    public void setSubtitle(String text) {
        subtitle.setText(text);
        subtitle.setVisible(text != null && !text.isEmpty());
    }
}
