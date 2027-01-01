package com.sky.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Range;
import org.springframework.format.annotation.DateTimeFormat;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@ApiModel("Order query model")
public class OrdersPageQueryDTO implements Serializable {

    @ApiModelProperty(value = "Page number", required = true)
    @Range(min = 1, max = Integer.MAX_VALUE, message = "Invalid page number")
    private int page = 1;

    @ApiModelProperty(value = "Page size", required = true)
    @Range(min = 1, max = Integer.MAX_VALUE, message = "Invalid page size")
    private int pageSize = 10;

    @ApiModelProperty("Order number")
    private String number;

    @ApiModelProperty("Phone number")
    private String phone;

    @ApiModelProperty(value = "Order status")
    @Range(min = 1, max = 6, message = "Invalid order status")
    private Integer status;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("Order time")
    private LocalDateTime beginTime;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("Order time")
    private LocalDateTime endTime;

    @ApiModelProperty(value = "User ID")
    private Long userId;

}
