package com.coursework;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {
    Product save(Product product);
    default Product add(Product product) {
        return save(product);
    }
    Optional<Product> findById(int id);
    List<Product> findAll();
    List<Product> findByName(String name);
    List<Product> findByCategory(String category);
    boolean update(Product product);
    boolean delete(int id);
}
