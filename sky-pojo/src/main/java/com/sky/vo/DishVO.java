package com.sky.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.sky.entity.DishFlavor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DishVO implements Serializable {

    private Long id;
    //Dish name
    private String name;
    //Dish category id
    private Long categoryId;
    //Dish price
    private BigDecimal price;
    //Image
    private String image;
    //Description
    private String description;
    //0 discontinued, 1 on sale
    private Integer status;
    //Update time
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
    //Category name
    private String categoryName;
    //Flavors of the dish
    private List<DishFlavor> flavors;

    //private Integer copies;
}
