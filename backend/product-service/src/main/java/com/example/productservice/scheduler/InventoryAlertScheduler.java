package com.example.productservice.scheduler;

import com.example.productservice.dto.ProductResponse;
import com.example.productservice.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class InventoryAlertScheduler {

    private static final Logger log = LoggerFactory.getLogger(InventoryAlertScheduler.class);
    private static final int LOW_STOCK_THRESHOLD = 5;

    private final ProductService productService;

    public InventoryAlertScheduler(ProductService productService) {
        this.productService = productService;
    }

    @Scheduled(initialDelay = 15000, fixedRate = 300000)
    public void checkLowStockProducts() {
        List<ProductResponse> lowStock = productService.findLowStockProducts(LOW_STOCK_THRESHOLD);
        if (lowStock.isEmpty()) {
            log.info("[Scheduler] Kiem tra ton kho dinh ky: Tat ca san pham deu con du ton kho (> {}).", LOW_STOCK_THRESHOLD);
            return;
        }
        for (ProductResponse product : lowStock) {
            log.warn("[Scheduler] CANH BAO TON KHO THAP - San pham #{} ({}) chi con {} san pham!",
                    product.id(), product.name(), product.quantity());
        }
    }
}
