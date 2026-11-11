package restaurant;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.util.Locale;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import restaurant.service.RestaurantSystem;
import restaurant.test.SystemTests;
import restaurant.ui.MainFrame;
import restaurant.ui.Theme;

/**
 * Restaurant Ordering &amp; Billing System - "404 Not Found", Group 4.
 * Object-Oriented Programming [BIC1224].
 * <p>
 * Run with no arguments to start the GUI, or with {@code --test} to run the test suite
 * in the console.
 */
public final class Main {

    private static volatile boolean started;

    private Main() {
    }

    public static void main(String[] args) {
        // Always use Western digits (0-9) for numbers, whatever the computer's region setting is.
        Locale.setDefault(Locale.Category.FORMAT, Locale.US);
        if (args.length > 0 && "--test".equals(args[0])) {
            SystemTests.main(new String[0]);
            return;
        }
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> report(error));
        SwingUtilities.invokeLater(() -> {
            try {
                Theme.install();
                RestaurantSystem system = RestaurantSystem.open(new File(System.getProperty("user.dir")));
                new MainFrame(system).setVisible(true);
                started = true;
            } catch (Throwable error) {
                report(error);
            }
        });
    }

    /** Logs any unexpected error to error-log.txt; during start-up it is also shown in a dialog. */
    private static void report(Throwable error) {
        StringWriter trace = new StringWriter();
        error.printStackTrace(new PrintWriter(trace));
        System.err.println(trace);
        File log = new File(System.getProperty("user.dir"), "error-log.txt");
        try (PrintWriter out = new PrintWriter(new FileWriter(log, true))) {
            out.println("==== " + LocalDateTime.now() + " ====");
            out.println(trace);
        } catch (Exception ignored) {
            // logging is best effort
        }
        if (!started) {
            JOptionPane.showMessageDialog(null,
                    "The program could not start:\n\n" + error + "\n\nFull details were saved to:\n" + log.getAbsolutePath(),
                    "Restaurant Ordering & Billing System", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
}
