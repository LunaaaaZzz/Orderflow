package com.sky.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.sky.annotation.validation.MultiFieldAssociationCheck;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@ApiModel("Order submission model")
@MultiFieldAssociationCheck(when = "tablewareStatus == 0", must = "tablewareNumber != null", message = "Tableware count is required", errorField = "tablewareNumber")
public class OrdersSubmitDTO implements Serializable {

    //Address book id
    @ApiModelProperty(value = "Address ID", required = true)
    @NotNull(message = "Address ID is required")
    private Long addressBookId;

    //Payment method, Default 1: WeChat Pay
    @ApiModelProperty(value = "Payment method", allowableValues = "1, 2", required = true)
    @Range(min = 1L, max = 2L, message = "Invalid payment method")
    private int payMethod = 1;

    //Remark
    @ApiModelProperty("Order remark")
    private String remark;

    //Estimated delivery time
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "Estimated delivery time", required = true)
    @NotNull(message = "Estimated delivery time is required")
    private LocalDateTime estimatedDeliveryTime;

    //Delivery status: 1 deliver now, 0 choose a specific time
    @ApiModelProperty(value = "Delivery status", allowableValues = "0, 1", required = true)
    @Range(max = 1L, message = "Invalid delivery status")
    private Integer deliveryStatus = 1;

    //Tableware count
    @ApiModelProperty(value = "Tableware count", required = true)
    @Range(message = "Invalid tableware count")
    private Integer tablewareNumber;

    //Tableware status: 1 based on meal size, 0 choose a specific count
    @ApiModelProperty(value = "Tableware status", required = true)
    @Range(max = 1L, message = "Invalid tableware status")
    private Integer tablewareStatus = 1;

    //Packaging fee
    @ApiModelProperty(value = "Packaging fee", required = true)
    @Range(max = Integer.MAX_VALUE, message = "Invalid packaging fee")
    @NotNull(message = "Packaging fee is required")
    private Integer packAmount;

    //Total amount
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)  // Serialize only, do not deserialize
    private BigDecimal amount;
}
