package com.sky.controller.admin;

import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.CategoryService;
import com.sky.valid.groups.Add;
import com.sky.valid.groups.Update;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.Range;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@Slf4j
@Validated
@RequestMapping("/admin/category")
@Api(tags = "Category management")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping("/page")
    @ApiOperation("Category page query")
    public Result<PageResult<Category>> getCategoryList(@Valid CategoryPageQueryDTO categoryPageQueryDTO) {
        log.info("Category query, params: {}", categoryPageQueryDTO);
        PageResult<Category> categoryPageResult = categoryService.getCategoryList(categoryPageQueryDTO);
        return Result.success(categoryPageResult);
    }

    @PostMapping
    @ApiOperation("Add category")
    public Result<?> addCategory(@RequestBody @Validated(Add.class) CategoryDTO categoryDTO) {
        log.info("Add category, params: {}", categoryDTO);
        boolean result = categoryService.addCategory(categoryDTO);
        return result ? Result.success() : Result.error("Add failed");
    }

    @PutMapping
    @ApiOperation("Update category")
    public Result<?> updateCategory(@RequestBody @Validated(Update.class) CategoryDTO categoryDTO) {
        log.info("Update category, params: {}", categoryDTO);
        boolean result = categoryService.updateCategory(categoryDTO);
        return result ? Result.success() : Result.error("Update failed");
    }

    @DeleteMapping
    @ApiOperation("Delete category by ID")
    public Result<?> delCategory(@RequestParam @ApiParam(value = "Category ID", required = true) Long id) {
        log.info("Delete category, params: {}", id);
        boolean result = categoryService.delCategory(id);
        return result ? Result.success() : Result.error("Delete failed");
    }

    @PostMapping("/status/{status}")
    @ApiOperation("Enable or disable category")
    public Result<?> changeCategoryStatus(
            @PathVariable
            @ApiParam(value = "Category status", allowableValues = "0, 1", required = true)
            @Range(max = 1L, message = "status invalid")
            Integer status,

            @RequestParam
            @ApiParam(value = "Category ID", required = true)
            Long id
    ) {
        log.info("Update category status, status: {}, ID: {}", status, id);
        boolean result = categoryService.changeCategoryStatus(id, status);
        return result ? Result.success() : Result.error("Update failed");
    }

    @GetMapping("/list")
    @ApiOperation("Query categories by type")
    public Result<List<Category>> listCategoryByType(
            @RequestParam
            @ApiParam(value = "Category type", allowableValues = "1, 2", required = true)
            @Range(min = 1L, max = 2L, message = "Invalid category type")
            Integer type
    ) {
        log.info("Query categories by type, params: {}", type);
        List<Category> categories = categoryService.listCategoryByType(type);
        return Result.success(categories);
    }

}
