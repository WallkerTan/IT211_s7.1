package org.example.bt1.service;

import org.example.bt1.entity.Product;
import org.example.bt1.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public void stockIn(String sku, Integer quantity, String username, String role) {
        int updatedRows = productRepository.stockIn(sku, quantity);

        if (updatedRows == 0) {
            throw new RuntimeException("Không tìm thấy sản phẩm với SKU: " + sku);
        }
    }

    @Transactional
    public void stockOut(String sku, Integer quantity, String username, String role) {
        int updatedRows = productRepository.stockOut(sku, quantity);

        if (updatedRows == 0) {
            throw new RuntimeException("Không tìm thấy sản phẩm hoặc số lượng tồn kho không đủ");
        }
    }

    public List<Product> inspectInventory(String username, String role) {
        return productRepository.findAll();
    }

    public void deleteProduct(Long id, String username, String role) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy sản phẩm");
        }

        productRepository.deleteById(id);
    }
}