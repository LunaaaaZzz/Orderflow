package com.sky.controller.admin;

import com.sky.dto.OrdersCancelDTO;
import com.sky.dto.OrdersConfirmDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersRejectionDTO;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.OrderService;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController("AdminOrderController")
@Slf4j
@Api(tags = "Order management APIs")
@Validated
@RequestMapping("/admin/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping("/conditionSearch")
    @ApiOperation("Order search")
    public Result<PageResult<OrderVO>> getOrderListByCondition(OrdersPageQueryDTO ordersPageQueryDTO) {
        log.info("Admin order page query, {}", ordersPageQueryDTO);
        PageResult<OrderVO> orderVOPageResult = orderService.getOrderListByCondition(ordersPageQueryDTO);
        return Result.success(orderVOPageResult);
    }

    @GetMapping("/details/{id}")
    @ApiOperation("Get order details")
    public Result<OrderVO> getOrderDetail(@PathVariable @ApiParam(value = "Order ID", required = true) Long id) {
        log.info("Get order details, ID: {}", id);
        OrderVO orderVO = orderService.getOrderDetail(id);
        return Result.success(orderVO);
    }

    @PutMapping("/confirm")
    @ApiOperation("Accept order")
    public Result<?> confirmOrder(@RequestBody @Valid OrdersConfirmDTO confirmDTO) {
        log.info("Admin accepts order: {}", confirmDTO);
        orderService.confirmOrder(confirmDTO.getId());
        return Result.success();
    }

    @GetMapping("/statistics")
    @ApiOperation("Order counts by status")
    public Result<OrderStatisticsVO> statistics() {
        log.info("Count orders in each status");
        OrderStatisticsVO statisticsVO = orderService.statistics();
        return Result.success(statisticsVO);
    }

    @PutMapping("/rejection")
    @ApiOperation("Reject order")
    public Result<?> rejectOrder(@RequestBody @Valid OrdersRejectionDTO ordersRejectionDTO) {
        log.info("Reject order, ID: {}, rejection reason: {}", ordersRejectionDTO.getId(), ordersRejectionDTO.getRejectionReason());
        orderService.rejectOrder(ordersRejectionDTO);
        return Result.success();
    }

    @PutMapping("/cancel")
    @ApiOperation("Cancel order")
    public Result<?> cancelOrder(@RequestBody @Valid OrdersCancelDTO ordersCancelDTO) {
        log.info("Admin cancels order, ID: {}, Cancellation reason: {}", ordersCancelDTO.getId(), ordersCancelDTO.getCancelReason());
        orderService.adminCancelOrder(ordersCancelDTO);
        return Result.success();
    }

    @PutMapping("/delivery/{id}")
    @ApiOperation("Deliver order")
    public Result<?> deliveryOrder(@PathVariable @ApiParam(value = "Order ID", required = true) Long id) {
        log.info("Deliver order, ID: {}", id);
        orderService.deliveryOrder(id);
        return Result.success();
    }

    @PutMapping("/complete/{id}")
    @ApiOperation("Complete order")
    public Result<?> completeOrder(@PathVariable @ApiParam(value = "Order ID", required = true) Long id) {
        log.info("Complete order, ID: {}", id);
        orderService.completeOrder(id);
        return Result.success();
    }
}
