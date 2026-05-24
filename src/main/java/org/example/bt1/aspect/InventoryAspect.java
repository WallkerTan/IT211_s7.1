package org.example.bt1.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.example.bt1.entity.InventoryLog;
import org.example.bt1.repository.InventoryLogRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Aspect
@Component
public class InventoryAspect {

    private final InventoryLogRepository inventoryLogRepository;

    public InventoryAspect(InventoryLogRepository inventoryLogRepository) {
        this.inventoryLogRepository = inventoryLogRepository;
    }

    @Before("execution(* org.example.bt1" +
            ".service.ProductService.deleteProduct(..)) && args(id, username, role)")
    public void checkDeletePermission(Long id, String username, String role) {
        if (!"ADMIN".equalsIgnoreCase(role)) {
            throw new SecurityException("Chỉ ADMIN mới được phép xóa sản phẩm");
        }
    }

    @AfterReturning("execution(* org.example.bt1" +
            ".service.ProductService.stockIn(..)) && args(sku, quantity, username, role)")
    public void logStockIn(String sku, Integer quantity, String username, String role) {
        InventoryLog log = new InventoryLog();
        log.setTimestamp(LocalDateTime.now());
        log.setUsername(username);
        log.setAction("STOCK_IN");
        log.setDetail("User: " + username + " performed STOCK_IN successfully. Quantity changed: " + quantity);

        inventoryLogRepository.save(log);
    }

    @AfterReturning("execution(* org.example.bt1" +
            ".service.ProductService.stockOut(..)) && args(sku, quantity, username, role)")
    public void logStockOut(String sku, Integer quantity, String username, String role) {
        InventoryLog log = new InventoryLog();
        log.setTimestamp(LocalDateTime.now());
        log.setUsername(username);
        log.setAction("STOCK_OUT");
        log.setDetail("User: " + username + " performed STOCK_OUT successfully. Quantity changed: " + quantity);

        inventoryLogRepository.save(log);
    }

    @Around("execution(* org.example.bt1" +
            ".service.ProductService.inspectInventory(..))")
    public Object trackPerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();

        Object result = joinPoint.proceed();

        long end = System.currentTimeMillis();
        System.out.println("inspectInventory executed in " + (end - start) + " ms");

        return result;
    }
}