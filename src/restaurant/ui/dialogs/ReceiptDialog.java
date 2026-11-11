package restaurant.ui.dialogs;

import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.FlowLayout;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagLayout;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.File;
import java.io.IOException;

import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import restaurant.model.Bill;
import restaurant.model.Order;
import restaurant.ui.AppContext;
import restaurant.ui.Theme;
import restaurant.ui.components.IconCircle;
import restaurant.ui.components.ReceiptView;
import restaurant.ui.components.Toast;
import restaurant.ui.components.UIButton;
import restaurant.ui.components.Ui;
import restaurant.util.Money;

/** Shows the final receipt with Print and Save-as-text options. */
public final class ReceiptDialog {

    private ReceiptDialog() {
    }

    public static void open(AppContext app, Order order) {
        JDialog d = Dialogs.create(app.frame(), "Receipt \u2014 Order " + order.getDisplayNumber());
        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(Theme.CLOUD);
        content.setBorder(new EmptyBorder(22, 24, 20, 24));

        Bill bill = order.getBill();
        boolean paid = bill != null;
        JPanel head = Ui.transparent(new BorderLayout(14, 0));
        head.add(IconCircle.icon(paid ? "check" : "receipt", 46, paid ? Theme.GREEN : Theme.AMBER, Theme.WHITE), BorderLayout.WEST);
        JPanel titles = Ui.column(2);
        titles.add(Ui.label(paid ? "Payment complete" : "Bill preview", Theme.serif(23f), Theme.INK));
        String sub = paid
                ? "Order " + order.getDisplayNumber() + "  \u00B7  " + bill.getPayment().getMethodName() + "  \u00B7  "
                + (bill.getChange().signum() > 0 ? "Change " + Money.format(bill.getChange()) : "No change due")
                : "Order " + order.getDisplayNumber() + " has not been billed yet";
        titles.add(Ui.label(sub, Theme.sans(14f), Theme.SLATE));
        head.add(titles, BorderLayout.CENTER);
        content.add(head, BorderLayout.NORTH);

        ReceiptView view = new ReceiptView();
        view.show(order, paid ? bill : app.system().previewBill(order, null), app.system().getSettings());
        JPanel holder = new JPanel(new GridBagLayout());
        holder.setBackground(Theme.CLOUD);
        holder.add(view);
        content.add(Ui.scroll(holder), BorderLayout.CENTER);

        JPanel buttons = Ui.transparent(new BorderLayout());
        JPanel left = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 8, 0));
        UIButton print = new UIButton("Print", "printer", UIButton.Kind.SECONDARY);
        print.addActionListener(e -> print(app, view));
        UIButton save = new UIButton("Save .txt", "download", UIButton.Kind.SECONDARY);
        save.addActionListener(e -> save(app, order));
        save.setEnabled(paid);
        left.add(print);
        left.add(save);
        UIButton done = new UIButton("Done", "check", UIButton.Kind.PRIMARY);
        done.addActionListener(e -> d.dispose());
        buttons.add(left, BorderLayout.WEST);
        buttons.add(done, BorderLayout.EAST);
        content.add(buttons, BorderLayout.SOUTH);

        d.setContentPane(content);
        d.getRootPane().setDefaultButton(done);
        int maxH = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds().height - 60;
        int h = Math.min(maxH, view.getPreferredSize().height + 220);
        d.setSize(500, Math.max(520, h));
        d.setLocationRelativeTo(app.frame());
        d.setVisible(true);
    }

    private static void print(AppContext app, ReceiptView view) {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Receipt " + view.getOrder().getDisplayNumber());
        job.setPrintable(view);
        try {
            if (job.printDialog()) {
                job.print();
                app.toast("Receipt sent to the printer", Toast.Type.SUCCESS);
            }
        } catch (PrinterException | RuntimeException ex) {
            app.toast("Could not print: " + ex.getMessage(), Toast.Type.ERROR);
        }
    }

    private static void save(AppContext app, Order order) {
        try {
            File f = app.system().saveReceipt(order);
            app.toast("Saved " + f.getName() + " in " + f.getParentFile().getPath(), Toast.Type.SUCCESS);
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                try {
                    Desktop.getDesktop().open(f);
                } catch (IOException | RuntimeException ignored) {
                    // opening is a convenience only
                }
            }
        } catch (IOException ex) {
            app.toast("Could not save the receipt: " + ex.getMessage(), Toast.Type.ERROR);
        }
    }
}
