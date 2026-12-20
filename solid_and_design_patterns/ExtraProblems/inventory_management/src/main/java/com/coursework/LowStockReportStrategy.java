package com.coursework;

import java.util.List;
import java.util.stream.Collectors;

public class LowStockReportStrategy implements ReportStrategy {
    private final int threshold;

    public LowStockReportStrategy(int threshold) {
        if (threshold < 0) {
            throw new IllegalArgumentException("Low-stock threshold cannot be negative");
        }
        this.threshold = threshold;
    }

    @Override
    public List<Product> generate(List<Product> products) {
        return products.stream()
                .filter(product -> product.getQuantity() <= threshold)
                .collect(Collectors.toList());
    }
}
