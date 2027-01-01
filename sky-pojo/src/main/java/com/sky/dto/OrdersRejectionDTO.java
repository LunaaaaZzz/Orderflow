package com.sky.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class OrdersRejectionDTO implements Serializable {

    @ApiModelProperty(value = "Order ID", required = true)
    @NotNull(message = "Order ID is required")
    private Long id;

    //Order rejection reason
    @ApiModelProperty(value = "Rejection reason", required = true)
    @NotNull(message = "Rejection reason is required")
    private String rejectionReason;

}
