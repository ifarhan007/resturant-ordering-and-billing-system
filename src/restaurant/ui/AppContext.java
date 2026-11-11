package restaurant.ui;

import javax.swing.JFrame;

import restaurant.model.Bill;
import restaurant.model.Order;
import restaurant.service.RestaurantSystem;
import restaurant.ui.components.Toast;

/** What every screen can ask the main window to do (keeps screens independent of each other). */
public interface AppContext {

    RestaurantSystem system();

    JFrame frame();

    void navigate(String screenKey);

    void toast(String message, Toast.Type type);

    /** Opens the checkout (review + payment) dialog. Returns the bill, or null if cancelled. */
    Bill checkout(Order order);

    void showReceipt(Order order);

    /** Opens the Orders screen with this order selected. */
    void showOrder(Order order);
}
