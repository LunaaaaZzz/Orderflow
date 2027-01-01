package com.sky.controller.user;

import com.sky.context.BaseContext;
import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.ShoppingCart;
import com.sky.result.Result;
import com.sky.service.ShoppingCartService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@Slf4j
@Validated
@RequestMapping("/user/shoppingCart")
@Api(tags = "Shopping cart APIs")
public class CartController {

    @Autowired
    private ShoppingCartService shoppingCartService;

    @PostMapping("/add")
    @ApiOperation("Add to cart")
    public Result<?> add(@RequestBody @Valid ShoppingCartDTO shoppingCartDTO) {
        log.info("Add to cart, item: {}", shoppingCartDTO);
        boolean result = shoppingCartService.addShoppingCart(shoppingCartDTO);
        return result ? Result.success() : Result.error("Add failed");
    }

    @GetMapping("/list")
    @ApiOperation("Get cart items")
    public Result<List<ShoppingCart>> listShoppingCart() {
        log.info("Get cart items, User ID: {}", BaseContext.getCurrentId());
        List<ShoppingCart> shoppingCartList = shoppingCartService.listShoppingCart();
        return Result.success(shoppingCartList);
    }

    @DeleteMapping("/clean")
    @ApiOperation("Clear cart")
    public Result<?> clearShoppingCart() {
        log.info("Clear cart, user ID: {}", BaseContext.getCurrentId());
        boolean result = shoppingCartService.clearShoppingCart();
        return result ? Result.success() : Result.error("Clear failed");
    }

    @PostMapping("/sub")
    @ApiOperation("Remove from cart")
    public Result<?> sub(@RequestBody @Valid ShoppingCartDTO shoppingCartDTO) {
        log.info("Remove from cart, item: {}", shoppingCartDTO);
        boolean result = shoppingCartService.subShoppingCart(shoppingCartDTO);
        return result ? Result.success() : Result.error("Delete failed");
    }
}
