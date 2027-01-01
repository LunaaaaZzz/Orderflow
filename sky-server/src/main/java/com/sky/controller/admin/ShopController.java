package com.sky.controller.admin;

import com.sky.result.Result;
import com.sky.service.ShopService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.Range;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController("adminShopController")
@Slf4j
@Api(tags = "Shop APIs")
@RequestMapping("/admin/shop")
@Validated
public class ShopController {

    @Autowired
    private ShopService shopService;

    @GetMapping("/status")
    @ApiOperation("Admin gets shop status")
    public Result<Integer> getShopStatus() {
        Integer shopStatus = shopService.getShopStatus();
        log.info("Admin gets shop status: {}", shopStatus == 1 ? "Open" : "Closed");
        return Result.success(shopStatus);
    }

    @PutMapping("/{status}")
    @ApiOperation("Set shop status")
    public Result<?> setShopStatus(@PathVariable @Range(max = 1L, message = "status is invalid") Integer status) {
        log.info("Admin sets shop status: {}", status == 1 ? "Open" : "Closed");
        shopService.setShopStatus(status);
        return Result.success();
    }
}
