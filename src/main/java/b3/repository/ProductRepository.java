package b3.repository;

import b3.model.entity.Product;

public interface ProductRepository {
    Product findById(Long id);
    void update(Product product);
    void saveProduct(Product product);
}

