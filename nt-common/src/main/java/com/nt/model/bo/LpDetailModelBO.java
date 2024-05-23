package com.nt.model.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LpDetailModelBO {

    private BigDecimal lpBalance;

    private BigDecimal maticBalance;

    private BigDecimal d09Balance;

}
