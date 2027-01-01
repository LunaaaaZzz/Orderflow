package com.sky.controller.admin;

import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.SetMealService;
import com.sky.valid.groups.Add;
import com.sky.valid.groups.Update;
import com.sky.vo.SetmealVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.Range;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotEmpty;
import java.util.List;

@RestController
@Slf4j
@Validated
@RequestMapping("/admin/setmeal")
@Api(tags = "Set meal APIs")
public class SetMealController {

    @Autowired
    private SetMealService setMealService;

    @ApiOperation("Add set meal")
    @PostMapping
    public Result<?> saveSetMeal(@RequestBody @Validated(Add.class) SetmealDTO setmealDTO) {
        log.info("Add set meal: {}", setmealDTO);
        boolean result = setMealService.saveSetMeal(setmealDTO);
        return result ? Result.success() : Result.error("Add failed");
    }

    @ApiOperation("Set meal page query")
    @GetMapping("/page")
    public Result<PageResult<SetmealVO>> listAllSetMeal(SetmealPageQueryDTO setmealPageQueryDTO) {
        log.info("Set meal page query: {}", setmealPageQueryDTO);
        PageResult<SetmealVO> setmealVOPageResult = setMealService.listAllSetMeal(setmealPageQueryDTO);
        return Result.success(setmealVOPageResult);
    }

    @ApiOperation("Get set meal by ID")
    @GetMapping("{id}")
    public Result<SetmealVO> getSetMealById(@PathVariable Long id) {
        log.info("Get set meal by ID: {}", id);
        SetmealVO setmealVO = setMealService.getSetMealById(id);
        return Result.success(setmealVO);
    }

    @ApiOperation("Update set meal")
    @PutMapping
    public Result<?> updateSetMeal(@RequestBody @Validated(Update.class) SetmealDTO setmealDTO) {
        log.info("Update set meal: {}", setmealDTO);
        boolean result = setMealService.updateSetMeal(setmealDTO);
        return result ? Result.success() : Result.error("Update failed");
    }

    @ApiOperation("Update set meal status")
    @PostMapping("/status/{status}")
    public Result<?> updateSetMealStatus(
            @PathVariable
            @ApiParam(value = "Set meal status", allowableValues = "0, 1", required = true)
            @Range(max = 1L, message = "Invalid status")
            Integer status,

            @ApiParam(value = "Set meal ID", required = true)
            @RequestParam
            Long id
    ) {
        log.info("Update set meal status, set meal ID: {}, status: {}", id, status);
        boolean result = setMealService.updateSetMealStatus(id, status);
        return result ? Result.success() : Result.error("Update failed");
    }

    @ApiOperation("Batch delete set meals")
    @DeleteMapping
    public Result<?> deleteSetMeal(@RequestParam @NotEmpty(message = "id is required") List<Long> ids) {
        log.info("Batch delete set meals: {}", ids);
        boolean result = setMealService.deleteSetMealByIds(ids);
        return result ? Result.success() : Result.error("Delete failed");
    }
}
