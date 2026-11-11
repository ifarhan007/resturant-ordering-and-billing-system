package restaurant.ui.components;

import java.awt.BorderLayout;
import java.awt.Color;

import javax.swing.JLabel;
import javax.swing.JPanel;

import restaurant.ui.Icons;
import restaurant.ui.Theme;

/** KPI tile: coloured icon circle, small label, big serif number and a comparison line. */
public class StatCard extends RoundedPanel {

    private static final long serialVersionUID = 1L;

    private final JLabel value;
    private final JLabel delta;

    public StatCard(String label, String icon, Color color) {
        super(new BorderLayout(16, 0), Theme.WHITE);
        shadow(10).padding(18, 20, 18, 18);
        JPanel text = Ui.column(2);
        text.add(Ui.label(label.toUpperCase(), Theme.eyebrow(11f), Theme.SLATE));
        value = Ui.label("-", Theme.serif(27f), Theme.INK);
        text.add(value);
        delta = Ui.label(" ", Theme.sans(13f), Theme.SLATE);
        delta.setIconTextGap(5);
        text.add(delta);
        JPanel iconHolder = Ui.transparent(new BorderLayout());
        iconHolder.add(IconCircle.icon(icon, 46, color, Theme.WHITE), BorderLayout.NORTH);
        add(iconHolder, BorderLayout.WEST);
        add(text, BorderLayout.CENTER);
    }

    public void setValue(String text) {
        value.setText(text);
    }

    /** positive = true shows green up arrow, false orange down arrow, null neutral. */
    public void setDelta(String text, Boolean positive) {
        delta.setText(text);
        if (positive == null) {
            delta.setIcon(null);
            delta.setForeground(Theme.SLATE);
        } else if (positive) {
            delta.setIcon(Icons.get("trend-up", 15, Theme.GREEN));
            delta.setForeground(Theme.GREEN);
        } else {
            delta.setIcon(Icons.get("trend-down", 15, Theme.ORANGE_PRESS));
            delta.setForeground(Theme.ORANGE_PRESS);
        }
    }
}
