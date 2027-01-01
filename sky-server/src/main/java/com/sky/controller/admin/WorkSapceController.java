package com.sky.controller.admin;

import com.sky.result.Result;
import com.sky.service.WorkSpaceService;
import com.sky.vo.BusinessDataVO;
import com.sky.vo.DishOverViewVO;
import com.sky.vo.OrderOverViewVO;
import com.sky.vo.SetmealOverViewVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@Api(tags = "Workspace APIs")
@RequestMapping("/admin/workspace")
@Validated
public class WorkSapceController {

    @Autowired
    private WorkSpaceService workSpaceService;

    @GetMapping("/overviewOrders")
    @ApiOperation("Get order management data")
    public Result<OrderOverViewVO> getOverviewOrders() {
        log.info("Get order management data");
        OrderOverViewVO orderOverViewVO = workSpaceService.getOverviewOrders();
        return Result.success(orderOverViewVO);
    }

    @GetMapping("/overviewDishes")
    @ApiOperation("Get dish overview")
    public Result<DishOverViewVO> getOverviewDishes() {
        log.info("Get dish overview");
        DishOverViewVO dishOverViewVO = workSpaceService.getOverviewDishes();
        return Result.success(dishOverViewVO);
    }

    @GetMapping("/overviewSetmeals")
    @ApiOperation("Get set meal overview")
    public Result<SetmealOverViewVO> getOverviewSetmeals() {
        log.info("Get dish overview");
        SetmealOverViewVO setmealOverViewVO = workSpaceService.getOverviewSetmeals();
        return Result.success(setmealOverViewVO);
    }

    @GetMapping("/businessData")
    @ApiOperation("Get business data")
    public Result<BusinessDataVO> getBusinessData() {
        log.info("Get business data for today");
        BusinessDataVO businessDataVO = workSpaceService.getBusinessData();
        return Result.success(businessDataVO);
    }
}
