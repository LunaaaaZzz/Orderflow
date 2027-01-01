package com.sky.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Range;

import java.io.Serializable;

@Data
@ApiModel("Category query model")
public class CategoryPageQueryDTO implements Serializable {

    //Page number
    @ApiModelProperty(value = "Page number", required = true)
    private int page = 1;

    //Records per page
    @ApiModelProperty(value = "Records per page", required = true)
    private int pageSize = 10;

    //Category name
    @ApiModelProperty("Category name")
    private String name;

    //Category type: 1 dish category, 2 set meal category
    @ApiModelProperty(value = "Category type", allowableValues = "1, 2")
    @Range(min = 1L, max = 2L, message = "Invalid category type")
    private Integer type;
}
