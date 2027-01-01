package com.sky.controller.user;

import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController("userDishController")
@RequestMapping("/user/dish")
@Slf4j
@Api(tags = "Dish APIs")
@Validated
public class DishController {
    @Autowired
    private DishService dishService;

    /**
     * Get dishes by category ID
     *
     * @param categoryId
     * @return
     */
    @GetMapping("/list")
    @ApiOperation("Get dishes by category ID")
    public Result<List<DishVO>> list(@RequestParam Long categoryId) {
        log.info("Get dishes by category ID, category ID: {}", categoryId);
        List<DishVO> dishVOList = dishService.getDishVoListByCategoryId(categoryId);
        return Result.success(dishVOList);
    }

}
