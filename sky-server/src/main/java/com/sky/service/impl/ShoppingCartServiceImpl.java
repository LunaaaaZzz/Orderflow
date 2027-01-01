package com.sky.service.impl;

import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.Dish;
import com.sky.entity.ShoppingCart;
import com.sky.exception.BusinessException;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetMealMapper;
import com.sky.mapper.ShoppingCartMapper;
import com.sky.service.ShoppingCartService;
import com.sky.vo.SetmealVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ShoppingCartServiceImpl implements ShoppingCartService {

    @Autowired
    private ShoppingCartMapper shoppingCartMapper;

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private SetMealMapper setMealMapper;

    @Override
    public boolean addShoppingCart(ShoppingCartDTO shoppingCartDTO) {
        Long currentId = BaseContext.getCurrentId();

        ShoppingCart cartItem = getShoppingCartItem(currentId, shoppingCartDTO);
        Long dishId = shoppingCartDTO.getDishId();
        Long setmealId = shoppingCartDTO.getSetmealId();
        if (cartItem != null) {
            // If the cart item exists, increase its quantity by+1
            cartItem.setNumber(cartItem.getNumber() + 1);
            int affectRow = shoppingCartMapper.updateCartItem(cartItem);
            return affectRow > 0;
        }
        // If the cart item is not found, this is the first time it is added
        if (dishId != null) {
            // Adding a dish to the cart
            Dish dish = dishMapper.getDishById(dishId);
            if (dish == null || !StatusConstant.ENABLE.equals(dish.getStatus())) {
                throw new BusinessException("Dish does not exist or is discontinued: " + dishId);
            }
            cartItem = ShoppingCart.builder()
                    .dishId(dish.getId())
                    .image(dish.getImage())
                    .name(dish.getName())
                    .dishFlavor(shoppingCartDTO.getDishFlavor())
                    .amount(dish.getPrice())
                    .build();
        }else {
            // Adding a set meal to the cart
            SetmealVO setmealVO = setMealMapper.getSetMealById(setmealId);
            if (setmealVO == null || !StatusConstant.ENABLE.equals(setmealVO.getStatus())) {
                throw new BusinessException("Set meal does not exist or is discontinued: " + setmealId);
            }
            cartItem = ShoppingCart.builder()
                    .setmealId(setmealVO.getId())
                    .image(setmealVO.getImage())
                    .name(setmealVO.getName())
                    .amount(setmealVO.getPrice())
                    .build();
        }
        cartItem.setNumber(1);
        cartItem.setUserId(currentId);
        cartItem.setCreateTime(LocalDateTime.now());
        int affectRow = shoppingCartMapper.saveItem(cartItem);

        return affectRow > 0;
    }

    @Override
    public List<ShoppingCart> listShoppingCart() {
        return shoppingCartMapper.listShoppingCart(BaseContext.getCurrentId());
    }

    @Override
    public boolean clearShoppingCart() {
        int affectRows = shoppingCartMapper.clearShoppingCart(BaseContext.getCurrentId());
        return affectRows >= 0;
    }

    @Override
    public boolean subShoppingCart(ShoppingCartDTO shoppingCartDTO) {
        Long currentId = BaseContext.getCurrentId();
        ShoppingCart cartItem = getShoppingCartItem(currentId, shoppingCartDTO);
        if (cartItem == null) {
            // Item not found in the shopping cart
            if (shoppingCartDTO.getDishId() != null) {
                throw new BusinessException("Dish ID not found: " + shoppingCartDTO.getDishId());
            }
            throw new BusinessException("Set meal ID not found: " + shoppingCartDTO.getSetmealId());
        }
        Integer number = cartItem.getNumber();
        int affectRow;
        if (number == 1) {
            // If only 1 is left, delete the cart item
            affectRow = shoppingCartMapper.deleteCartItem(cartItem.getId());
        }else {
            // Update item quantity
            cartItem.setNumber(cartItem.getNumber() - 1);
            affectRow = shoppingCartMapper.updateCartItem(cartItem);
        }
        return affectRow > 0;
    }

    @Override
    public ShoppingCart getShoppingCartItem(Long userId, ShoppingCartDTO shoppingCartDTO) {
        Long dishId = shoppingCartDTO.getDishId();
        Long setmealId = shoppingCartDTO.getSetmealId();
        if ((dishId == null && setmealId == null) || (dishId != null && setmealId != null)) {
            // Business check: cannot add to cart when both ids are empty
            throw new BusinessException("Invalid parameters~");
        }
        return shoppingCartMapper.getShoppingCartItem(userId, shoppingCartDTO);
    }
}
