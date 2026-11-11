package restaurant.ui.components;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.JRootPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import restaurant.ui.Icons;
import restaurant.ui.Theme;

/** Non-blocking notification that slides in at the bottom-right and fades away. */
public final class Toast extends JComponent {

    private static final long serialVersionUID = 1L;
    private static final int MAX_TEXT = 360;
    private static final List<Toast> ACTIVE = new ArrayList<>();

    /** Kind of message. */
    public enum Type { SUCCESS, ERROR, INFO }

    private final Type type;
    private final List<String> lines = new ArrayList<>();
    private float opacity = 1f;

    private Toast(String message, Type type) {
        this.type = type;
        setFont(Theme.sans(14f));
        FontMetrics fm = getFontMetrics(getFont());
        StringBuilder line = new StringBuilder();
        for (String word : message.split(" ")) {
            String candidate = line.length() == 0 ? word : line + " " + word;
            if (fm.stringWidth(candidate) > MAX_TEXT && line.length() > 0) {
                lines.add(line.toString());
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(candidate);
            }
        }
        lines.add(line.toString());
    }

    public static void show(Component anchor, String message, Type type) {
        JRootPane root = SwingUtilities.getRootPane(anchor);
        if (root == null || message == null) {
            return;
        }
        final JLayeredPane layered = root.getLayeredPane();
        final Toast toast = new Toast(message, type);
        layered.add(toast, JLayeredPane.POPUP_LAYER);
        ACTIVE.add(toast);
        relayout(layered);
        Timer hold = new Timer(type == Type.ERROR ? 4200 : 2800, e -> {
            Timer fade = new Timer(25, null);
            fade.addActionListener(ev -> {
                toast.opacity -= 0.08f;
                if (toast.opacity <= 0f) {
                    fade.stop();
                    layered.remove(toast);
                    ACTIVE.remove(toast);
                    relayout(layered);
                    layered.repaint();
                } else {
                    toast.repaint();
                }
            });
            fade.start();
        });
        hold.setRepeats(false);
        hold.start();
    }

    private static void relayout(JLayeredPane layered) {
        int y = layered.getHeight() - 24;
        for (int i = ACTIVE.size() - 1; i >= 0; i--) {
            Toast t = ACTIVE.get(i);
            if (t.getParent() != layered) {
                continue;
            }
            Dimension d = t.getPreferredSize();
            y -= d.height;
            t.setBounds(layered.getWidth() - d.width - 24, y, d.width, d.height);
            y -= 10;
        }
        layered.repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int w = 0;
        for (String l : lines) {
            w = Math.max(w, fm.stringWidth(l));
        }
        int h = Math.max(48, lines.size() * fm.getHeight() + 28);
        return new Dimension(w + 70, h);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, opacity)));
        g2.setColor(new Color(0, 0, 0, 40));
        g2.fill(new RoundRectangle2D.Float(2, 3, getWidth() - 4, getHeight() - 4, 18, 18));
        g2.setColor(Theme.INK);
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 3, getHeight() - 4, 18, 18));
        Color accent = type == Type.SUCCESS ? Theme.GREEN : type == Type.ERROR ? Theme.ORANGE : Theme.SKY;
        String icon = type == Type.SUCCESS ? "check" : type == Type.ERROR ? "alert" : "info";
        int cy = (getHeight() - 4) / 2;
        g2.setColor(accent);
        g2.fill(new Ellipse2D.Float(14, cy - 13, 26, 26));
        Icons.paint(g2, icon, 19, cy - 8, 16, Theme.WHITE, 2.4f);
        g2.setFont(getFont());
        g2.setColor(Theme.WHITE);
        FontMetrics fm = g2.getFontMetrics();
        int y = cy - lines.size() * fm.getHeight() / 2 + fm.getAscent();
        for (String l : lines) {
            g2.drawString(l, 52, y);
            y += fm.getHeight();
        }
        g2.dispose();
    }
}
