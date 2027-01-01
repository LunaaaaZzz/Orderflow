package com.sky.controller.admin;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.valid.groups.Add;
import com.sky.valid.groups.Update;
import com.sky.vo.DishVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.Range;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import java.util.Arrays;
import java.util.List;

@RestController
@Slf4j
@RequestMapping("/admin/dish")
@Validated
@Api(tags = "Dish APIs")
public class DishController {

    @Autowired
    private DishService dishService;

    @ApiOperation("Add dish")
    @PostMapping
    public Result<?> saveDish(@RequestBody @Validated(Add.class) DishDTO dishDTO) {
        boolean result = dishService.saveDish(dishDTO);
        return result ? Result.success() : Result.error("Failed to add dish");
    }

    @ApiOperation("Dish page query")
    @GetMapping("/page")
    public Result<PageResult<DishVO>> getDishList(@Valid DishPageQueryDTO dishPageQueryDTO) {
        PageResult<DishVO> dishVOPageResult = dishService.getDishList(dishPageQueryDTO);
        return Result.success(dishVOPageResult);
    }

    @ApiOperation("Delete dishes")
    @DeleteMapping
    public Result<?> deleteDish(
            @RequestParam
            @ApiParam("Dishes to delete ID")
            @NotEmpty(message = "Dish ID is required")
            List<Long> ids
    ) {
        log.info("Delete dishes: {}", ids);
        boolean result = dishService.deleteDishByIds(ids);
        return result ? Result.success() : Result.error("Delete failed");
    }

    @ApiOperation("Get dish by ID")
    @GetMapping("{id}")
    public Result<DishVO> getDishVOById(@PathVariable Long id) {
        log.info("Get dish: {}", id);
        DishVO dishVO = dishService.getDishVOById(id);
        return Result.success(dishVO);
    }

    @ApiOperation("Update dish")
    @PutMapping
    public Result<?> updateDish(@RequestBody @Validated(Update.class) DishDTO dishDTO) {
        log.info("Update dish: {}", dishDTO);
        boolean result = dishService.updateDish(dishDTO);
        return result ? Result.success() : Result.error("Update failed");
    }

    @ApiOperation("Start or stop selling a dish")
    @PostMapping("/status/{status}")
    public Result<?> updateDishStatus(
            @PathVariable
            @Range(max = 1L, message = "Invalid dish status")
            @ApiParam(value = "Dish status", allowableValues = "0, 1", required = true)
            Integer status,

            @ApiParam(value = "Dish ID", required = true)
            @RequestParam
            Long id
    ) {
        log.info("Update dish status: id: {}, status: {}", id, status);
        boolean result = dishService.updateDishStatus(id, status);
        return result ? Result.success() : Result.error("Update failed");
    }

    @ApiOperation("Get dishes by category ID")
    @GetMapping("/list")
    public Result<List<Dish>> listDishByCategoryId(@RequestParam Long categoryId) {
        log.info("Get dishes by category ID: {}", categoryId);
        List<Dish> dishes = dishService.getDishListByCategoryId(categoryId);
        return Result.success(dishes);
    }
}
