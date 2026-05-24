package org.example.bt1.controller;

import jakarta.validation.Valid;
import org.example.bt1.dto.StockRequestDTO;
import org.example.bt1.entity.Product;
import org.example.bt1.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping("/stock-in")
    public ResponseEntity<?> stockIn(
            @RequestHeader("X-User") String username,
            @RequestHeader("X-Role") String role,
            @Valid @RequestBody StockRequestDTO request) {

        productService.stockIn(request.getSku(), request.getQuantity(), username, role);
        return ResponseEntity.ok("Nhập kho thành công");
    }

    @PostMapping("/stock-out")
    public ResponseEntity<?> stockOut(
            @RequestHeader("X-User") String username,
            @RequestHeader("X-Role") String role,
            @Valid @RequestBody StockRequestDTO request) {

        productService.stockOut(request.getSku(), request.getQuantity(), username, role);
        return ResponseEntity.ok("Xuất kho thành công");
    }

    @GetMapping("/inspect")
    public ResponseEntity<List<Product>> inspectInventory(
            @RequestHeader("X-User") String username,
            @RequestHeader("X-Role") String role) {

        return ResponseEntity.ok(productService.inspectInventory(username, role));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(
            @PathVariable Long id,
            @RequestHeader("X-User") String username,
            @RequestHeader("X-Role") String role) {

        productService.deleteProduct(id, username, role);
        return ResponseEntity.noContent().build();
    }
}