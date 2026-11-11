package restaurant.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import restaurant.util.Money;

/**
 * The final, immutable bill of an order. Every amount is stored (not recomputed), so an old
 * bill never changes even if the service-charge or VAT settings change later.
 */
public final class Bill {

    private final BigDecimal subtotal;
    private final Discount discount;
    private final BigDecimal discountAmount;
    private final BigDecimal servicePercent;
    private final BigDecimal serviceCharge;
    private final BigDecimal vatPercent;
    private final BigDecimal vat;
    private final BigDecimal total;
    private final Payment payment;
    private final LocalDateTime generatedAt;
    private final String cashier;

    public Bill(BigDecimal subtotal, Discount discount, BigDecimal discountAmount,
                BigDecimal servicePercent, BigDecimal serviceCharge,
                BigDecimal vatPercent, BigDecimal vat, BigDecimal total,
                Payment payment, LocalDateTime generatedAt, String cashier) {
        this.subtotal = subtotal;
        this.discount = discount == null ? NoDiscount.INSTANCE : discount;
        this.discountAmount = discountAmount;
        this.servicePercent = servicePercent;
        this.serviceCharge = serviceCharge;
        this.vatPercent = vatPercent;
        this.vat = vat;
        this.total = total;
        this.payment = payment;
        this.generatedAt = generatedAt;
        this.cashier = cashier == null ? "" : cashier;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public Discount getDiscount() {
        return discount;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public BigDecimal getServicePercent() {
        return servicePercent;
    }

    public BigDecimal getServiceCharge() {
        return serviceCharge;
    }

    public BigDecimal getVatPercent() {
        return vatPercent;
    }

    public BigDecimal getVat() {
        return vat;
    }

    public BigDecimal getTotal() {
        return total;
    }

    /** Null for a preview bill that has not been paid yet. */
    public Payment getPayment() {
        return payment;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public String getCashier() {
        return cashier;
    }

    public BigDecimal getChange() {
        return payment == null ? Money.ZERO : payment.getChange(total);
    }

    public boolean hasDiscount() {
        return discountAmount.signum() > 0;
    }

    @Override
    public String toString() {
        return "Bill[subtotal=" + subtotal + ", discount=" + discountAmount + ", service=" + serviceCharge
                + ", vat=" + vat + ", total=" + total + "]";
    }
}
