package com.sky.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@ApiModel("Order payment request model")
public class OrdersPaymentDTO implements Serializable {

    //Order number
    @ApiModelProperty(value = "Order number", required = true)
    @NotBlank(message = "Order number is required")
    private String orderNumber;

    //Payment method
    @ApiModelProperty(value = "Payment method", required = true)
    @NotNull(message = "Payment method is required")
    @Range(min = 1L, max = 2L, message = "Invalid payment method")
    private Integer payMethod = 1;

}
