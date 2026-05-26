package com.tradesphere.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyticsResponse {
    private List<DailyReturn> dailyReturns;
    private List<PortfolioGrowth> portfolioGrowth;
    private List<TradeFrequency> tradeFrequency;
    private Map<String, BigDecimal> sectorPerformance;
    private BigDecimal sharpeRatio;
    private BigDecimal maxDrawdown;
    private BigDecimal winRate;
    private Integer totalTrades;
    private Integer profitableTrades;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DailyReturn {
        private String date;
        private BigDecimal returnPercent;
        private BigDecimal portfolioValue;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PortfolioGrowth {
        private String date;
        private BigDecimal value;
        private BigDecimal benchmark;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TradeFrequency {
        private String date;
        private Integer buyCount;
        private Integer sellCount;
    }
}
