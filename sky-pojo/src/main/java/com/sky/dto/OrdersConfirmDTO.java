package com.sky.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class OrdersConfirmDTO implements Serializable {

    @ApiModelProperty("Order ID")
    @NotNull(message = "Order ID is required")
    private Long id;
    //Order status: 1 pending payment, 2 awaiting confirmation, 3 confirmed, 4 out for delivery, 5 completed, 6 cancelled, 7 refunded
    private Integer status;

}
