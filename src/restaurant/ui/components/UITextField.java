package restaurant.ui.components;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.text.JTextComponent;

import restaurant.ui.Icons;
import restaurant.ui.Theme;

/** Rounded text field with placeholder text, optional leading icon and an error state. */
public class UITextField extends JTextField {

    private static final long serialVersionUID = 1L;

    private final Skin skin;

    public UITextField(String placeholder) {
        this(placeholder, null);
    }

    public UITextField(String placeholder, String iconName) {
        skin = new Skin(this, placeholder, iconName);
    }

    public void setError(boolean error) {
        skin.error = error;
        repaint();
    }

    public void setPlaceholder(String text) {
        skin.placeholder = text;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        skin.paintBackground(g);
        super.paintComponent(g);
        skin.paintOverlay(g);
    }

    /** Password version with the same look. */
    public static class Password extends JPasswordField {
        private static final long serialVersionUID = 1L;
        private final Skin skin;

        public Password(String placeholder, String iconName) {
            skin = new Skin(this, placeholder, iconName);
            setEchoChar('\u2022');
        }

        public void setError(boolean error) {
            skin.error = error;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            skin.paintBackground(g);
            super.paintComponent(g);
            skin.paintOverlay(g);
        }
    }

    /** Shared painting for both field types. */
    static final class Skin {
        private final JTextComponent field;
        private final String iconName;
        private String placeholder;
        private boolean error;

        Skin(JTextComponent field, String placeholder, String iconName) {
            this.field = field;
            this.placeholder = placeholder;
            this.iconName = iconName;
            field.setOpaque(false);
            field.setFont(Theme.sans(14.5f));
            field.setForeground(Theme.INK);
            field.setCaretColor(Theme.INK);
            field.setBorder(new EmptyBorder(9, iconName != null ? 38 : 13, 9, 13));
            field.addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    field.repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    field.repaint();
                }
            });
        }

        void paintBackground(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.antialias(g2);
            g2.setColor(field.isEnabled() && field.isEditable() ? Theme.WHITE : new Color(0xF7F7F8));
            g2.fill(new RoundRectangle2D.Float(0, 0, field.getWidth() - 1, field.getHeight() - 1, 20, 20));
            g2.dispose();
        }

        void paintOverlay(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.antialias(g2);
            Insets in = field.getInsets();
            if (field.getDocument().getLength() == 0 && placeholder != null) {
                g2.setFont(field.getFont());
                g2.setColor(Theme.MUTED);
                FontMetrics fm = g2.getFontMetrics();
                int y = (field.getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(placeholder, in.left, y);
            }
            if (iconName != null) {
                Icons.paint(g2, iconName, 13, (field.getHeight() - 17) / 2.0, 17,
                        field.isFocusOwner() ? Theme.ORANGE : Theme.MUTED);
            }
            boolean focus = field.isFocusOwner();
            Color border = error ? Theme.ERROR : focus ? Theme.ORANGE : Theme.BORDER_STRONG;
            g2.setColor(border);
            g2.setStroke(new java.awt.BasicStroke(focus || error ? 1.6f : 1f));
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, field.getWidth() - 2, field.getHeight() - 2, 20, 20));
            g2.dispose();
        }
    }
}
