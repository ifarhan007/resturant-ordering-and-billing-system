package restaurant.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import restaurant.exception.InvalidInputException;
import restaurant.exception.PaymentException;
import restaurant.model.Bill;
import restaurant.model.Discount;
import restaurant.model.NoDiscount;
import restaurant.model.Order;
import restaurant.model.Payment;
import restaurant.model.Settings;
import restaurant.util.Money;

/**
 * Billing module. The rule (matches the receipt on our title slide):
 * <pre>
 *   subtotal = sum of (price x quantity)                      O(n)
 *   discount = discount.apply(subtotal)        (never more than the subtotal)
 *   service  = service% of subtotal
 *   VAT      = VAT% of (subtotal - discount + service)
 *   TOTAL    = subtotal - discount + service + VAT
 *
 *   Example: 600 subtotal, 5% service (+30), FLAT50 (-50)  =>  TOTAL 580
 * </pre>
 */
public class BillCalculator {

    private final Settings settings;

    public BillCalculator(Settings settings) {
        this.settings = settings;
    }

    /** A bill without payment, used for the live total on screen. Works for empty orders too. */
    public Bill preview(Order order, Discount discount) {
        return build(order, discount, null, "", LocalDateTime.now());
    }

    /**
     * Generates the final bill. Throws if the order is empty, already paid, or the payment
     * does not cover the total.
     */
    public Bill generate(Order order, Discount discount, Payment payment, String cashier) {
        return generate(order, discount, payment, cashier, LocalDateTime.now());
    }

    /** Same as above with an explicit bill time (used to create the demo history). */
    public Bill generate(Order order, Discount discount, Payment payment, String cashier, LocalDateTime time) {
        if (order == null || order.isEmpty()) {
            throw new InvalidInputException("Cannot bill an empty order");
        }
        if (order.isPaid()) {
            throw new PaymentException("Order " + order.getDisplayNumber() + " has already been paid");
        }
        if (payment == null) {
            throw new PaymentException("Choose a payment method");
        }
        Bill bill = build(order, discount, payment, cashier, time);
        payment.validate(bill.getTotal());
        return bill;
    }

    private Bill build(Order order, Discount discount, Payment payment, String cashier, LocalDateTime time) {
        Discount d = discount == null ? NoDiscount.INSTANCE : discount;
        BigDecimal subtotal = order.getSubtotal();
        BigDecimal discountAmount = d.apply(subtotal);
        BigDecimal servicePercent = settings.getServicePercent();
        BigDecimal service = Money.percentOf(subtotal, servicePercent);
        BigDecimal taxable = subtotal.subtract(discountAmount).add(service);
        BigDecimal vatPercent = settings.getVatPercent();
        BigDecimal vat = Money.percentOf(taxable, vatPercent);
        BigDecimal total = Money.round(taxable.add(vat));
        return new Bill(subtotal, d, discountAmount, servicePercent, service, vatPercent, vat, total,
                payment, time, cashier);
    }
}
