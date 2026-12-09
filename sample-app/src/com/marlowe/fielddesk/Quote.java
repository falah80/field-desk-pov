package com.marlowe.fielddesk;

import java.math.BigDecimal;

public final class Quote {
    private final String buyerTier;
    private final String sku;
    private final int quantity;
    private final BigDecimal unitPrice;
    private final BigDecimal extendedPrice;

    public Quote(String buyerTier, String sku, int quantity, BigDecimal unitPrice) {
        this.buyerTier = buyerTier;
        this.sku = sku;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.extendedPrice = unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public String getBuyerTier() {
        return buyerTier;
    }

    public String getSku() {
        return sku;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getExtendedPrice() {
        return extendedPrice;
    }
}
