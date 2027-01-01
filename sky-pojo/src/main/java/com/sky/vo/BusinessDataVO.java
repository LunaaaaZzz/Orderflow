package com.sky.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Business data overview
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BusinessDataVO implements Serializable {

    private Double turnover;//Turnover

    private Integer validOrderCount;//Valid orders

    private Double orderCompletionRate;//Order completion rate

    private Double unitPrice;//Average order value

    private Integer newUsers;//New users

}
