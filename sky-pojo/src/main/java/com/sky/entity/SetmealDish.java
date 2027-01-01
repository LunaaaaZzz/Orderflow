package com.sky.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Set meal dishes
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("Dish in a set meal")
public class SetmealDish implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    //Set meal id
    private Long setmealId;

    //Dish id
    @ApiModelProperty(value = "Dish ID", required = true)
    @NotNull(message = "Dish ID is required")
    private Long dishId;

    //Dish name (redundant field)
    private String name;

    //Dish original price
    @ApiModelProperty(value = "Dish original price", required = true)
    @Range(message = "Invalid dish original price")
    private BigDecimal price;

    //Copies
    @ApiModelProperty(value = "Dish copies", required = true)
    @Range(min = 1L, message = "Invalid dish copies")
    private Integer copies;
}
