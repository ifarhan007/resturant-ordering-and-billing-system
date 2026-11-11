package restaurant.ui.dialogs;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.util.Locale;

import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import restaurant.exception.RestaurantException;
import restaurant.model.Category;
import restaurant.model.MenuItem;
import restaurant.ui.AppContext;
import restaurant.ui.Theme;
import restaurant.ui.components.SegmentedControl;
import restaurant.ui.components.Toast;
import restaurant.ui.components.UIButton;
import restaurant.ui.components.UIComboBox;
import restaurant.ui.components.UITextField;
import restaurant.ui.components.Ui;
import restaurant.util.Validator;

/** Add or edit a menu item, with an error message under each invalid field. */
public final class MenuItemDialog {

    private final AppContext app;
    private final MenuItem existing;
    private final JDialog dialog;
    private boolean saved;

    private final UITextField name = new UITextField("e.g. Chicken Burger");
    private final UIComboBox<Category> category = new UIComboBox<>(Category.values());
    private final UITextField price = new UITextField("e.g. 180 or 99.50");
    private final UITextField description = new UITextField("Short description shown on the menu card");
    private final SegmentedControl availability = new SegmentedControl(new String[]{"Available", "Sold out"},
            new String[]{"check-circle", "x-circle"});
    private final JLabel nameError = error();
    private final JLabel categoryError = error();
    private final JLabel priceError = error();
    private final JLabel descriptionError = error();
    private final JLabel generalError = error();

    private MenuItemDialog(AppContext app, MenuItem existing) {
        this.app = app;
        this.existing = existing;
        dialog = Dialogs.create(app.frame(), existing == null ? "Add menu item" : "Edit menu item");
        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBackground(Theme.WHITE);
        content.setBorder(new EmptyBorder(24, 28, 22, 28));

        JPanel head = Ui.column(4);
        head.add(Ui.label(existing == null ? "NEW DISH" : "EDIT DISH  \u00B7  ID " + existing.getId(), Theme.eyebrow(11.5f), Theme.ORANGE));
        head.add(Ui.label(existing == null ? "Add a menu item" : existing.getName(), Theme.serif(26f), Theme.INK));
        content.add(head, BorderLayout.NORTH);

        JPanel form = Ui.column(4);
        form.add(field("Name", name, nameError));
        JPanel pair = Ui.transparent(new GridLayout(1, 2, 14, 0));
        pair.add(field("Category", category, categoryError));
        pair.add(field("Price (" + restaurant.util.Money.getCurrency() + ")", price, priceError));
        form.add(pair);
        form.add(field("Description", description, descriptionError));
        form.add(field("Availability", availability, new JLabel(" ")));
        form.add(generalError);
        content.add(form, BorderLayout.CENTER);

        JPanel buttons = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        UIButton cancel = new UIButton("Cancel", UIButton.Kind.SECONDARY);
        cancel.addActionListener(e -> dialog.dispose());
        UIButton save = new UIButton(existing == null ? "Add to menu" : "Save changes", "check", UIButton.Kind.PRIMARY);
        save.addActionListener(e -> save());
        buttons.add(cancel);
        buttons.add(save);
        content.add(buttons, BorderLayout.SOUTH);

        if (existing != null) {
            name.setText(existing.getName());
            category.setSelectedItem(existing.getCategory());
            price.setText(existing.getPrice().stripTrailingZeros().toPlainString());
            description.setText(existing.getDescription());
            availability.setSelectedIndex(existing.isAvailable() ? 0 : 1, false);
        }
        dialog.setContentPane(content);
        dialog.getRootPane().setDefaultButton(save);
        dialog.pack();
        dialog.setSize(new Dimension(560, dialog.getHeight()));
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(app.frame());
        SwingUtilities.invokeLater(name::requestFocusInWindow);
    }

    /** Returns true if the item was saved. */
    public static boolean open(AppContext app, MenuItem existing) {
        MenuItemDialog d = new MenuItemDialog(app, existing);
        d.dialog.setVisible(true);
        return d.saved;
    }

    private static JLabel error() {
        return Ui.label(" ", Theme.sansBold(12.5f), Theme.ERROR);
    }

    private static JComponent field(String label, JComponent input, JLabel error) {
        JPanel p = Ui.column(0);
        p.add(Ui.fieldLabel(label));
        p.add(input);
        error.setBorder(new EmptyBorder(4, 2, 4, 0));
        p.add(error);
        return p;
    }

    private void clearErrors() {
        for (JLabel l : new JLabel[]{nameError, categoryError, priceError, descriptionError, generalError}) {
            l.setText(" ");
        }
        name.setError(false);
        price.setError(false);
        description.setError(false);
    }

    private void save() {
        clearErrors();
        BigDecimal p;
        try {
            p = Validator.parsePrice(price.getText());
        } catch (RestaurantException ex) {
            priceError.setText(ex.getMessage());
            price.setError(true);
            price.requestFocusInWindow();
            return;
        }
        Category c = (Category) category.getSelectedItem();
        boolean available = availability.getSelectedIndex() == 0;
        try {
            if (existing == null) {
                MenuItem m = app.system().addMenuItem(name.getText(), c, p, description.getText(), available);
                app.toast(m.getName() + " added to the menu (ID " + m.getId() + ")", Toast.Type.SUCCESS);
            } else {
                app.system().updateMenuItem(existing.getId(), name.getText(), c, p, description.getText(), available);
                app.toast(existing.getName() + " updated", Toast.Type.SUCCESS);
            }
            saved = true;
            dialog.dispose();
        } catch (RestaurantException ex) {
            String msg = ex.getMessage();
            String lower = msg.toLowerCase(Locale.ROOT);
            if (lower.contains("description")) {
                descriptionError.setText(msg);
                description.setError(true);
            } else if (lower.contains("name") || lower.contains("already on the menu")) {
                nameError.setText(msg);
                name.setError(true);
                name.requestFocusInWindow();
            } else if (lower.contains("category")) {
                categoryError.setText(msg);
            } else if (lower.contains("price")) {
                priceError.setText(msg);
                price.setError(true);
            } else {
                generalError.setText(msg);
            }
        }
    }
}
