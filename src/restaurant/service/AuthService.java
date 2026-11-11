package restaurant.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import restaurant.exception.AuthenticationException;
import restaurant.model.Manager;
import restaurant.model.Staff;
import restaurant.model.User;

/** Sign-in. Users are kept in a HashMap keyed by username. */
public class AuthService {

    private final Map<String, User> users = new LinkedHashMap<>();

    public AuthService() {
        register(new Manager("admin", "Shift Manager", "admin123"));
        register(new Staff("staff", "Counter Staff", "staff123"));
    }

    public final void register(User user) {
        users.put(user.getUsername().toLowerCase(Locale.ROOT), user);
    }

    public User login(String username, String password) {
        String name = username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
        if (name.isEmpty() || password == null || password.isEmpty()) {
            throw new AuthenticationException("Enter your username and password");
        }
        User user = users.get(name);
        if (user == null || !user.checkPassword(password)) {
            throw new AuthenticationException("Incorrect username or password");
        }
        return user;
    }

    public List<User> getUsers() {
        return new ArrayList<>(users.values());
    }
}
