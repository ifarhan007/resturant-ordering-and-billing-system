package restaurant.ui.components;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import restaurant.exception.InvalidInputException;
import restaurant.model.OrderItem;
import restaurant.ui.Theme;
import restaurant.util.Validator;

/** [-] 2 [+]  - the quantity can also be typed directly (validated 1..99). */
public class QuantityStepper extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JTextField field = new JTextField();
    private int value;

    public QuantityStepper(int value, IntConsumer onChange, Consumer<String> onError) {
        super(new RowLayout(2));
        this.value = value;
        setOpaque(false);
        setBorder(new EmptyBorder(2, 2, 2, 2));
        IconButton minus = new IconButton("minus", 26, Theme.INK, Theme.WHITE, "Decrease");
        IconButton plus = new IconButton("plus", 26, Theme.INK, Theme.WHITE, "Increase");
        minus.setEnabled(value > OrderItem.MIN_QUANTITY);
        field.setText(String.valueOf(value));
        field.setHorizontalAlignment(JTextField.CENTER);
        field.setFont(Theme.sansBold(14f));
        field.setForeground(Theme.INK);
        field.setOpaque(false);
        field.setBorder(new EmptyBorder(0, 0, 0, 0));
        field.setPreferredSize(new Dimension(30, 26));
        field.setToolTipText("Type a quantity (1-99) and press Enter");
        minus.addActionListener(e -> onChange.accept(this.value - 1));
        plus.addActionListener(e -> {
            if (this.value >= OrderItem.MAX_QUANTITY) {
                onError.accept("Quantity must be between 1 and " + OrderItem.MAX_QUANTITY);
            } else {
                onChange.accept(this.value + 1);
            }
        });
        Runnable commit = () -> {
            try {
                int q = Validator.parseQuantity(field.getText());
                if (q != this.value) {
                    onChange.accept(q);
                }
            } catch (InvalidInputException ex) {
                field.setText(String.valueOf(this.value));
                onError.accept(ex.getMessage());
            }
        };
        field.addActionListener(e -> commit.run());
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                if (!field.getText().equals(String.valueOf(QuantityStepper.this.value))) {
                    commit.run();
                }
            }

            @Override
            public void focusGained(FocusEvent e) {
                field.selectAll();
            }
        });
        add(minus);
        add(field);
        add(plus);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        g2.setColor(new Color(0xF1F2F4));
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));
        g2.dispose();
    }
}
