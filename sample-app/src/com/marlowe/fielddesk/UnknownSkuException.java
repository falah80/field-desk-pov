package com.marlowe.fielddesk;

public final class UnknownSkuException extends RuntimeException {
    public UnknownSkuException(String sku) {
        super("No Field Desk product exists for sku " + sku);
    }
}
