package com.coursework;

public final class ProductFactory {
    private ProductFactory() {
    }

    public static Product create(int id, String name, String category,
                                 double price, int quantity) {
        return Product.builder().id(id).name(name).category(category)
                .price(price).quantity(quantity).build();
    }
}
