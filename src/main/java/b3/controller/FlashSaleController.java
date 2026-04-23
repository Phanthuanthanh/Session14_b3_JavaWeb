package b3.controller;

import b3.service.FlashSaleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.annotation.*;
import jakarta.persistence.OptimisticLockException;

@RestController
@RequestMapping("/api/flash-sale")
public class FlashSaleController {

    @Autowired
    private FlashSaleService flashSaleService;

    @PostMapping("/buy/{productId}")
    public String buy(@PathVariable Long productId) {
        try {
            return flashSaleService.buyProduct(productId);
        } catch (ObjectOptimisticLockingFailureException | OptimisticLockException e) {
            return "Hệ thống đang bận, vui lòng thử lại sau";
        } catch (Exception e) {
            return "Đã xảy ra lỗi: " + e.getMessage();
        }
    }

    @PostMapping("/init")
    public String initData() {
        flashSaleService.initData();
        return "Đã tạo dữ liệu mẫu (iPhone 15 - 5 chiếc)";
    }
}

