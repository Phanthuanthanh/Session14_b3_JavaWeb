package b3.service.impl;

import b3.model.entity.Order;
import b3.model.entity.Product;
import b3.repository.OrderRepository;
import b3.repository.ProductRepository;
import b3.service.FlashSaleService;
import jakarta.persistence.OptimisticLockException;
import org.hibernate.StaleObjectStateException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class FlashSaleServiceImpl implements FlashSaleService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Override
    @Transactional
    public String buyProduct(Long productId) {
        Product product = productRepository.findById(productId);
        if (product == null) {
            return "Sản phẩm không tồn tại";
        }

        if (product.getStock() <= 0) {
            return "Hết hàng";
        }

        product.setStock(product.getStock() - 1);
        productRepository.update(product);

        Order order = new Order();
        order.setProduct(product);
        order.setQuantity(1);
        order.setCreatedAt(LocalDateTime.now());
        orderRepository.save(order);

        return "Mua thành công";
    }

    @Override
    @Transactional
    public void initData() {
        Product product = new Product();
        product.setName("iPhone 15");
        product.setStock(5);
        productRepository.saveProduct(product);
    }
}

