package com.coursework;

public final class InventoryConfig {
    private static final InventoryConfig INSTANCE = new InventoryConfig();
    private int lowStockThreshold = 5;

    private InventoryConfig() {
    }

    public static InventoryConfig getInstance() {
        return INSTANCE;
    }

    public int getLowStockThreshold() {
        return lowStockThreshold;
    }

    public void setLowStockThreshold(int lowStockThreshold) {
        if (lowStockThreshold < 0) {
            throw new IllegalArgumentException("Low-stock threshold cannot be negative");
        }
        this.lowStockThreshold = lowStockThreshold;
    }
}
