package com.sky.dto;

import com.sky.valid.groups.Add;
import com.sky.valid.groups.Update;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@ApiModel("Category model")
public class CategoryDTO implements Serializable {

    //Primary key
    @ApiModelProperty("Category ID")
    @NotNull(groups = Update.class, message = "Category ID is required")
    private Long id;

    //Type: 1 dish category, 2 set meal category
    @ApiModelProperty(value = "Type", allowableValues = "1, 2", required = true)
    @Range(min = 1L, max = 2L, message = "Invalid category type, please enter 1 or 2")
    @NotNull(groups = Add.class, message = "Type is required")
    private Integer type;

    //Category name
    @ApiModelProperty(value = "Category name", required = true)
    @NotBlank(message = "Category name is required")
    private String name;

    //Sort order
    @ApiModelProperty(value = "Sort value", required = true)
    @NotNull(message = "Sort value is required")
    private Integer sort;

}
