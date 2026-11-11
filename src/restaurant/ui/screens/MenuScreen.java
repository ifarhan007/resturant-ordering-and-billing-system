package restaurant.ui.screens;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;

import restaurant.exception.RestaurantException;
import restaurant.model.Category;
import restaurant.model.MenuItem;
import restaurant.service.MenuManager;
import restaurant.service.MenuSort;
import restaurant.ui.AppContext;
import restaurant.ui.Icons;
import restaurant.ui.Theme;
import restaurant.ui.components.Badge;
import restaurant.ui.components.RoundedPanel;
import restaurant.ui.components.RowLayout;
import restaurant.ui.components.ScreenHeader;
import restaurant.ui.components.SegmentedControl;
import restaurant.ui.components.Toast;
import restaurant.ui.components.UIButton;
import restaurant.ui.components.UIComboBox;
import restaurant.ui.components.UITable;
import restaurant.ui.components.UITextField;
import restaurant.ui.components.Ui;
import restaurant.ui.dialogs.Dialogs;
import restaurant.ui.dialogs.MenuItemDialog;
import restaurant.util.Money;
import restaurant.util.SearchResult;

/**
 * Menu management: create, view, update and remove items. The search box can use linear
 * search (contains) or binary search (starts with) and shows how many comparisons it took.
 */
public class MenuScreen extends Screen {

    private static final long serialVersionUID = 1L;

    private final UITextField search = new UITextField("Search the menu by name", "search");
    private final SegmentedControl mode = new SegmentedControl("Contains \u00B7 O(n)", "Starts with \u00B7 O(log n)");
    private final UIComboBox<String> categoryBox;
    private final UIComboBox<MenuSort> sortBox = new UIComboBox<>(MenuSort.values());
    private final JLabel algoInfo = Ui.label("", Theme.sans(13.5f), Theme.INK);
    private final MenuModel model = new MenuModel();
    private final UITable table = new UITable(model);
    private final UIButton addButton = new UIButton("Add item", "plus", UIButton.Kind.PRIMARY);
    private final UIButton editButton = new UIButton("Edit", "edit", UIButton.Kind.SECONDARY).small();
    private final UIButton toggleButton = new UIButton("Mark sold out", "x-circle", UIButton.Kind.SECONDARY).small();
    private final UIButton deleteButton = new UIButton("Delete", "trash", UIButton.Kind.DANGER).small();
    private final RoundedPanel readOnly;

