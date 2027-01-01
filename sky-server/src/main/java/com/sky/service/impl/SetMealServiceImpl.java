package com.sky.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.RedisConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Category;
import com.sky.entity.Setmeal;
import com.sky.entity.SetmealDish;
import com.sky.exception.BusinessException;
import com.sky.exception.SetmealEnableFailedException;
import com.sky.mapper.CategoryMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetMealDishMapper;
import com.sky.mapper.SetMealMapper;
import com.sky.result.PageResult;
import com.sky.service.SetMealService;
import com.sky.utils.AliOssUtil;
import com.sky.vo.DishItemVO;
import com.sky.vo.SetmealVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SetMealServiceImpl implements SetMealService {

    @Autowired
    private SetMealMapper setMealMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private SetMealDishMapper setMealDishMapper;

    @Autowired
    private AliOssUtil aliOssUtil;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Override
    @Transactional
    public boolean saveSetMeal(SetmealDTO setmealDTO) {
        // First check whether the category ID exists
        Category category = categoryMapper.getCategoryById(setmealDTO.getCategoryId());
        if (category == null) {
            throw new BusinessException("Category ID does not exist");
        }

        // Check whether the set meal name is a duplicate
        int count = setMealMapper.getByMealName(setmealDTO.getName());
        if (count != 0) {
            throw new BusinessException("Duplicate set meal name");
        }

        // Check that the dish IDs in the set meal exist and are on sale
        List<SetmealDish> setmealDishes = setmealDTO.getSetmealDishes();
        checkDishExistAndSelling(setmealDishes);

        Setmeal setmeal = new Setmeal();
        BeanUtils.copyProperties(setmealDTO, setmeal);

        int affectRow = setMealMapper.saveSetMeal(setmeal);
        setmealDishes.forEach(setmealDish -> setmealDish.setSetmealId(setmeal.getId()));

        //Save the linked dishes
        setMealDishMapper.saveSetmealDishBatch(setmealDishes);
        deleteAllSetMealCache();

        return affectRow > 0;
    }

    @Override
    public PageResult<SetmealVO> listAllSetMeal(SetmealPageQueryDTO setmealPageQueryDTO) {
        Page<SetmealVO> setmealVOPage = PageHelper.startPage(setmealPageQueryDTO.getPage(), setmealPageQueryDTO.getPageSize())
                .doSelectPage(() -> setMealMapper.listAllSetMeal(setmealPageQueryDTO));
        return new PageResult<>(setmealVOPage.getTotal(), setmealVOPage.getResult(), setmealVOPage.getPageSize(), setmealVOPage.getPageNum());
    }

    @Override
    public SetmealVO getSetMealById(Long id) {
        SetmealVO setmealVO = setMealMapper.getSetMealById(id);
        if (setmealVO == null) {
            throw new BusinessException("Set meal ID does not exist");
        }
        return setmealVO;
    }

    @Override
    @Transactional
    public boolean updateSetMeal(SetmealDTO setmealDTO) {
        SetmealVO setmealVO = setMealMapper.getSetMealById(setmealDTO.getId());
        if (setmealVO == null) {
            throw new BusinessException("Set meal ID does not exist");
        }
        if (!setmealDTO.getName().equals(setmealVO.getName())) {
            int count = setMealMapper.getByMealName(setmealDTO.getName());
            if (count != 0) {
                throw new BusinessException("Duplicate set meal name");
            }
        }

        Setmeal setmeal = new Setmeal();
        BeanUtils.copyProperties(setmealDTO, setmeal);

        if (!setmealDTO.getImage().equals(setmealVO.getImage())) {
            // If the image path changed, delete the old OSS image
            aliOssUtil.deleteFile(setmealVO.getImage());
        }

        int affectRow = setMealMapper.updateSetMeal(setmeal);

        // Update the set meal dishes
        // Delete the old set meal dishes
        setMealDishMapper.delSetMealDishById(setmealDTO.getId());
        // Add the new set meal dishes, the dish list cannot be empty
        // Check that the dish IDs in the set meal exist and are on sale
        List<SetmealDish> setmealDishes = setmealDTO.getSetmealDishes();
        checkDishExistAndSelling(setmealDishes);
        setmealDishes.forEach(setmealDish -> setmealDish.setSetmealId(setmeal.getId()));
        setMealDishMapper.saveSetmealDishBatch(setmealDishes);
        deleteAllSetMealCache();
        return affectRow > 0;
    }

    @Override
    public boolean updateSetMealStatus(Long id, Integer status) {
        SetmealVO setmealVO = setMealMapper.getSetMealById(id);
        if (setmealVO == null) {
            throw new BusinessException("Set meal ID does not exist");
        }
        if (StatusConstant.ENABLE.equals(status)) {
            // When a set meal goes on sale, all its dishes must be on sale
            List<SetmealDish> setmealDishes = setmealVO.getSetmealDishes();
            if (CollectionUtils.isEmpty(setmealDishes)) {
                throw new SetmealEnableFailedException(MessageConstant.SETMEAL_ENABLE_FAILED);
            }
            Set<Long> dishIds = setmealDishes.stream().map(SetmealDish::getDishId).collect(Collectors.toSet());
            List<Long> sellingDishIds = dishMapper.getSellingDishListByIds(new ArrayList<>(dishIds));
            if (sellingDishIds.size() != dishIds.size()) {
                throw new SetmealEnableFailedException(MessageConstant.SETMEAL_ENABLE_FAILED);
            }
        }
        Setmeal setmeal = new Setmeal();
        BeanUtils.copyProperties(setmealVO, setmeal);
        setmeal.setStatus(status);
        int affectRow = setMealMapper.updateSetMeal(setmeal);
        deleteAllSetMealCache();
        return affectRow > 0;
    }

    @Override
    public boolean deleteSetMealByIds(List<Long> ids) {
        // Find set meals that are not on sale
        List<Long> sellingSetMealIds = setMealMapper.getSellingSetMealByIds(ids);
        List<Long> notSellingSetMealIds = ids.stream().filter(aLong -> !sellingSetMealIds.contains(aLong)).collect(Collectors.toList());

        int affectRows = 0;
        if (!CollectionUtils.isEmpty(notSellingSetMealIds)) {

            List<String> images = setMealMapper.getSetMealImagesByIds(notSellingSetMealIds);
            aliOssUtil.deleteFileBatch(images);
            // Delete set meals
            affectRows += setMealMapper.deleteSetMealByIds(notSellingSetMealIds);
            // Delete the dishes linked to the set meals
            setMealDishMapper.delSetMealDishByIds(notSellingSetMealIds);
        }
        deleteAllSetMealCache();
        return affectRows > 0;
    }

    @Override
    public List<Setmeal> getSetMealListByCategoryId(Long categoryId) {
        String jsonStr = (String) redisTemplate.opsForHash().get(RedisConstant.SHOP_CATEGORY_SETMEALS, categoryId.toString());
        if (jsonStr == null) {
            List<Setmeal> setmealList = setMealMapper.getSetMealListByCategoryId(categoryId);
            String json = JSONObject.toJSONString(setmealList);
            redisTemplate.opsForHash().put(RedisConstant.SHOP_CATEGORY_SETMEALS, categoryId.toString(), json);
            return setmealList;
        }
        // jsonStr is not empty, convert directly to List<Setmeal>
        return JSON.parseArray(jsonStr, Setmeal.class);
    }

    @Override
    public List<DishItemVO> getDishListBySetMealId(Long id) {
        List<DishItemVO> dishItemVOList = setMealDishMapper.getDishListBySetMealId(id);
        if (CollectionUtils.isEmpty(dishItemVOList)) {
            throw new BusinessException("This set meal is invalid, it has no dishes......");
        }
        return dishItemVOList;
    }

    private void checkDishExistAndSelling(List<SetmealDish> setmealDishes) {
        Set<Long> dishIds = setmealDishes.stream().map(SetmealDish::getDishId).collect(Collectors.toSet());
        List<Long> sellingDishListByIds = dishMapper.getSellingDishListByIds(new ArrayList<>(dishIds));
        if (sellingDishListByIds.size() != dishIds.size()) {
            List<Long> missingDishIds = new ArrayList<>();
            for (Long dishId : dishIds) {
                if (!sellingDishListByIds.contains(dishId)) {
                    missingDishIds.add(dishId);
                }
            }
            throw new BusinessException("Dish ID: " + missingDishIds + " is discontinued or does not exist");
        }
    }

    private void deleteAllSetMealCache() {
        redisTemplate.delete(RedisConstant.SHOP_CATEGORY_SETMEALS);
    }
}
