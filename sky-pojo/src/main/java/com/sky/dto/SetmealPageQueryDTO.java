package com.sky.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Range;

import java.io.Serializable;

@Data
@ApiModel("Set meal page query model")
public class SetmealPageQueryDTO implements Serializable {

    @ApiModelProperty(value = "Page number", required = true)
    private int page = 1;

    @ApiModelProperty(value = "Records per page", required = true)
    private int pageSize = 10;

    @ApiModelProperty("Set meal name")
    private String name;

    //Category id
    @ApiModelProperty("Category ID")
    private Integer categoryId;

    //Status: 0 disabled, 1 enabled
    @ApiModelProperty(value = "Set meal sale status", allowableValues = "0, 1")
    @Range(max = 1L, message = "Invalid set meal sale status")
    private Integer status;

}
