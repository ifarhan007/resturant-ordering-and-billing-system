package restaurant.ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.util.function.Consumer;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import restaurant.exception.AuthenticationException;
import restaurant.model.User;
import restaurant.service.RestaurantSystem;
import restaurant.ui.components.IconCircle;
import restaurant.ui.components.RoundedPanel;
import restaurant.ui.components.UIButton;
import restaurant.ui.components.UITextField;
import restaurant.ui.components.Ui;

/** Sign-in page: the dark "brand" half mirrors the title slide, the light half holds the form. */
public class LoginPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final transient RestaurantSystem system;
    private final transient Consumer<User> onLogin;
    private final UITextField username = new UITextField("e.g. admin", "user");
    private final UITextField.Password password = new UITextField.Password("Password", "lock");
    private final JLabel error = Ui.label(" ", Theme.sansBold(13f), Theme.ERROR);

    public LoginPanel(RestaurantSystem system, Consumer<User> onLogin) {
        super(new GridLayout(1, 2));
        this.system = system;
        this.onLogin = onLogin;
        add(new BrandSide());
        add(formSide());
    }

    public void reset() {
        password.setText("");
        error.setText(" ");
        username.setError(false);
        password.setError(false);
        SwingUtilities.invokeLater(username::requestFocusInWindow);
    }

    private JPanel formSide() {
        JPanel side = new JPanel(new GridBagLayout());
        side.setBackground(Theme.CLOUD);
        RoundedPanel card = new RoundedPanel(new restaurant.ui.components.ColumnLayout(10), Theme.WHITE) {
            private static final long serialVersionUID = 1L;

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(440, super.getPreferredSize().height);
            }
        };
        card.shadow(14).padding(34, 36, 30, 36).radius(18);
        card.add(Ui.label("SIGN IN", Theme.eyebrow(12f), Theme.ORANGE));
        card.add(Ui.label("Welcome back", Theme.serif(32f), Theme.INK));
        card.add(Ui.label("Sign in to take orders and run the restaurant.", Theme.sans(14.5f), Theme.SLATE));
        card.add(Ui.vgap(6));
        card.add(Ui.fieldLabel("Username"));
        card.add(username);
        card.add(Ui.fieldLabel("Password"));
        card.add(password);
        card.add(error);
        UIButton signIn = new UIButton("Sign in", "arrow-right", UIButton.Kind.PRIMARY).large();
        signIn.addActionListener(e -> attempt());
        username.addActionListener(e -> password.requestFocusInWindow());
        password.addActionListener(e -> attempt());
        card.add(signIn);
        card.add(Ui.vgap(8));
        card.add(Ui.label("DEMO ACCOUNTS  \u00B7  CLICK TO FILL", Theme.eyebrow(10.5f), Theme.MUTED));
        JPanel accounts = Ui.transparent(new GridLayout(1, 2, 12, 0));
        accounts.add(account("Manager", "admin", "admin123", "user", Theme.ORANGE));
        accounts.add(account("Staff", "staff", "staff123", "users", Theme.TEAL));
        card.add(accounts);
        side.add(card);
        return side;
    }

    private JPanel account(String role, String user, String pass, String icon, Color color) {
        RoundedPanel tile = new RoundedPanel(new BorderLayout(10, 0), new Color(0xF6F6F8)).radius(12);
        tile.border(Theme.BORDER).padding(10, 12, 10, 10);
        tile.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tile.add(IconCircle.icon(icon, 34, color, Theme.WHITE), BorderLayout.WEST);
        JPanel text = Ui.column(0);
        text.add(Ui.label(role, Theme.sansBold(14f), Theme.INK));
        text.add(Ui.label(user + " / " + pass, Theme.sans(12.5f), Theme.SLATE));
        tile.add(text, BorderLayout.CENTER);
        tile.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                username.setText(user);
                password.setText(pass);
                error.setText(" ");
                username.setError(false);
                password.setError(false);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                tile.border(Theme.ORANGE);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                tile.border(Theme.BORDER);
            }
        });
        return tile;
    }

    private void attempt() {
        try {
            User user = system.login(username.getText(), new String(password.getPassword()));
            error.setText(" ");
            onLogin.accept(user);
        } catch (AuthenticationException ex) {
            error.setText(ex.getMessage());
            username.setError(true);
            password.setError(true);
            password.selectAll();
            password.requestFocusInWindow();
        }
    }

    /** Dark brand half with the orange ring motif from the slides. */
    private static final class BrandSide extends JPanel {
        private static final long serialVersionUID = 1L;

        BrandSide() {
            super(new BorderLayout());
            setBackground(Theme.INK);
            setBorder(new EmptyBorder(44, 56, 40, 40));

            JPanel brand = Ui.transparent(new BorderLayout(12, 0));
            brand.add(new JLabel(new ImageIcon(Icons.logo(44))), BorderLayout.WEST);
            JPanel bt = Ui.column(0);
            bt.add(Ui.label("The Dining Hall", Theme.serif(20f), Theme.WHITE));
            bt.add(Ui.label("RESTAURANT ORDERING & BILLING", Theme.eyebrow(10f), Theme.AMBER));
            brand.add(bt, BorderLayout.CENTER);
            add(brand, BorderLayout.NORTH);

            JPanel middle = Ui.transparent(new GridBagLayout());
            JPanel text = Ui.column(8);
            text.add(Ui.label("PROJECT  \u2022  OBJECT-ORIENTED PROGRAMMING", Theme.eyebrow(12f), Theme.AMBER));
            text.add(Ui.vgap(4));
            text.add(Ui.label("Order smarter.", Theme.serif(50f), Theme.WHITE));
            text.add(Ui.label("Bill faster.", Theme.serif(50f), Theme.WHITE));
            text.add(Ui.vgap(6));
            text.add(Ui.label("A simple, organized way to manage", Theme.sans(17f), Theme.ON_DARK_MUTED));
            text.add(Ui.label("menu items, customer orders, and bills.", Theme.sans(17f), Theme.ON_DARK_MUTED));
            JPanel holder = Ui.transparent(new BorderLayout());
            holder.add(text, BorderLayout.WEST);
            java.awt.GridBagConstraints gc = new java.awt.GridBagConstraints();
            gc.anchor = java.awt.GridBagConstraints.WEST;
            gc.weightx = 1;
            gc.fill = java.awt.GridBagConstraints.HORIZONTAL;
            middle.add(holder, gc);
            add(middle, BorderLayout.CENTER);

            JLabel footer = new JLabel("<html><span style='color:#6D9EEB'>\u201C404 Not Found\u201D</span>"
                    + "&nbsp;&nbsp;\u00B7&nbsp;&nbsp;Group 4&nbsp;&nbsp;\u00B7&nbsp;&nbsp;BIC1224</html>");
            footer.setFont(Theme.sansBold(14f));
            footer.setForeground(Theme.ON_DARK_MUTED);
            add(footer, BorderLayout.SOUTH);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.antialias(g2);
            int w = getWidth();
            int h = getHeight();
            double r = Math.min(w, h) * 0.46;
            double cx = w + r * 0.18;
            double cy = h + r * 0.12;
            g2.setColor(Theme.COCOA);
            g2.fill(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));
            g2.setColor(Theme.ORANGE);
            g2.setStroke(new BasicStroke((float) (r * 0.13)));
            g2.draw(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));
            g2.setColor(Theme.alpha(Theme.AMBER, 200));
            float[] dash = {14f, 12f};
            g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f, dash, 0f));
            double r2 = r * 1.22;
            g2.draw(new java.awt.geom.Arc2D.Double(cx - r2, cy - r2, 2 * r2, 2 * r2, 95, 80, java.awt.geom.Arc2D.OPEN));
            g2.dispose();
        }
    }
}
