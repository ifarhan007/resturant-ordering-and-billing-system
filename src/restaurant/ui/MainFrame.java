package restaurant.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

import restaurant.model.Bill;
import restaurant.model.Order;
import restaurant.model.User;
import restaurant.service.ChangeType;
import restaurant.service.RestaurantSystem;
import restaurant.ui.components.Toast;
import restaurant.ui.dialogs.CheckoutDialog;
import restaurant.ui.dialogs.ReceiptDialog;
import restaurant.ui.screens.AboutScreen;
import restaurant.ui.screens.DashboardScreen;
import restaurant.ui.screens.KitchenScreen;
import restaurant.ui.screens.MenuScreen;
import restaurant.ui.screens.OrdersScreen;
import restaurant.ui.screens.PosScreen;
import restaurant.ui.screens.Screen;
import restaurant.ui.screens.SettingsScreen;
import restaurant.ui.screens.TestLabScreen;

/**
 * The main window: login page first, then the sidebar + the selected screen.
 * Implements {@link AppContext} so screens can navigate and show dialogs without knowing each other.
 */
public class MainFrame extends JFrame implements AppContext {

    private static final long serialVersionUID = 1L;

    private final transient RestaurantSystem system;
    private final CardLayout rootCards = new CardLayout();
    private final JPanel root = new JPanel(rootCards);
    private final CardLayout screenCards = new CardLayout();
    private final JPanel screenHost = new JPanel(screenCards);
    private final Map<String, Screen> screens = new LinkedHashMap<>();
    private final Sidebar sidebar;
    private final LoginPanel login;
    private String current;

    public MainFrame(RestaurantSystem system) {
        super("Restaurant Ordering & Billing System \u2014 The Dining Hall");
        this.system = system;
        setIconImages(Arrays.asList(Icons.logo(16), Icons.logo(32), Icons.logo(64), Icons.logo(128)));
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                MainFrame.this.system.saveAll();
                dispose();
                System.exit(0);
            }
        });

        login = new LoginPanel(system, this::onLogin);
        sidebar = new Sidebar(this::navigate, this::logout);

        register(new DashboardScreen(this), "dashboard");
        register(new PosScreen(this), "pos");
        register(new KitchenScreen(this), "kitchen");
        register(new OrdersScreen(this), "orders");
        register(new MenuScreen(this), "menu");
        register(new SettingsScreen(this), "settings");
        register(new TestLabScreen(this), "tests");
        register(new AboutScreen(this), "about");

        sidebar.addSection("OPERATIONS");
        sidebar.addItem("dashboard", "Dashboard", "grid", "Ctrl+1");
        sidebar.addItem("pos", "New Order", "cart", "Ctrl+2");
        sidebar.addItem("kitchen", "Kitchen Queue", "flame", "Ctrl+3");
        sidebar.addItem("orders", "Orders & Billing", "receipt", "Ctrl+4");
        sidebar.addSection("MANAGEMENT");
        sidebar.addItem("menu", "Menu Manager", "book", "Ctrl+5");
        sidebar.addItem("settings", "Settings", "gear", "Ctrl+6");
        sidebar.addSection("PROJECT");
        sidebar.addItem("tests", "Test Lab", "flask", "Ctrl+7");
        sidebar.addItem("about", "About & Team", "users", "Ctrl+8");

        JPanel appPanel = new JPanel(new BorderLayout());
        appPanel.add(sidebar, BorderLayout.WEST);
        appPanel.add(screenHost, BorderLayout.CENTER);
        root.add(login, "login");
        root.add(appPanel, "app");
        setContentPane(root);
        installShortcuts();

        system.addListener(type -> SwingUtilities.invokeLater(() -> onDataChanged(type)));

        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setMinimumSize(new Dimension(Math.min(1180, screen.width), Math.min(720, screen.height)));
        setSize(Math.min(1400, screen.width - 40), Math.min(880, screen.height - 40));
        setLocationRelativeTo(null);
        rootCards.show(root, "login");
        login.reset();
    }

    private void register(Screen screen, String key) {
        screens.put(key, screen);
        screenHost.add(screen, key);
    }

    private void installShortcuts() {
        String[] keys = {"dashboard", "pos", "kitchen", "orders", "menu", "settings", "tests", "about"};
        JComponent rp = getRootPane();
        for (int i = 0; i < keys.length; i++) {
            final String key = keys[i];
            String name = "nav-" + key;
            rp.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                    .put(KeyStroke.getKeyStroke(KeyEvent.VK_1 + i, InputEvent.CTRL_DOWN_MASK), name);
            rp.getActionMap().put(name, new javax.swing.AbstractAction() {
                private static final long serialVersionUID = 1L;

                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    if (system.getCurrentUser() != null) {
                        navigate(key);
                    }
                }
            });
        }
        rp.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK), "nav-pos");
    }

    private void onLogin(User user) {
        sidebar.setUser(user);
        updateBadges();
        rootCards.show(root, "app");
        navigate("dashboard");
        toast("Signed in as " + user.getDisplayName() + " (" + user.getRole() + ")", Toast.Type.SUCCESS);
        if (system.getLastSaveError() != null) {
            toast(system.getLastSaveError(), Toast.Type.ERROR);
        }
    }

    private void logout() {
        system.logout();
        rootCards.show(root, "login");
        login.reset();
    }

    private void onDataChanged(ChangeType type) {
        for (Screen s : screens.values()) {
            s.dataChanged(type);
        }
        updateBadges();
        if (system.getLastSaveError() != null && type != ChangeType.SESSION) {
            toast(system.getLastSaveError(), Toast.Type.ERROR);
        }
    }

    private void updateBadges() {
        sidebar.setCount("kitchen", system.getOrders().getQueueSize());
        sidebar.setCount("orders", system.getOrders().getUnpaidCount());
    }

    // ================================================================ AppContext

    @Override
    public RestaurantSystem system() {
        return system;
    }

    @Override
    public JFrame frame() {
        return this;
    }

    @Override
    public void navigate(String key) {
        Screen s = screens.get(key);
        if (s == null) {
            return;
        }
        current = key;
        screenCards.show(screenHost, key);
        sidebar.setActive(key);
        s.onShow();
    }

    public String getCurrentScreen() {
        return current;
    }

    public Screen getScreen(String key) {
        return screens.get(key);
    }

    @Override
    public void toast(String message, Toast.Type type) {
        Toast.show(getRootPane(), message, type);
    }

    @Override
    public Bill checkout(Order order) {
        return CheckoutDialog.open(this, order);
    }

    @Override
    public void showReceipt(Order order) {
        ReceiptDialog.open(this, order);
    }

    @Override
    public void showOrder(Order order) {
        navigate("orders");
        ((OrdersScreen) screens.get("orders")).select(order);
    }
}
