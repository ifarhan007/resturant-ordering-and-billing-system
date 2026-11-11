package restaurant.service;

/** Observer pattern: screens register as listeners and refresh when data changes. */
public interface DataListener {
    void dataChanged(ChangeType type);
}
