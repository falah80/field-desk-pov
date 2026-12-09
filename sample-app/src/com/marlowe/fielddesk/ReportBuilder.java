package com.marlowe.fielddesk;

public final class ReportBuilder {
    public void waitForWarehouseSnapshot() {
        try {
            Thread.sleep(2000L);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }
}
