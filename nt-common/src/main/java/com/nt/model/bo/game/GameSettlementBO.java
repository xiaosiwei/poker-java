package com.nt.model.bo.game;

import com.nt.common.enums.WalletTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * @Author tutu
 * @Date 2024/6/17
 **/
@Data
public class GameSettlementBO {

    private List<GameWinnerInfo> winners = new ArrayList<>();

    private List<DividendInfo> dividends = new ArrayList<>();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DividendInfo {

        private Long userId;

        private WalletTypeEnum walletType;

        private BigDecimal amount;

        private BigDecimal dividendRate;

    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class GameWinnerInfo {

        private Long playerId;

        private BigDecimal amount;

    }

}
