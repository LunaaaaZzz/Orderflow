package com.sky.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.RedisConstant;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Category;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.exception.BusinessException;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.*;
import com.sky.result.PageResult;
import com.sky.service.DishService;
import com.sky.utils.AliOssUtil;
import com.sky.vo.DishVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.List;

@Service
public class DishServiceImpl implements DishService {

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private DishFlavorMapper dishFlavorMapper;

    @Autowired
    private SetMealDishMapper setMealDishMapper;

    @Autowired
    private AliOssUtil aliOssUtil;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Override
    public PageResult<DishVO> getDishList(DishPageQueryDTO dishPageQueryDTO) {
        Page<DishVO> dishVoPage = PageHelper.startPage(dishPageQueryDTO.getPage(), dishPageQueryDTO.getPageSize())
                .doSelectPage(() -> dishMapper.getDishVoList(dishPageQueryDTO));
        return new PageResult<>(dishVoPage.getTotal(), dishVoPage.getResult(), dishVoPage.getPageSize(), dishVoPage.getPageNum());
    }

    @Override
    @Transactional // Touches multiple tables so it needs a transaction; avoid long transactions
    public boolean saveDish(DishDTO dishDTO) {
        // Check whether the dish name is a duplicate
        Dish dish = dishMapper.getDishByDishName(dishDTO.getName());
        if (dish != null) {
            throw new BusinessException("Duplicate dish name");
        }

        // Check whether the category ID exists
        Category category = categoryMapper.getCategoryById(dishDTO.getCategoryId());
        if (category == null) {
            throw new BusinessException("Category ID does not exist");
        }

        dish = new Dish();
        BeanUtils.copyProperties(dishDTO, dish);
        int affectRow = dishMapper.saveDish(dish);

        // Insert into the flavor table
        List<DishFlavor> dishFlavors = dishDTO.getFlavors();
        int affectRows = 0;
        if (!CollectionUtils.isEmpty(dishFlavors)) {
            Long dishID = dish.getId();
            dishFlavors.forEach(dishFlavor -> dishFlavor.setDishId(dishID));
            // Insert only when the flavor list is not empty
            affectRows = dishFlavorMapper.saveBatch(dishFlavors);
        }
        deleteAllDishCache();

        return affectRow > 0 && affectRows >= 0;
    }

    @Override
    @Transactional
    public boolean deleteDishByIds(List<Long> ids) {
        // Check whether any dish to delete is on sale
        List<Long> sellingDishIds = dishMapper.getSellingDishListByIds(ids);
        if (sellingDishIds.size() != 0) {
            throw new DeletionNotAllowedException("Delete failed, dish ID: " + sellingDishIds + " is on sale");
        }
        // Check whether the dish IDs are linked to set meals
        List<Long> setMealWithDish = setMealDishMapper.getCountByDishIds(ids);
        if (setMealWithDish.size() != 0) {
            throw new DeletionNotAllowedException("Delete failed, dish ID: " + setMealWithDish + " is linked to a set meal");
        }
        // Find the image URLs of the dishes to delete
        List<String> images = dishMapper.getDishImagesByIds(ids);
        // Delete dishes
        int affectRows = dishMapper.deleteByIds(ids);

        // Delete the flavors of the dishes
        affectRows *= dishFlavorMapper.deleteByDishIds(ids);
        deleteAllDishCache();

        // Delete the files in Aliyun OSS
        aliOssUtil.deleteFileBatch(images);

        return affectRows >= 0;
    }

    @Override
    public DishVO getDishVOById(Long id) {
        DishVO dishVO = dishMapper.getDishVOById(id);
        if (dishVO == null) {
            throw new BusinessException("Dish ID does not exist");
        }
        return dishVO;
    }

    @Override
    @Transactional
    public boolean updateDish(DishDTO dishDTO) {
        Dish dish = dishMapper.getDishById(dishDTO.getId());
        if (dish == null) {
            throw new BusinessException("Dish ID does not exist");
        }

        // When the dish name from the database differs from the new name, check whether the new name is a duplicate
        if (!dishDTO.getName().equals(dish.getName())) {
            if (dishMapper.getDishByDishName(dishDTO.getName()) != null) {
                throw new BusinessException("Duplicate dish name");
            }
        }

        if (!dish.getImage().equals(dishDTO.getImage())) {
            // If the image changed, update the image in Aliyun OSS
            aliOssUtil.deleteFile(dish.getImage());
        }

        BeanUtils.copyProperties(dishDTO, dish);
        // Update dish
        int affectRow = dishMapper.updateDish(dish);

        // Update flavors
        List<DishFlavor> dishFlavors = dishDTO.getFlavors();
        // Delete the existing rows first, then insert
        dishFlavorMapper.deleteByDishIds(Collections.singletonList(dish.getId()));
        // Insert only when dishFlavors is not empty
        if (!CollectionUtils.isEmpty(dishFlavors)) {
            dishFlavors.forEach(dishFlavor -> dishFlavor.setDishId(dishDTO.getId()));
            dishFlavorMapper.saveBatch(dishFlavors);
        }
        deleteAllDishCache();
        return affectRow > 0;
    }

    @Override
    public boolean updateDishStatus(Long id, Integer status) {
        Dish dish = dishMapper.getDishById(id);
        if (dish == null) {
            throw new BusinessException("Dish ID does not exist");
        }
        // A dish linked to a set meal cannot be discontinued
        List<Long> setMealWithDish = setMealDishMapper.getCountByDishIds(Collections.singletonList(id));
        if (setMealWithDish.size() != 0 && status == 0) {
            throw new BusinessException("Failed to update status, dish ID: " + setMealWithDish + " is linked to a set meal");
        }
        dish.setStatus(status);
        int affectRow = dishMapper.updateDish(dish);
        // Clear the dish cache
        deleteAllDishCache();

        return affectRow > 0;
    }

    @Override
    public List<Dish> getDishListByCategoryId(Long categoryId) {
        return dishMapper.getDishListByCategoryId(categoryId);
    }

    @Override
    public List<DishVO> getDishVoListByCategoryId(Long categoryId) {

        String jsonStr = (String) redisTemplate.opsForHash().get(RedisConstant.SHOP_CATEGORY_DISHES, categoryId.toString());

        if (jsonStr == null) {
            // If the object is empty, load it from the database
            List<DishVO> dishVOList = dishMapper.getDishVoListByCategoryId(categoryId);
            String json = JSONObject.toJSONString(dishVOList);
            redisTemplate.opsForHash().put(RedisConstant.SHOP_CATEGORY_DISHES, categoryId.toString(), json);
            return dishVOList;
        }
        // If jsonStr is not empty, convert it to List<DishVo>
        return JSONArray.parseArray(jsonStr, DishVO.class);
    }

    // Delete all dish cache entries
    private void deleteAllDishCache() {
        redisTemplate.delete(RedisConstant.SHOP_CATEGORY_DISHES);
    }
}
