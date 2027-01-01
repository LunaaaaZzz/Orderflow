package com.sky.controller.user;

import com.sky.entity.Setmeal;
import com.sky.result.Result;
import com.sky.service.SetMealService;
import com.sky.vo.DishItemVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController("userSetMealController")
@RequestMapping("/user/setmeal")
@Api(tags = "Set meal APIs")
@Slf4j
@Validated
public class SetMealController {
    @Autowired
    private SetMealService setMealService;

    /**
     * Conditional query
     *
     * @param categoryId
     * @return
     */
    @GetMapping("/list")
    @ApiOperation("Get set meals by category ID")
    public Result<List<Setmeal>> list(@RequestParam Long categoryId) {
        log.info("Get set meals by category ID, category ID: {}", categoryId);
        List<Setmeal> setmealList = setMealService.getSetMealListByCategoryId(categoryId);
        return Result.success(setmealList);
    }

    /**
     * Get dishes in a set meal by set meal ID
     *
     * @param id
     * @return
     */
    @GetMapping("/dish/{id}")
    @ApiOperation("Get dishes in a set meal by set meal ID")
    public Result<List<DishItemVO>> dishList(@PathVariable Long id) {
        log.info("Get dishes in a set meal, set meal ID: {}", id);
        List<DishItemVO> dishItemVOList = setMealService.getDishListBySetMealId(id);
        return Result.success(dishItemVOList);
    }
}
