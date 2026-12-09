package com.marlowe.fielddesk;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

public final class PricingEngine {
    public Quote quote(String buyerTier, String sku, int quantity, BigDecimal listPrice) {
        BigDecimal multiplier = multiplierFor(buyerTier);
        BigDecimal unit = listPrice.multiply(multiplier).setScale(2, RoundingMode.HALF_UP);
        return new Quote(buyerTier, sku, quantity, unit);
    }

    private static BigDecimal multiplierFor(String buyerTier) {
        String tier = buyerTier == null ? "" : buyerTier.toLowerCase(Locale.ROOT);
        if ("dealer".equals(tier)) {
            return new BigDecimal("0.62");
        }
        if ("staff".equals(tier)) {
            return new BigDecimal("0.50");
        }
        return new BigDecimal("0.70");
    }
}
