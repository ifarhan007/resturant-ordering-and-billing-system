package restaurant.model;

import restaurant.util.PasswordHasher;

/**
 * <b>Inheritance:</b> the abstract base class for everyone who can sign in. Subclasses decide
 * what they are allowed to do (polymorphism through {@link #canManageMenu()} etc.).
 */
public abstract class User {

    private final String username;
    private final String displayName;
    private final String passwordHash;

    protected User(String username, String displayName, String password) {
        this.username = username;
        this.displayName = displayName;
        this.passwordHash = PasswordHasher.hash(username, password);
    }

    public boolean checkPassword(String password) {
        return password != null && PasswordHasher.hash(username, password).equals(passwordHash);
    }

    public abstract String getRole();

    public abstract boolean canManageMenu();

    public abstract boolean canChangeSettings();

    public String getUsername() {
        return username;
    }

    public String getDisplayName() {
        return displayName;
    }

    /** "Farhan Islam" -> "FI". */
    public String getInitials() {
        StringBuilder sb = new StringBuilder();
        for (String part : displayName.trim().split("\\s+")) {
            if (!part.isEmpty() && sb.length() < 2) {
                sb.append(Character.toUpperCase(part.charAt(0)));
            }
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return displayName + " (" + getRole() + ")";
    }
}
