package com.sky.controller.user;

import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersPaymentDTO;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.OrderService;
import com.sky.vo.OrderPaymentVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController("UserOrderController")
@Slf4j
@Api(tags = "Order APIs")
@Validated
@RequestMapping("/user/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping("/submit")
    @ApiOperation("Submit order API")
    public Result<OrderSubmitVO> submit(@RequestBody @Validated OrdersSubmitDTO ordersSubmitDTO) {
        log.info("Submit order: {}", ordersSubmitDTO);
        OrderSubmitVO submitVO = orderService.submit(ordersSubmitDTO);
        return Result.success(submitVO);
    }

    @PutMapping("/payment")
    @ApiOperation("Order payment")
    public Result<OrderPaymentVO> payment(@RequestBody @Validated OrdersPaymentDTO ordersPaymentDTO) {
        log.info("Order payment: {}", ordersPaymentDTO);
        orderService.payment(ordersPaymentDTO);
        return Result.success();
    }

    @GetMapping("/historyOrders")
    @ApiOperation("Get order history")
    public Result<PageResult<OrderVO>> getHistoryOrders(OrdersPageQueryDTO ordersPageQueryDTO) {
        log.info("Order history query: {}", ordersPageQueryDTO);
        PageResult<OrderVO> orderVOPageResult = orderService.getHistoryOrders(ordersPageQueryDTO);
        return Result.success(orderVOPageResult);
    }

    @GetMapping("/orderDetail/{id}")
    @ApiOperation("Get order details")
    public Result<OrderVO> getOrderDetail(@PathVariable @ApiParam(value = "Order id", required = true) Long id) {
        log.info("Get order details, ID: {}", id);
        OrderVO orderVO = orderService.getUserOrderDetail(id);
        return Result.success(orderVO);
    }

    @PostMapping("/repetition/{id}")
    @ApiOperation("Order again")
    public Result<?> repeatOrder(@PathVariable @ApiParam(value = "Order ID", required = true) Long id) {
        log.info("Order again, ID: {}", id);
        orderService.repeatOrder(id);
        return Result.success();
    }

    @PutMapping("/cancel/{id}")
    @ApiOperation("Cancel order")
    public Result<?> cancelOrder(@PathVariable Long id) {
        log.info("Cancel order, ID: {}", id);
        orderService.userCancelOrder(id);
        return Result.success();
    }

    @GetMapping("/reminder/{id}")
    @ApiOperation("Remind shop")
    public Result<?> remindOrder(@PathVariable Long id) {
        log.info("Remind shop, ID: {}", id);
        orderService.remindOrder(id);
        return Result.success();
    }
}
