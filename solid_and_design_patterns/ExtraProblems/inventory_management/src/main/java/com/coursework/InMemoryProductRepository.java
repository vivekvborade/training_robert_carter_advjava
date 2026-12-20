package com.coursework;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class InMemoryProductRepository implements ProductRepository {
    private final Map<Integer, Product> products = new LinkedHashMap<>();

    @Override
    public Product save(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null");
        }
        products.put(product.getId(), product);
        return product;
    }

    @Override
    public Optional<Product> findById(int id) {
        return Optional.ofNullable(products.get(id));
    }

    @Override
    public List<Product> findAll() {
        return new ArrayList<>(products.values());
    }

    @Override
    public List<Product> findByName(String name) {
        List<Product> matches = new ArrayList<>();
        if (name == null) {
            return matches;
        }
        String needle = name.toLowerCase(Locale.ROOT);
        for (Product product : products.values()) {
            if (product.getName().toLowerCase(Locale.ROOT).contains(needle)) {
                matches.add(product);
            }
        }
        return matches;
    }

    @Override
    public List<Product> findByCategory(String category) {
        List<Product> matches = new ArrayList<>();
        if (category == null) {
            return matches;
        }
        String needle = category.toLowerCase(Locale.ROOT);
        for (Product product : products.values()) {
            if (product.getCategory().toLowerCase(Locale.ROOT).contains(needle)) {
                matches.add(product);
            }
        }
        return matches;
    }

    @Override
    public boolean update(Product product) {
        if (product == null || !products.containsKey(product.getId())) {
            return false;
        }
        products.put(product.getId(), product);
        return true;
    }

    @Override
    public boolean delete(int id) {
        return products.remove(id) != null;
    }
}
