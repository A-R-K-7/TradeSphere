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
public class DashboardStats {
    private BigDecimal totalPortfolioValue;
    private BigDecimal dailyProfitLoss;
    private BigDecimal dailyProfitLossPercent;
    private Integer activeHoldings;
    private Integer todaysTrades;
    private BigDecimal totalInvested;
    private BigDecimal overallProfitLoss;
    private BigDecimal overallProfitLossPercent;
    private BigDecimal cashBalance;
    private List<PortfolioPerformancePoint> performanceHistory;
    private List<SectorAllocation> sectorAllocations;
    private List<TopMover> topGainers;
    private List<TopMover> topLosers;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PortfolioPerformancePoint {
        private String date;
        private BigDecimal value;
        private BigDecimal invested;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SectorAllocation {
        private String sector;
        private BigDecimal value;
        private BigDecimal percentage;
        private String color;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TopMover {
        private String symbol;
        private String name;
        private BigDecimal price;
        private BigDecimal changePercent;
    }
}
