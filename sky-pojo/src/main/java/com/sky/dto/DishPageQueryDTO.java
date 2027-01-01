package com.sky.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;
import lombok.Data;
import org.hibernate.validator.constraints.Range;

import java.io.Serializable;

@Data
@ApiModel("Dish page query model")
public class DishPageQueryDTO implements Serializable {

    @ApiModelProperty("Page number")
    private int page = 1;

    @ApiModelProperty("Page size")
    private int pageSize = 10;

    @ApiModelProperty("Dish name to search")
    private String name;

    //Category id
    @ApiModelProperty("Category ID")
    private Integer categoryId;

    //Status: 0 disabled, 1 enabled
    @ApiModelProperty("Dish status")
    @Range(max = 1L, message = "Invalid dish status")
    private Integer status;

}
