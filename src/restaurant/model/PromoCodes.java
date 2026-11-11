package restaurant.model;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import restaurant.exception.InvalidInputException;

/** The promo codes the restaurant accepts. Each code maps to a ready-made Discount object. */
public final class PromoCodes {

    private static final Map<String, Discount> CODES = new LinkedHashMap<>();

    static {
        CODES.put("WELCOME10", new PercentageDiscount(new BigDecimal("10"), "WELCOME10 (10%)"));
        CODES.put("STUDENT15", new PercentageDiscount(new BigDecimal("15"), "STUDENT15 (15%)"));
        CODES.put("FLAT50", new FlatDiscount(new BigDecimal("50"), "FLAT50"));
        CODES.put("TEAM404", new PercentageDiscount(new BigDecimal("20"), "TEAM404 (20%)"));
    }

    private PromoCodes() {
    }

    public static Discount redeem(String code) {
        String key = code == null ? "" : code.trim().toUpperCase(Locale.ROOT);
        if (key.isEmpty()) {
            throw new InvalidInputException("Please enter a promo code");
        }
        Discount discount = CODES.get(key);
        if (discount == null) {
            throw new InvalidInputException("Promo code \"" + code.trim() + "\" is not valid");
        }
        return discount;
    }

    public static Map<String, Discount> all() {
        return Collections.unmodifiableMap(CODES);
    }
}
