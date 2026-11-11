package restaurant.ui.components;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.math.BigDecimal;
import java.util.Locale;

import javax.swing.JComponent;

import restaurant.model.Bill;
import restaurant.model.Order;
import restaurant.model.OrderItem;
import restaurant.model.Settings;
import restaurant.service.ReceiptFormatter;
import restaurant.ui.Icons;
import restaurant.ui.Theme;
import restaurant.util.Money;

/**
 * The on-screen receipt, drawn to look exactly like the receipt card on our title slide:
 * orange logo circle, "THE DINING HALL", item lines, dashed rule, totals and an orange TOTAL bar.
 * It is also {@link Printable}, so the same drawing is sent to the printer.
 */
public class ReceiptView extends JComponent implements Printable {

    private static final long serialVersionUID = 1L;
    private static final int PAPER_W = 340;
    private static final int PAD = 26;
    private static final int SHADOW = 10;

    private Order order;
    private Bill bill;
    private Settings settings;

    public void show(Order order, Bill bill, Settings settings) {
        this.order = order;
        this.bill = bill;
        this.settings = settings;
        revalidate();
        repaint();
    }

    public Order getOrder() {
        return order;
    }

    @Override
    public Dimension getPreferredSize() {
        if (order == null) {
            return new Dimension(PAPER_W + 2 * SHADOW, 200);
        }
        BufferedImage img = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        int h = drawContent(g, 0, 0, false);
        g.dispose();
        return new Dimension(PAPER_W + 2 * SHADOW, h + 2 * SHADOW);
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (order == null) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        int x = (getWidth() - PAPER_W) / 2;
        int y = SHADOW / 2;
        int h = getPreferredSize().height - 2 * SHADOW;
        for (int i = SHADOW; i >= 1; i--) {
            double t = 1.0 - (double) i / (SHADOW + 1);
            g2.setColor(new Color(23, 16, 14, (int) (2 + 9 * t * t)));
            g2.fill(new RoundRectangle2D.Float(x - i, y - i + 3, PAPER_W + 2 * i, h + 2 * i, 16 + i, 16 + i));
        }
        g2.setColor(Theme.WHITE);
        g2.fill(paper(x, y, PAPER_W, h));
        drawContent(g2, x, y, true);
        g2.dispose();
    }

    /** White paper with rounded top and a torn (zig-zag) bottom edge. */
    private static Path2D paper(int x, int y, int w, int h) {
        Path2D.Float p = new Path2D.Float();
        float r = 12;
        p.moveTo(x, y + r);
        p.quadTo(x, y, x + r, y);
        p.lineTo(x + w - r, y);
        p.quadTo(x + w, y, x + w, y + r);
        p.lineTo(x + w, y + h);
        int teeth = 17;
        float tw = (float) w / teeth;
        for (int i = 0; i < teeth; i++) {
            float right = x + w - i * tw;
            p.lineTo(right - tw / 2, y + h - 7);
            p.lineTo(right - tw, y + h);
        }
        p.closePath();
        return p;
    }

