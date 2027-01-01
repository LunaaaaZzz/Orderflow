package com.sky.dto;

import com.sky.entity.SetmealDish;
import com.sky.valid.groups.Update;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Range;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@ApiModel("Set meal model")
public class SetmealDTO implements Serializable {

    @ApiModelProperty("Set meal ID")
    @NotNull(groups = Update.class, message = "Set meal ID is required")
    private Long id;

    //Category id
    @ApiModelProperty(value = "Category ID", required = true)
    @NotNull(message = "Category ID is required")
    private Long categoryId;

    //Set meal name
    @ApiModelProperty(value = "Set meal name", required = true)
    @NotBlank(message = "Set meal name is required")
    private String name;

    //Set meal price
    @ApiModelProperty(value = "Set meal price", required = true)
    @NotNull(message = "Set meal price is required")
    @Range(message = "Invalid set meal price")
    private BigDecimal price;

    //Status 0:disabled 1:Enabled
    @ApiModelProperty(value = "Set meal status", allowableValues = "0, 1", required = true)
    @NotNull(message = "Status is required")
    @Range(max = 1L, message = "Invalid status")
    private Integer status;

    //Description
    @ApiModelProperty("Set meal description")
    private String description;

    //Image
    @ApiModelProperty("Set meal image")
    @NotBlank(message = "Set meal image is required")
    private String image;

    //Set meal dishes
    @Valid
    @NotEmpty(message = "Set meal dishes are required")
    private List<SetmealDish> setmealDishes;

}
