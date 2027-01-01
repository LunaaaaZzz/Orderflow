package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.StatusConstant;
import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.exception.BusinessException;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.CategoryMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetMealMapper;
import com.sky.result.PageResult;
import com.sky.service.CategoryService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private SetMealMapper setMealMapper;

    @Override
    public Category getCategoryById(Long id) {
        return categoryMapper.getCategoryById(id);
    }

    @Override
    public int getCategoryByName(String categoryName) {
        return categoryMapper.getCategoryByName(categoryName);
    }

    @Override
    public boolean changeCategoryStatus(Long id, Integer status) {
        //Check whether the id exists
        Category category = getCategoryById(id);
        if (category == null) throw new BusinessException("Category ID does not exist");

        category.setStatus(status);
//        category.setUpdateTime(LocalDateTime.now());
//        category.setUpdateUser(BaseContext.getCurrentId());

        int affectRow = categoryMapper.updateCategory(category);

        return affectRow > 0;
    }

    @Override
    public List<Category> listCategoryByType(Integer type) {
        return categoryMapper.listCategoryByType(type);
    }

    @Override
    public List<Category> listAllCategory() {
        return categoryMapper.listAllCategory();
    }

    @Override
    public PageResult<Category> getCategoryList(CategoryPageQueryDTO categoryPageQueryDTO) {
        Page<Category> categoryPage = PageHelper.startPage(categoryPageQueryDTO.getPage(), categoryPageQueryDTO.getPageSize())
                .doSelectPage(() -> categoryMapper.getCategoryList(categoryPageQueryDTO));
        return new PageResult<>(categoryPage.getTotal(), categoryPage.getResult(), categoryPage.getPageSize(), categoryPage.getPageNum());
    }

    @Override
    public boolean addCategory(CategoryDTO categoryDTO) {
        // Category name must be unique
        // Find category by name
        int count = getCategoryByName(categoryDTO.getName());
        if (count > 0) throw new BusinessException("Category name already exists, please enter another");

        Category category = new Category();
        BeanUtils.copyProperties(categoryDTO, category);
        category.setStatus(StatusConstant.DISABLE);
//        category.setCreateTime(LocalDateTime.now());
//        category.setUpdateTime(LocalDateTime.now());
//        category.setCreateUser(BaseContext.getCurrentId());
//        category.setUpdateUser(BaseContext.getCurrentId());

        int affectRow = categoryMapper.addCategory(category);
        return affectRow > 0;
    }

    @Override
    public boolean updateCategory(CategoryDTO categoryDTO) {
        //Check whether the id exists
        Category category = getCategoryById(categoryDTO.getId());
        if (category == null) throw new BusinessException("Category ID does not exist");

        // Check whether the category name in the DTO matches the one in the database
        // If it matches, nothing to do; otherwise check whether the name is already used
        if (!categoryDTO.getName().equals(category.getName())) {
            int count = getCategoryByName(categoryDTO.getName());
            if (count > 0) throw new BusinessException("Category name already exists, please enter another");
        }

        BeanUtils.copyProperties(categoryDTO, category);
//        category.setUpdateUser(BaseContext.getCurrentId());
//        category.setUpdateTime(LocalDateTime.now());

        int affectRow = categoryMapper.updateCategory(category);
        return affectRow > 0;
    }

    @Override
    public boolean delCategory(Long id) {
        //Check whether the id exists
        Category category = getCategoryById(id);
        if (category == null) throw new BusinessException("Category ID does not exist");

        //Check whether the category has dishes
        int dishCount = dishMapper.getCountByCategoryId(id);
        int setMealCount = setMealMapper.getCountByCategoryId(id);
        if (dishCount > 0 || setMealCount > 0) {
            throw new DeletionNotAllowedException("Delete failed, this category still has set meals or dishes");
        }

        int affectRow = categoryMapper.delCategoryById(id);
        return affectRow > 0;
    }
}
