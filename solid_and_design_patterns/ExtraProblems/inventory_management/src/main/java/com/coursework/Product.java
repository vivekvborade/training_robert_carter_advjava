package com.coursework;

public class Product {
    private final int id;
    private final String name;
    private final String category;
    private final double price;
    private final int quantity;

    private Product(Builder builder) {
        if (builder.id <= 0) {
            throw new IllegalArgumentException("Product id must be positive");
        }
        if (builder.name == null || builder.name.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be blank");
        }
        if (builder.category == null || builder.category.trim().isEmpty()) {
            throw new IllegalArgumentException("Product category cannot be blank");
        }
        if (builder.price < 0) {
            throw new IllegalArgumentException("Product price cannot be negative");
        }
        if (Double.isNaN(builder.price) || Double.isInfinite(builder.price)) {
            throw new IllegalArgumentException("Product price must be finite");
        }
        if (builder.quantity < 0) {
            throw new IllegalArgumentException("Product quantity cannot be negative");
        }
        id = builder.id;
        name = builder.name.trim();
        category = builder.category.trim();
        price = builder.price;
        quantity = builder.quantity;
    }

    public Product(int id, String name, String category, double price, int quantity) {
        this(builder().id(id).name(name).category(category).price(price).quantity(quantity));
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private int id;
        private String name;
        private String category;
        private double price;
        private int quantity;

        public Builder id(int id) {
            this.id = id;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder category(String category) {
            this.category = category;
            return this;
        }

        public Builder price(double price) {
            this.price = price;
            return this;
        }

        public Builder quantity(int quantity) {
            this.quantity = quantity;
            return this;
        }

        public Product build() {
            return new Product(this);
        }
    }
}