    public MenuScreen(AppContext app) {
        super(app);
        ScreenHeader header = new ScreenHeader("05  /  Menu manager", "Menu manager",
                "Create, view, update and remove dishes \u2014 stored in a HashMap<Integer, MenuItem> for O(1) lookup.");
        addButton.addActionListener(e -> add());
        header.getActions().add(addButton);
        add(header, BorderLayout.NORTH);

        String[] cats = new String[Category.values().length + 1];
        cats[0] = "All categories";
        for (int i = 0; i < Category.values().length; i++) {
            cats[i + 1] = Category.values()[i].getDisplayName();
        }
        categoryBox = new UIComboBox<>(cats);

        JPanel top = Ui.column(10);
        top.setBorder(new EmptyBorder(0, 10, 0, 10));
        JPanel row1 = Ui.transparent(new RowLayout(10));
        row1.add(search, RowLayout.GROW);
        mode.setPreferredSize(new Dimension(330, 40));
        row1.add(mode);
        categoryBox.setPreferredSize(new Dimension(200, 40));
        row1.add(categoryBox);
        sortBox.setPreferredSize(new Dimension(190, 40));
        row1.add(sortBox);
        top.add(row1);

        JPanel row2 = Ui.transparent(new BorderLayout(10, 0));
        RoundedPanel info = new RoundedPanel(new BorderLayout(), Theme.ORANGE_SOFT).radius(10);
        info.padding(8, 12, 8, 14);
        algoInfo.setIcon(Icons.get("code", 16, Theme.ORANGE));
        algoInfo.setIconTextGap(8);
        info.add(algoInfo);
        JPanel infoHolder = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        infoHolder.add(info);
        row2.add(infoHolder, BorderLayout.CENTER);
        JPanel actions = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.add(editButton);
        actions.add(toggleButton);
        actions.add(deleteButton);
        row2.add(actions, BorderLayout.EAST);
        top.add(row2);

        readOnly = new RoundedPanel(new BorderLayout(), Theme.AMBER_SOFT).radius(10);
        readOnly.padding(9, 14, 9, 14);
        JLabel ro = Ui.label("Read-only: you are signed in as staff. Sign in as a manager to change the menu.",
                Theme.sansBold(13.5f), Theme.AMBER_TEXT);
        ro.setIcon(Icons.get("lock", 16, Theme.AMBER_TEXT));
        ro.setIconTextGap(8);
        readOnly.add(ro);
        top.add(readOnly);

        JPanel center = Ui.transparent(new BorderLayout(0, 12));
        center.add(top, BorderLayout.NORTH);
        table.setColumnWidths(60, 220, 190, 100, 120, 0);
        table.getColumnModel().getColumn(0).setCellRenderer(new UITable.TextRenderer(SwingConstants.LEFT, false).color(Theme.SLATE));
        table.getColumnModel().getColumn(1).setCellRenderer(new UITable.TextRenderer(SwingConstants.LEFT, true));
        table.getColumnModel().getColumn(2).setCellRenderer(new UITable.CategoryRenderer());
        table.getColumnModel().getColumn(3).setCellRenderer(new UITable.TextRenderer(SwingConstants.RIGHT, true));
        table.getColumnModel().getColumn(4).setCellRenderer(new UITable.BadgeRenderer(v -> Boolean.TRUE.equals(v)
                ? new Badge("Available", Theme.GREEN, Theme.GREEN_SOFT) : new Badge("Sold out", Theme.SLATE, Theme.CLOUD)));
        table.getColumnModel().getColumn(5).setCellRenderer(new UITable.TextRenderer(SwingConstants.LEFT, false).color(Theme.SLATE));
        table.getSelectionModel().addListSelectionListener(e -> updateButtons());
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    edit();
                }
            }
        });
        center.add(UITable.inCard(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        editButton.addActionListener(e -> edit());
        toggleButton.addActionListener(e -> toggle());
        deleteButton.addActionListener(e -> delete());
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refresh();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refresh();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refresh();
            }
        });
        mode.setOnChange(i -> refresh());
        categoryBox.addActionListener(e -> refresh());
        sortBox.addActionListener(e -> refresh());
    }

    private MenuItem selectedItem() {
        int r = table.getSelectedRow();
        return r >= 0 ? model.rows.get(r) : null;
    }

    private void updateButtons() {
        boolean manager = app.system().canManageMenu();
        MenuItem m = selectedItem();
        addButton.setEnabled(manager);
        editButton.setEnabled(manager && m != null);
        toggleButton.setEnabled(manager && m != null);
        deleteButton.setEnabled(manager && m != null);
        toggleButton.setText(m != null && !m.isAvailable() ? "Mark available" : "Mark sold out");
        toggleButton.setIconName(m != null && !m.isAvailable() ? "check-circle" : "x-circle");
        readOnly.setVisible(!manager);
    }

    @Override
    public void refresh() {
        MenuManager menu = app.system().getMenu();
        MenuItem keep = selectedItem();
        MenuSort sort = (MenuSort) sortBox.getSelectedItem();
        List<MenuItem> sorted = menu.sorted(sort);
        String q = search.getText().trim();
        Set<Integer> hits = null;
        String info;
        if (q.isEmpty()) {
            info = "Showing all " + menu.size() + " items, sorted by \u201C" + sort + "\u201D with merge sort \u00B7 O(n log n)";
        } else {
            SearchResult<MenuItem> r = mode.getSelectedIndex() == 0 ? menu.searchContains(q) : menu.searchPrefix(q);
            hits = new HashSet<>();
            for (MenuItem m : r.getMatches()) {
                hits.add(m.getId());
            }
            info = r.summary() + "  \u00B7  " + r.getMatches().size() + (r.getMatches().size() == 1 ? " match" : " matches");
        }
        int catIndex = categoryBox.getSelectedIndex();
        Category cat = catIndex <= 0 ? null : Category.values()[catIndex - 1];
        List<MenuItem> rows = new ArrayList<>();
        for (MenuItem m : sorted) {
            if ((hits == null || hits.contains(m.getId())) && (cat == null || m.getCategory() == cat)) {
                rows.add(m);
            }
        }
        algoInfo.setText(info);
        model.setRows(rows);
        int idx = keep == null ? -1 : rows.indexOf(keep);
        if (idx >= 0) {
            table.setRowSelectionInterval(idx, idx);
        }
        updateButtons();
    }

    private void add() {
        MenuItemDialog.open(app, null);
    }

    private void edit() {
        MenuItem m = selectedItem();
        if (m != null && app.system().canManageMenu()) {
            MenuItemDialog.open(app, m);
        }
    }

    private void toggle() {
        MenuItem m = selectedItem();
        if (m == null) {
            return;
        }
        try {
            app.system().setItemAvailable(m.getId(), !m.isAvailable());
            app.toast(m.getName() + (m.isAvailable() ? " is available again" : " marked as sold out"), Toast.Type.SUCCESS);
        } catch (RestaurantException ex) {
            app.toast(ex.getMessage(), Toast.Type.ERROR);
        }
    }

    private void delete() {
        MenuItem m = selectedItem();
        if (m == null) {
            return;
        }
        if (Dialogs.confirm(app.frame(), "Delete " + m.getName() + "?",
                "It will be removed from the menu. Orders that already contain it keep their copy of the item.",
                "Delete item", true)) {
            try {
                app.system().removeMenuItem(m.getId());
                app.toast(m.getName() + " removed from the menu", Toast.Type.SUCCESS);
            } catch (RestaurantException ex) {
                app.toast(ex.getMessage(), Toast.Type.ERROR);
            }
        }
    }

    /** Table model over the visible menu items. */
    private static final class MenuModel extends AbstractTableModel {
        private static final long serialVersionUID = 1L;
        private final String[] columns = {"ID", "Name", "Category", "Price", "Status", "Description"};
        private List<MenuItem> rows = new ArrayList<>();

        void setRows(List<MenuItem> rows) {
            this.rows = rows;
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return rows.size();
        }

        @Override
        public int getColumnCount() {
            return columns.length;
        }

        @Override
        public String getColumnName(int c) {
            return columns[c];
        }

        @Override
        public Object getValueAt(int r, int c) {
            MenuItem m = rows.get(r);
            switch (c) {
                case 0:
                    return "#" + m.getId();
                case 1:
                    return m.getName();
                case 2:
                    return m.getCategory();
                case 3:
                    return Money.format(m.getPrice());
                case 4:
                    return m.isAvailable();
                default:
                    return m.getDescription();
            }
        }
    }
}
