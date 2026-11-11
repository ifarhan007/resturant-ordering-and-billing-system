package restaurant.ui.dialogs;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.TreeSet;

import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import restaurant.exception.RestaurantException;
import restaurant.model.Bill;
import restaurant.model.CardPayment;
import restaurant.model.CashPayment;
import restaurant.model.Discount;
import restaurant.model.FlatDiscount;
import restaurant.model.MobilePayment;
import restaurant.model.NoDiscount;
import restaurant.model.Order;
import restaurant.model.OrderItem;
import restaurant.model.Payment;
import restaurant.model.PercentageDiscount;
import restaurant.model.PromoCodes;
import restaurant.ui.AppContext;
import restaurant.ui.Theme;
import restaurant.ui.components.Chip;
import restaurant.ui.components.ColumnLayout;
import restaurant.ui.components.RoundedPanel;
import restaurant.ui.components.RowLayout;
import restaurant.ui.components.ScrollablePanel;
import restaurant.ui.components.SegmentedControl;
import restaurant.ui.components.Toast;
import restaurant.ui.components.UIButton;
import restaurant.ui.components.UIComboBox;
import restaurant.ui.components.UITextField;
import restaurant.ui.components.Ui;
import restaurant.util.Money;
import restaurant.util.Validator;

/**
 * Step 3 and 4 of the demo scenario: review the order, apply a discount, take the payment and
 * generate the final bill. Totals update live as the discount changes.
 */
public final class CheckoutDialog {

    private final AppContext app;
    private final Order order;
    private final JDialog dialog;
    private Discount discount = NoDiscount.INSTANCE;
    private Bill result;

    private final SegmentedControl discountType = new SegmentedControl("None", "Percent", "Amount", "Promo code");
    private final UITextField discountField = new UITextField("");
    private final UIButton applyButton = new UIButton("Apply", UIButton.Kind.SECONDARY);
    private final JLabel discountMessage = Ui.label(" ", Theme.sansBold(13f), Theme.GREEN);