    /** Draws (or only measures, when draw = false) the receipt. Returns the paper height. */
    private int drawContent(Graphics2D g, int x0, int y0, boolean draw) {
        Theme.antialias(g);
        int left = x0 + PAD;
        int right = x0 + PAPER_W - PAD;
        int cx = x0 + PAPER_W / 2;
        int y = y0 + PAD;

        if (draw) {
            g.setColor(Theme.ORANGE);
            g.fill(new Ellipse2D.Float(cx - 23, y, 46, 46));
            Icons.paint(g, "utensils", cx - 13, y + 10, 26, Theme.WHITE, 2.6f);
        }
        y += 46 + 14;
        y = center(g, settings.getRestaurantName().toUpperCase(Locale.ROOT), Theme.tracked(Theme.sansBold(13.5f), 0.2f), Theme.INK, cx, y, draw);
        if (!settings.getAddress().isEmpty()) {
            y = center(g, settings.getAddress(), Theme.sans(11.5f), Theme.SLATE, cx, y + 2, draw);
        }
        if (!settings.getPhone().isEmpty()) {
            y = center(g, settings.getPhone(), Theme.sans(11.5f), Theme.SLATE, cx, y, draw);
        }
        y += 8;
        y = center(g, "Order " + order.getDisplayNumber() + "  \u2022  " + order.getTableLabel(), Theme.sansBold(12.5f), Theme.SLATE, cx, y, draw);
        y = center(g, (bill != null && bill.getPayment() != null ? bill.getGeneratedAt() : order.getCreatedAt())
                .format(ReceiptFormatter.DATE_TIME), Theme.sans(12f), Theme.MUTED, cx, y, draw);
        if (!order.getCustomerName().isEmpty()) {
            y = center(g, "Customer: " + order.getCustomerName(), Theme.sans(12f), Theme.MUTED, cx, y, draw);
        }
        y += 14;

        Font itemFont = Theme.sans(14f);
        for (OrderItem item : order.getItems()) {
            String amount = Money.plain(item.getLineTotal());
            FontMetrics fm = g.getFontMetrics(itemFont);
            String qty = "  \u00D7" + item.getQuantity();
            String name = fit(item.getName(), fm, right - left - fm.stringWidth(amount) - fm.stringWidth(qty) - 14);
            if (draw) {
                g.setFont(itemFont);
                g.setColor(Theme.INK);
                g.drawString(name + qty, left, y + fm.getAscent());
                g.drawString(amount, right - fm.stringWidth(amount), y + fm.getAscent());
            }
            y += 25;
        }
        y += 4;
        if (draw) {
            g.setColor(Theme.alpha(Theme.INK, 140));
            g.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{5f, 4f}, 0f));
            g.drawLine(left, y, right, y);
        }
        y += 14;

        Bill b = bill;
        BigDecimal subtotal = b != null ? b.getSubtotal() : order.getSubtotal();
        y = row(g, "Subtotal", Money.plain(subtotal), left, right, y, draw);
        if (b != null) {
            if (b.getServiceCharge().signum() > 0) {
                y = row(g, "Service " + pct(b.getServicePercent()), "+" + Money.plain(b.getServiceCharge()), left, right, y, draw);
            }
            if (b.hasDiscount()) {
                y = row(g, "Discount \u00B7 " + b.getDiscount().getLabel(), "\u2212" + Money.plain(b.getDiscountAmount()), left, right, y, draw);
            }
            if (b.getVat().signum() > 0) {
                y = row(g, "VAT " + pct(b.getVatPercent()), "+" + Money.plain(b.getVat()), left, right, y, draw);
            }
        }
        y += 8;
        if (draw) {
            g.setColor(Theme.ORANGE);
            g.fill(new RoundRectangle2D.Float(left, y, right - left, 50, 14, 14));
            g.setColor(Theme.WHITE);
            Font totalLabel = Theme.tracked(Theme.sansBold(13f), 0.12f);
            g.setFont(totalLabel);
            FontMetrics fm = g.getFontMetrics();
            g.drawString("TOTAL", left + 16, y + (50 - fm.getHeight()) / 2f + fm.getAscent());
            Font big = Theme.serif(24f);
            g.setFont(big);
            fm = g.getFontMetrics();
            String total = Money.format(b != null ? b.getTotal() : subtotal);
            g.drawString(total, right - 16 - fm.stringWidth(total), y + (50 - fm.getHeight()) / 2f + fm.getAscent());
        }
        y += 50 + 14;

        if (b != null && b.getPayment() != null) {
            y = row(g, "Paid by " + b.getPayment().getMethodName(), Money.plain(b.getPayment().getAmountReceived(b.getTotal())), left, right, y, draw);
            y = row(g, b.getPayment().getDetails(), "", left, right, y, draw);
            if (b.getChange().signum() > 0) {
                y = row(g, "Change", Money.plain(b.getChange()), left, right, y, draw);
            }
            if (!b.getCashier().isEmpty()) {
                y = row(g, "Served by " + b.getCashier(), "", left, right, y, draw);
            }
        } else {
            if (draw) {
                Font f = Theme.eyebrow(11f);
                g.setFont(f);
                FontMetrics fm = g.getFontMetrics();
                String t = "NOT PAID YET";
                int w = fm.stringWidth(t) + 24;
                g.setColor(Theme.ORANGE_SOFT);
                g.fill(new RoundRectangle2D.Float(cx - w / 2f, y, w, 24, 24, 24));
                g.setColor(Theme.ORANGE_PRESS);
                g.drawString(t, cx - w / 2f + 12, y + (24 - fm.getHeight()) / 2f + fm.getAscent());
            }
            y += 30;
        }
        y += 6;
        y = center(g, "Thank you!", Theme.sans(13f).deriveFont(Font.ITALIC), Theme.SLATE, cx, y, draw);
        return y - y0 + PAD;
    }

    private static String pct(BigDecimal p) {
        return p.stripTrailingZeros().toPlainString() + "%";
    }

    private static String fit(String text, FontMetrics fm, int max) {
        if (fm.stringWidth(text) <= max) {
            return text;
        }
        String t = text;
        while (t.length() > 1 && fm.stringWidth(t + "\u2026") > max) {
            t = t.substring(0, t.length() - 1);
        }
        return t + "\u2026";
    }

    private static int center(Graphics2D g, String text, Font font, Color color, int cx, int y, boolean draw) {
        FontMetrics fm = g.getFontMetrics(font);
        if (draw) {
            g.setFont(font);
            g.setColor(color);
            g.drawString(text, cx - fm.stringWidth(text) / 2f, y + fm.getAscent());
        }
        return y + fm.getHeight() + 2;
    }

    private static int row(Graphics2D g, String label, String value, int left, int right, int y, boolean draw) {
        Font f = Theme.sans(13f);
        FontMetrics fm = g.getFontMetrics(f);
        if (draw) {
            g.setFont(f);
            g.setColor(Theme.SLATE);
            g.drawString(fit(label, fm, right - left - fm.stringWidth(value) - 12), left, y + fm.getAscent());
            g.drawString(value, right - fm.stringWidth(value), y + fm.getAscent());
        }
        return y + 23;
    }

    // ------------------------------------------------------------------ printing

    @Override
    public int print(Graphics graphics, PageFormat pf, int pageIndex) {
        if (pageIndex > 0 || order == null) {
            return NO_SUCH_PAGE;
        }
        Graphics2D g = (Graphics2D) graphics.create();
        g.translate(pf.getImageableX(), pf.getImageableY());
        BufferedImage probe = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        Graphics2D pg = probe.createGraphics();
        int h = drawContent(pg, 0, 0, false);
        pg.dispose();
        double scale = Math.min(1.0, Math.min(pf.getImageableWidth() / PAPER_W, pf.getImageableHeight() / h));
        g.scale(scale, scale);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, PAPER_W, h);
        drawContent(g, 0, 0, true);
        g.dispose();
        return PAGE_EXISTS;
    }
}
