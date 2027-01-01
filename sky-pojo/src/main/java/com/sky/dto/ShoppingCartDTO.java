package com.sky.dto;

import lombok.Data;
import org.hibernate.validator.constraints.Range;

import java.io.Serializable;

@Data
public class ShoppingCartDTO implements Serializable {

    @Range(message = "dishId invalid")
    private Long dishId;
    @Range(message = "setmealId invalid")
    private Long setmealId;
    private String dishFlavor;

}
