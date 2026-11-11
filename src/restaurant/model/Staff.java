package restaurant.model;

/** Counter staff can take orders and bill customers, but cannot edit the menu or settings. */
public class Staff extends User {

    public Staff(String username, String displayName, String password) {
        super(username, displayName, password);
    }

    @Override
    public String getRole() {
        return "Staff";
    }

    @Override
    public boolean canManageMenu() {
        return false;
    }

    @Override
    public boolean canChangeSettings() {
        return false;
    }
}
