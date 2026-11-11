package restaurant.model;

import java.math.BigDecimal;
import java.util.Properties;

import restaurant.exception.InvalidInputException;
import restaurant.util.Validator;

/** Restaurant profile and billing rules, editable by a manager and saved to settings.properties. */
public class Settings {

    public static final BigDecimal MAX_SERVICE = new BigDecimal("20");
    public static final BigDecimal MAX_VAT = new BigDecimal("25");
    public static final int MAX_TABLES = 50;

    private String restaurantName = "The Dining Hall";
    private String address = "12 Food Court Road, Dhaka";
    private String phone = "+880 1700-000404";
    private BigDecimal servicePercent = new BigDecimal("5");
    private BigDecimal vatPercent = BigDecimal.ZERO;
    private String currency = "Tk";
    private int tableCount = 12;

    public String getRestaurantName() {
        return restaurantName;
    }

    public void setRestaurantName(String name) {
        this.restaurantName = Validator.requireText(name, "Restaurant name", 30);
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = Validator.optionalText(address, "Address", 50);
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = Validator.optionalText(phone, "Phone", 24);
    }

    public BigDecimal getServicePercent() {
        return servicePercent;
    }

    public void setServicePercent(BigDecimal percent) {
        if (percent == null || percent.signum() < 0 || percent.compareTo(MAX_SERVICE) > 0) {
            throw new InvalidInputException("Service charge must be between 0% and 20%");
        }
        this.servicePercent = percent.stripTrailingZeros();
    }

    public BigDecimal getVatPercent() {
        return vatPercent;
    }

    public void setVatPercent(BigDecimal percent) {
        if (percent == null || percent.signum() < 0 || percent.compareTo(MAX_VAT) > 0) {
            throw new InvalidInputException("VAT must be between 0% and 25%");
        }
        this.vatPercent = percent.stripTrailingZeros();
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = Validator.requireText(currency, "Currency symbol", 4);
    }

    public int getTableCount() {
        return tableCount;
    }

    public void setTableCount(int tableCount) {
        if (tableCount < 1 || tableCount > MAX_TABLES) {
            throw new InvalidInputException("Number of tables must be between 1 and " + MAX_TABLES);
        }
        this.tableCount = tableCount;
    }

    public Properties toProperties() {
        Properties p = new Properties();
        p.setProperty("restaurant.name", restaurantName);
        p.setProperty("restaurant.address", address);
        p.setProperty("restaurant.phone", phone);
        p.setProperty("billing.servicePercent", servicePercent.toPlainString());
        p.setProperty("billing.vatPercent", vatPercent.toPlainString());
        p.setProperty("billing.currency", currency);
        p.setProperty("tables.count", String.valueOf(tableCount));
        return p;
    }

    /** Loads values; anything missing or invalid keeps its default. */
    public void loadFrom(Properties p) {
        try {
            setRestaurantName(p.getProperty("restaurant.name", restaurantName));
            setAddress(p.getProperty("restaurant.address", address));
            setPhone(p.getProperty("restaurant.phone", phone));
            setServicePercent(new BigDecimal(p.getProperty("billing.servicePercent", servicePercent.toPlainString())));
            setVatPercent(new BigDecimal(p.getProperty("billing.vatPercent", vatPercent.toPlainString())));
            setCurrency(p.getProperty("billing.currency", currency));
            setTableCount(Integer.parseInt(p.getProperty("tables.count", String.valueOf(tableCount))));
        } catch (RuntimeException ignored) {
            // a hand-edited file with a bad value: keep the defaults for the rest
        }
    }
}
