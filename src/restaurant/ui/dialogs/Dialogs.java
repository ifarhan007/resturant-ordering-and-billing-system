package restaurant.ui.dialogs;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;

import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import restaurant.ui.Theme;
import restaurant.ui.components.IconCircle;
import restaurant.ui.components.UIButton;
import restaurant.ui.components.Ui;

/** Styled confirmation dialog and shared dialog helpers. */
public final class Dialogs {

    private Dialogs() {
    }

    /** Creates a modal dialog with a white background and ESC-to-close. */
    public static JDialog create(Component parent, String title) {
        Window owner = parent instanceof Window ? (Window) parent : SwingUtilities.getWindowAncestor(parent);
        JDialog d = new JDialog(owner, title, JDialog.ModalityType.APPLICATION_MODAL);
        d.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        d.getContentPane().setBackground(Theme.WHITE);
        d.getRootPane().registerKeyboardAction(e -> d.dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        return d;
    }

    /** Asks a yes/no question. Returns true if the user confirmed. */
    public static boolean confirm(Component parent, String title, String message, String confirmText, boolean danger) {
        JDialog d = create(parent, title);
        final boolean[] result = {false};
        JPanel content = new JPanel(new BorderLayout(18, 0));
        content.setBackground(Theme.WHITE);
        content.setBorder(new EmptyBorder(26, 26, 22, 28));
        Color accent = danger ? Theme.ERROR : Theme.ORANGE;
        JPanel iconHolder = Ui.transparent(new BorderLayout());
        iconHolder.add(IconCircle.icon(danger ? "trash" : "alert", 46, Theme.mix(accent, Theme.WHITE, 0.86), accent), BorderLayout.NORTH);
        content.add(iconHolder, BorderLayout.WEST);
        JPanel text = Ui.column(8);
        text.add(Ui.label(title, Theme.serif(21f), Theme.INK));
        javax.swing.JTextArea msg = Ui.wrap(message, Theme.sans(14.5f), Theme.SLATE);
        msg.setColumns(30);
        text.add(msg);
        content.add(text, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.setBorder(new EmptyBorder(22, 0, 0, 0));
        UIButton cancel = new UIButton("Cancel", UIButton.Kind.SECONDARY);
        UIButton ok = new UIButton(confirmText, danger ? UIButton.Kind.DANGER : UIButton.Kind.PRIMARY);
        cancel.addActionListener(e -> d.dispose());
        ok.addActionListener(e -> {
            result[0] = true;
            d.dispose();
        });
        buttons.add(cancel);
        buttons.add(ok);
        content.add(buttons, BorderLayout.SOUTH);
        d.setContentPane(content);
        d.getRootPane().setDefaultButton(ok);
        d.pack();
        d.setSize(Math.max(460, d.getWidth()), d.getHeight());
        d.setResizable(false);
        d.setLocationRelativeTo(d.getOwner());
        d.setVisible(true);
        return result[0];
    }
}
