package com.sky.dto;

import com.sky.entity.DishFlavor;
import com.sky.valid.groups.Update;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Range;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@ApiModel("Dish model")
public class DishDTO implements Serializable {

    @ApiModelProperty("Dish id")
    @NotNull(groups = Update.class, message = "Dish ID is required")
    private Long id;

    //Dish name
    @ApiModelProperty("Dish name")
    @NotBlank(message = "Dish name is required")
    private String name;

    //Dish category id
    @ApiModelProperty("Dish category ID")
    @NotNull(message = "Dish category ID is required")
    private Long categoryId;

    //Dish price
    @ApiModelProperty("Dish price")
    @NotNull(message = "Dish price is required")
    @Range(message = "Invalid dish price")
    private BigDecimal price;

    //Image
    @ApiModelProperty("Dish image")
    @NotBlank(message = "Dish image is required")
    private String image;

    //Description
    @ApiModelProperty("Dish description")
    private String description;

    //0 discontinued, 1 on sale
    @ApiModelProperty(value = "Dish status", allowableValues = "1,0")
    @Range(max = 1L, message = "Invalid dish status")
    private Integer status;

    //Flavors
    @ApiModelProperty("Dish flavors")
    @Valid
    private List<DishFlavor> flavors = new ArrayList<>();

}
