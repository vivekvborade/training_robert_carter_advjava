package com.coursework;

import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InventoryService {
    private static final Logger LOGGER = LoggerFactory.getLogger(InventoryService.class);
    private final ProductRepository repository;

    public InventoryService(ProductRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("Product repository cannot be null");
        }
        this.repository = repository;
    }

    public Product add(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null");
        }
        LOGGER.info("Adding product {}", product.getId());
        return repository.save(product);
    }

    public Product addProduct(Product product) {
        return add(product);
    }

    public Product update(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null");
        }
        if (!repository.update(product)) {
            throw new ProductNotFoundException(product.getId());
        }
        LOGGER.info("Updated product {}", product.getId());
        return product;
    }

    public Product updateProduct(Product product) {
        return update(product);
    }

    public void delete(int id) {
        if (!repository.delete(id)) {
            throw new ProductNotFoundException(id);
        }
        LOGGER.info("Deleted product {}", id);
    }

    public void deleteProduct(int id) {
        delete(id);
    }

    public Product getById(int id) {
        return repository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    public List<Product> searchByName(String name) {
        return repository.findByName(name);
    }

    public List<Product> searchByCategory(String category) {
        return repository.findByCategory(category);
    }

    public Product restock(int id, int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Restock amount cannot be negative");
        }
        Product product = getById(id);
        int newQuantity = checkedQuantity(product.getQuantity(), amount);
        Product restocked = Product.builder()
                .id(product.getId()).name(product.getName()).category(product.getCategory())
                .price(product.getPrice()).quantity(newQuantity).build();
        repository.update(restocked);
        LOGGER.info("Restocked product {} by {}", id, amount);
        return restocked;
    }

    public Product restockProduct(int id, int amount) {
        return restock(id, amount);
    }

    public Product sell(int id, int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Sell amount cannot be negative");
        }
        Product product = getById(id);
        if (amount > product.getQuantity()) {
            throw new InsfficientStockException(
                    "Insufficient stock for product " + id
                            + ": requested " + amount + ", available " + product.getQuantity());
        }
        Product sold = Product.builder()
                .id(product.getId()).name(product.getName()).category(product.getCategory())
                .price(product.getPrice()).quantity(product.getQuantity() - amount).build();
        repository.update(sold);
        LOGGER.info("Sold {} units of product {}", amount, id);
        return sold;
    }

    public Product sellProduct(int id, int amount) {
        return sell(id, amount);
    }

    public List<Product> lowStockReport(int threshold) {
        if (threshold < 0) {
            throw new IllegalArgumentException("Low-stock threshold cannot be negative");
        }
        return repository.findAll().stream()
                .filter(product -> product.getQuantity() <= threshold)
                .collect(Collectors.toList());
    }

    public List<Product> getAll() {
        return repository.findAll();
    }

    private int checkedQuantity(int current, int amount) {
        long result = (long) current + amount;
        if (result > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Restocked quantity is too large");
        }
        return (int) result;
    }
}
