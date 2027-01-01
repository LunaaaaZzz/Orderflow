package com.sky.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel("Employee list query")
public class EmployeePageQueryDTO implements Serializable {

    //Employee name
    @ApiModelProperty("Employee name")
    private String name;

    //Page number
    @ApiModelProperty("Page number")
    private int page = 1;

    //Records per page
    @ApiModelProperty("Page size")
    private int pageSize = 10;

}
