package dev.jfzulu.farmasis.service;

import dev.jfzulu.farmasis.entity.Product;
import java.util.List;

public interface ProductService {
    List<Product> getAllProducts();
    void saveProduct(Product product);
    Product getProductById(Long id);
    void deleteProductById(Long id);
}
