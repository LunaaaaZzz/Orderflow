package com.sky.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.sky.entity.SetmealDish;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SetmealVO implements Serializable {

    private Long id;

    //Category id
    private Long categoryId;

    //Set meal name
    private String name;

    //Set meal price
    private BigDecimal price;

    //Status 0:disabled 1:Enabled
    private Integer status;

    //Description
    private String description;

    //Image
    private String image;

    //Update time
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    //Category name
    private String categoryName;

    //Set meal and dish relations
    private List<SetmealDish> setmealDishes;
}