    private final SegmentedControl payType = new SegmentedControl(new String[]{"Cash", "Card", "Mobile"},
            new String[]{"cash", "card", "phone"});
    private final CardLayout payCards = new CardLayout();
    private final JPanel payHost = new JPanel(payCards);
    private final UITextField cashField = new UITextField("Amount received", "cash");
    private final JPanel quickCash = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 8, 0));
    private final JLabel changeLabel = Ui.label(" ", Theme.serif(20f), Theme.GREEN);
    private final UITextField cardField = new UITextField("Last 4 digits of the card", "card");
    private final UIComboBox<String> providerBox = new UIComboBox<>(MobilePayment.PROVIDERS);
    private final UITextField txnField = new UITextField("Transaction ID, e.g. 8N7A6D5C4B", "hash");
    private final JLabel payError = Ui.label(" ", Theme.sansBold(13f), Theme.ERROR);

    private final JLabel subtotalV = value();
    private final JLabel serviceL = label("");
    private final JLabel serviceV = value();
    private final JLabel discountL = label("");
    private final JLabel discountV = value();
    private final JLabel vatL = label("");
    private final JLabel vatV = value();
    private final JPanel serviceRow = row(serviceL, serviceV);
    private final JPanel discountRow = row(discountL, discountV);
    private final JPanel vatRow = row(vatL, vatV);
    private final JLabel totalV = Ui.label("", Theme.serif(26f), Theme.WHITE);

    private CheckoutDialog(AppContext app, Order order) {
        this.app = app;
        this.order = order;
        dialog = Dialogs.create(app.frame(), "Review & bill \u2014 Order " + order.getDisplayNumber());
        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setBackground(Theme.WHITE);
        content.setBorder(new EmptyBorder(24, 28, 22, 28));

        JPanel head = Ui.column(4);
        head.add(Ui.label("STEP 3  \u00B7  REVIEW ORDER  \u2192  STEP 4  \u00B7  GENERATE FINAL BILL", Theme.eyebrow(11.5f), Theme.ORANGE));
        head.add(Ui.label("Order " + order.getDisplayNumber() + "  \u00B7  " + order.getTableLabel(), Theme.serif(27f), Theme.INK));
        String who = order.getCustomerName().isEmpty() ? "" : "  \u00B7  Customer: " + order.getCustomerName();
        head.add(Ui.label(Ui.plural(order.getTotalQuantity(), "item") + who + "  \u00B7  " + order.getKitchenStatus(), Theme.sans(14.5f), Theme.SLATE));
        content.add(head, BorderLayout.NORTH);

        JPanel columns = Ui.transparent(new GridLayout(1, 2, 26, 0));
        columns.add(summaryPanel());
        columns.add(paymentPanel());
        content.add(columns, BorderLayout.CENTER);

        JPanel footer = Ui.transparent(new BorderLayout());
        JLabel note = Ui.label("Calculated with BigDecimal: subtotal \u2192 service \u2192 discount \u2192 VAT", Theme.sans(12.5f), Theme.MUTED);
        footer.add(note, BorderLayout.WEST);
        JPanel buttons = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        UIButton cancel = new UIButton("Cancel", UIButton.Kind.SECONDARY);
        cancel.addActionListener(e -> dialog.dispose());
        UIButton generate = new UIButton("Generate final bill", "check", UIButton.Kind.PRIMARY).large();
        generate.addActionListener(e -> generate());
        buttons.add(cancel);
        buttons.add(generate);
        footer.add(buttons, BorderLayout.EAST);
        content.add(footer, BorderLayout.SOUTH);

        dialog.setContentPane(content);
        dialog.getRootPane().setDefaultButton(generate);
        dialog.setSize(980, 690);
        dialog.setMinimumSize(new Dimension(900, 620));
        dialog.setLocationRelativeTo(app.frame());
        updateTotals();
        SwingUtilities.invokeLater(cashField::requestFocusInWindow);
    }

    /** Shows the dialog; returns the bill if the order was paid, otherwise null. */
    public static Bill open(AppContext app, Order order) {
        CheckoutDialog d = new CheckoutDialog(app, order);
        d.dialog.setVisible(true);
        return d.result;
    }

    // ================================================================ left: summary

    private JComponent summaryPanel() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 12), new Color(0xF6F6F8)).radius(16);
        card.border(Theme.BORDER).padding(18, 20, 18, 20);
        card.add(Ui.eyebrow("ORDER SUMMARY", Theme.SLATE), BorderLayout.NORTH);
        ScrollablePanel items = new ScrollablePanel(new ColumnLayout(0));
        for (OrderItem i : order.getItems()) {
            JPanel r = Ui.transparent(new BorderLayout(10, 0));
            r.setBorder(new EmptyBorder(7, 0, 7, 0));
            JLabel name = Ui.label("<html><b style='color:#E4572E'>" + i.getQuantity() + " \u00D7</b>&nbsp; "
                    + escape(i.getName()) + "</html>", Theme.sans(14.5f), Theme.INK);
            r.add(name, BorderLayout.CENTER);
            JLabel unit = Ui.label("@ " + Money.plain(i.getUnitPrice()), Theme.sans(12.5f), Theme.MUTED);
            JLabel amt = Ui.label(Money.plain(i.getLineTotal()), Theme.sansBold(14.5f), Theme.INK);
            amt.setHorizontalAlignment(JLabel.RIGHT);
            amt.setPreferredSize(new Dimension(70, 20));
            JPanel right = Ui.transparent(new RowLayout(10));
            right.add(unit);
            right.add(amt);
            r.add(right, BorderLayout.EAST);
            items.add(r);
        }
        card.add(Ui.scroll(items, new Color(0xF6F6F8)), BorderLayout.CENTER);
        JPanel totals = Ui.column(7);
        totals.add(new restaurant.ui.screens.Separators.Dashed());
        totals.add(row(label("Subtotal"), subtotalV));
        totals.add(serviceRow);
        totals.add(discountRow);
        totals.add(vatRow);
        RoundedPanel totalBar = new RoundedPanel(new BorderLayout(), Theme.ORANGE).radius(14);
        totalBar.padding(10, 18, 10, 18);
        totalBar.add(Ui.label("TOTAL", Theme.tracked(Theme.sansBold(14f), 0.14f), Theme.WHITE), BorderLayout.WEST);
        totalBar.add(totalV, BorderLayout.EAST);
        totals.add(Ui.vgap(2));
        totals.add(totalBar);
        card.add(totals, BorderLayout.SOUTH);
        return card;
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static JLabel label(String text) {
        return Ui.label(text, Theme.sans(14.5f), Theme.SLATE);
    }

    private static JLabel value() {
        JLabel l = Ui.label("", Theme.sansBold(14.5f), Theme.INK);
        l.setHorizontalAlignment(JLabel.RIGHT);
        return l;
    }

    private static JPanel row(JLabel l, JLabel v) {
        JPanel r = Ui.transparent(new BorderLayout());
        r.add(l, BorderLayout.WEST);
        r.add(v, BorderLayout.EAST);
        return r;
    }

    // ================================================================ right: discount + payment

    private JComponent paymentPanel() {
        JPanel p = Ui.column(10);
        p.add(Ui.eyebrow("DISCOUNT", Theme.SLATE));
        p.add(discountType);
        JPanel dRow = Ui.transparent(new RowLayout(10));
        dRow.add(discountField, RowLayout.GROW);
        dRow.add(applyButton);
        p.add(dRow);
        p.add(discountMessage);
        JLabel codes = Ui.label("Promo codes: " + String.join("  \u00B7  ", PromoCodes.all().keySet()), Theme.sans(12.5f), Theme.MUTED);
        p.add(codes);
        p.add(Ui.vgap(6));
        p.add(Ui.eyebrow("PAYMENT METHOD", Theme.SLATE));
        p.add(payType);

        JPanel cash = Ui.column(10);
        cash.add(cashField);
        cash.add(quickCash);
        cash.add(changeLabel);
        JPanel card = Ui.column(10);
        card.add(cardField);
        card.add(Ui.label("Only the last 4 digits are stored \u2014 never the full card number.", Theme.sans(12.5f), Theme.MUTED));
        JPanel mobile = Ui.column(10);
        mobile.add(providerBox);
        mobile.add(txnField);
        payHost.setOpaque(false);
        payHost.add(cash, "cash");
        payHost.add(card, "card");
        payHost.add(mobile, "mobile");
        p.add(payHost);
        p.add(payError);

        discountField.setEnabled(false);
        applyButton.setEnabled(false);
        discountType.setOnChange(i -> {
            discount = NoDiscount.INSTANCE;
            discountField.setText("");
            discountField.setError(false);
            discountField.setEnabled(i != 0);
            applyButton.setEnabled(i != 0);
            discountField.setPlaceholder(i == 1 ? "Percentage, e.g. 10" : i == 2 ? "Amount in " + Money.getCurrency() + ", e.g. 50"
                    : i == 3 ? "Code, e.g. WELCOME10" : "");
            discountMessage.setText(" ");
            updateTotals();
            if (i != 0) {
                discountField.requestFocusInWindow();
            }
        });
        applyButton.addActionListener(e -> applyDiscount());
        discountField.addActionListener(e -> applyDiscount());

        payType.setOnChange(i -> {
            payCards.show(payHost, i == 0 ? "cash" : i == 1 ? "card" : "mobile");
            payError.setText(" ");
            (i == 0 ? cashField : i == 1 ? cardField : txnField).requestFocusInWindow();
        });
        cashField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateChange();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateChange();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateChange();
            }
        });
        return p;
    }

    private void applyDiscount() {
        try {
            String text = discountField.getText();
            switch (discountType.getSelectedIndex()) {
                case 1:
                    discount = new PercentageDiscount(Validator.parsePercent(text, "Discount", new BigDecimal("0.01"), new BigDecimal("100")));
                    break;
                case 2:
                    discount = new FlatDiscount(Validator.parseMoney(text, "Discount amount"));
                    break;
                case 3:
                    discount = PromoCodes.redeem(text);
                    break;
                default:
                    discount = NoDiscount.INSTANCE;
            }
            discountField.setError(false);
            Bill preview = app.system().previewBill(order, discount);
            discountMessage.setForeground(Theme.GREEN);
            discountMessage.setText("Applied: " + discount.getLabel() + "  (\u2212" + Money.format(preview.getDiscountAmount()) + ")");
        } catch (RestaurantException ex) {
            discount = NoDiscount.INSTANCE;
            discountField.setError(true);
            discountMessage.setForeground(Theme.ERROR);
            discountMessage.setText(ex.getMessage());
        }
        updateTotals();
    }

    private void updateTotals() {
        Bill b = app.system().previewBill(order, discount);
        subtotalV.setText(Money.format(b.getSubtotal()));
        serviceL.setText("Service charge " + pct(b.getServicePercent()));
        serviceV.setText("+" + Money.format(b.getServiceCharge()));
        serviceRow.setVisible(b.getServicePercent().signum() > 0);
        discountL.setText("Discount \u00B7 " + b.getDiscount().getLabel());
        discountV.setText("\u2212" + Money.format(b.getDiscountAmount()));
        discountV.setForeground(Theme.GREEN);
        discountRow.setVisible(b.hasDiscount());
        vatL.setText("VAT " + pct(b.getVatPercent()));
        vatV.setText("+" + Money.format(b.getVat()));
        vatRow.setVisible(b.getVatPercent().signum() > 0);
        totalV.setText(Money.format(b.getTotal()));
        rebuildQuickCash(b.getTotal());
        updateChange();
        dialog.getContentPane().revalidate();
    }

    private static String pct(BigDecimal p) {
        return p.stripTrailingZeros().toPlainString() + "%";
    }

    private void rebuildQuickCash(BigDecimal total) {
        quickCash.removeAll();
        TreeSet<BigDecimal> amounts = new TreeSet<>();
        amounts.add(total);
        for (int step : new int[]{100, 500, 1000}) {
            BigDecimal s = BigDecimal.valueOf(step);
            amounts.add(total.divide(s, 0, RoundingMode.CEILING).multiply(s).setScale(2));
        }
        boolean first = true;
        for (BigDecimal a : amounts) {
            Chip chip = new Chip(first ? "Exact " + Money.plain(a) : Money.plain(a));
            chip.addActionListener(e -> cashField.setText(a.stripTrailingZeros().toPlainString()));
            quickCash.add(chip);
            first = false;
        }
        quickCash.revalidate();
        quickCash.repaint();
    }

    private void updateChange() {
        String text = cashField.getText().trim();
        cashField.setError(false);
        if (text.isEmpty()) {
            changeLabel.setText(" ");
            return;
        }
        try {
            BigDecimal cash = Validator.parseMoney(text, "Cash received");
            BigDecimal total = app.system().previewBill(order, discount).getTotal();
            BigDecimal diff = cash.subtract(total);
            if (diff.signum() >= 0) {
                changeLabel.setForeground(Theme.GREEN);
                changeLabel.setText("Change to return: " + Money.format(diff));
            } else {
                changeLabel.setForeground(Theme.ERROR);
                changeLabel.setText("Short by " + Money.format(diff.negate()));
            }
        } catch (RestaurantException ex) {
            changeLabel.setForeground(Theme.ERROR);
            changeLabel.setText(" ");
        }
    }

    private void generate() {
        payError.setText(" ");
        cashField.setError(false);
        cardField.setError(false);
        txnField.setError(false);
        Payment payment;
        try {
            switch (payType.getSelectedIndex()) {
                case 0:
                    payment = new CashPayment(Validator.parseMoney(cashField.getText(), "Cash received"));
                    break;
                case 1:
                    payment = new CardPayment(cardField.getText());
                    break;
                default:
                    payment = new MobilePayment((String) providerBox.getSelectedItem(), txnField.getText());
            }
            result = app.system().checkout(order, discount, payment);
            app.toast("Bill generated for order " + order.getDisplayNumber() + " \u2014 " + Money.format(result.getTotal()),
                    Toast.Type.SUCCESS);
            dialog.dispose();
        } catch (RestaurantException ex) {
            payError.setText(ex.getMessage());
            (payType.getSelectedIndex() == 0 ? cashField : payType.getSelectedIndex() == 1 ? cardField : txnField).setError(true);
        }
    }
}
