package com.sky.vo;

import lombok.Data;
import java.io.Serializable;

@Data
public class OrderStatisticsVO implements Serializable {
    //Awaiting confirmation
    private Integer toBeConfirmed;

    //Awaiting delivery
    private Integer confirmed;

    //Out for delivery
    private Integer deliveryInProgress;
}
