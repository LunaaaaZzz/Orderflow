package com.sky.entity;

import com.sky.valid.groups.Update;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * Dish flavors
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("Dish flavors")
public class DishFlavor implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("Flavors ID")
    private Long id;

    //Dish id
    @ApiModelProperty("Dish ID")
    private Long dishId;

    //Flavor name
    @ApiModelProperty("Flavor name")
    @NotBlank(message = "Flavor name is required")
    private String name;

    //Flavor values list
    @ApiModelProperty("Flavor values")
    @NotBlank(message = "Flavor values are required")
    private String value;

}
