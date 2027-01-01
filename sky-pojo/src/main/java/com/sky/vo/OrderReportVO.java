package com.sky.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderReportVO implements Serializable {

    //Dates, comma-separated, e.g.: 2022-10-01,2022-10-02,2022-10-03
    private String dateList;

    //Orders per day, comma-separated, e.g.: 260,210,215
    private String orderCountList;

    //Valid orders per day, comma-separated, e.g.: 20,21,10
    private String validOrderCountList;

    //Total orders
    private Integer totalOrderCount;

    //Valid orders
    private Integer validOrderCount;

    //Order completion rate
    private Double orderCompletionRate;

}
