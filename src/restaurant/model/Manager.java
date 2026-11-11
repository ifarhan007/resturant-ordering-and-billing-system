package restaurant.model;

/** A manager can do everything: take orders, edit the menu and change settings. */
public class Manager extends User {

    public Manager(String username, String displayName, String password) {
        super(username, displayName, password);
    }

    @Override
    public String getRole() {
        return "Manager";
    }

    @Override
    public boolean canManageMenu() {
        return true;
    }

    @Override
    public boolean canChangeSettings() {
        return true;
    }
}
