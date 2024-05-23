package com.nt.model.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Author tutu
 * @Date 2024/2/13
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockNoPriceBO {

    private Integer stockNo;

    private BigDecimal price;

}
