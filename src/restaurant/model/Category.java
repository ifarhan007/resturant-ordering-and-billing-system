package restaurant.model;

import restaurant.exception.InvalidInputException;

/**
 * Menu categories. An enum with fields: every category carries its display name and the
 * colour used for it in charts and badges (the presentation's palette, tuned for charts).
 */
public enum Category {
    STARTERS("Starters", 0xE4572E),
    BURGERS("Burgers & Sandwiches", 0x00939C),
    MAINS("Main Course", 0xD98E1F),
    RICE("Rice & Biryani", 0x8E4162),
    DESSERTS("Desserts", 0x3E8E5A),
    BEVERAGES("Beverages", 0x4F86D9);

    private final String displayName;
    private final int colorRgb;

    Category(String displayName, int colorRgb) {
        this.displayName = displayName;
        this.colorRgb = colorRgb;
    }

    public String getDisplayName() {
        return displayName;
    }

    /** Short label for chips: "Burgers" instead of "Burgers & Sandwiches". */
    public String getShortName() {
        int amp = displayName.indexOf(" &");
        return amp > 0 ? displayName.substring(0, amp) : displayName;
    }

    public int getColorRgb() {
        return colorRgb;
    }

    @Override
    public String toString() {
        return displayName;
    }

    public static Category parse(String text) {
        String t = text == null ? "" : text.trim();
        for (Category c : values()) {
            if (c.name().equalsIgnoreCase(t) || c.displayName.equalsIgnoreCase(t)) {
                return c;
            }
        }
        throw new InvalidInputException("Unknown category: " + text);
    }
}
