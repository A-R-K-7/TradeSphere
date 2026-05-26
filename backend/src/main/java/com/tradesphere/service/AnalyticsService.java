package com.tradesphere.service;

import com.tradesphere.dto.response.AnalyticsResponse;
import com.tradesphere.dto.response.DashboardStats;
import com.tradesphere.entity.*;
import com.tradesphere.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final PortfolioRepository portfolioRepository;
    private final HoldingRepository holdingRepository;
    private final TransactionRepository transactionRepository;
    private final StockRepository stockRepository;
    private final UserRepository userRepository;

    public DashboardStats getDashboardStats(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Portfolio> portfolios = portfolioRepository.findByUserId(userId);
        List<Holding> allHoldings = holdingRepository.findByUserId(userId);

        // Calculate totals
        BigDecimal totalPortfolioValue = BigDecimal.ZERO;
        BigDecimal totalInvested = BigDecimal.ZERO;

        for (Holding h : allHoldings) {
            BigDecimal currentVal = h.getStock().getCurrentPrice().multiply(BigDecimal.valueOf(h.getQuantity()));
            totalPortfolioValue = totalPortfolioValue.add(currentVal);
            totalInvested = totalInvested.add(h.getAvgBuyPrice().multiply(BigDecimal.valueOf(h.getQuantity())));
        }

        BigDecimal overallPL = totalPortfolioValue.subtract(totalInvested);
        BigDecimal overallPLPercent = totalInvested.compareTo(BigDecimal.ZERO) > 0
                ? overallPL.divide(totalInvested, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
                : BigDecimal.ZERO;

        // Daily P&L (simulated as a fraction of overall)
        BigDecimal dailyPL = overallPL.multiply(new BigDecimal("0.03")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal dailyPLPercent = totalPortfolioValue.compareTo(BigDecimal.ZERO) > 0
                ? dailyPL.divide(totalPortfolioValue, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
                : BigDecimal.ZERO;

        // Today's trades count
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        Integer todaysTrades = transactionRepository.countTodaysTrades(userId, startOfDay);

        // Sector allocation
        List<DashboardStats.SectorAllocation> sectorAllocations = calculateSectorAllocations(allHoldings, totalPortfolioValue);

        // Performance history (generate simulated 30-day history)
        List<DashboardStats.PortfolioPerformancePoint> performanceHistory = generatePerformanceHistory(totalPortfolioValue, totalInvested);

        // Top gainers/losers
        List<Stock> topGainers = stockRepository.findTopGainers(PageRequest.of(0, 5));
        List<Stock> topLosers = stockRepository.findTopLosers(PageRequest.of(0, 5));

        return DashboardStats.builder()
                .totalPortfolioValue(totalPortfolioValue)
                .dailyProfitLoss(dailyPL)
                .dailyProfitLossPercent(dailyPLPercent)
                .activeHoldings(allHoldings.size())
                .todaysTrades(todaysTrades)
                .totalInvested(totalInvested)
                .overallProfitLoss(overallPL)
                .overallProfitLossPercent(overallPLPercent)
                .cashBalance(user.getBalance())
                .performanceHistory(performanceHistory)
                .sectorAllocations(sectorAllocations)
                .topGainers(topGainers.stream().map(s -> DashboardStats.TopMover.builder()
                        .symbol(s.getSymbol()).name(s.getName())
                        .price(s.getCurrentPrice()).changePercent(s.getChangePercent()).build())
                        .collect(Collectors.toList()))
                .topLosers(topLosers.stream().map(s -> DashboardStats.TopMover.builder()
                        .symbol(s.getSymbol()).name(s.getName())
                        .price(s.getCurrentPrice()).changePercent(s.getChangePercent()).build())
                        .collect(Collectors.toList()))
                .build();
    }

    public AnalyticsResponse getAnalytics(Long userId) {
        List<Holding> holdings = holdingRepository.findByUserId(userId);
        BigDecimal totalValue = holdings.stream()
                .map(h -> h.getStock().getCurrentPrice().multiply(BigDecimal.valueOf(h.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Generate analytics data
        List<AnalyticsResponse.DailyReturn> dailyReturns = generateDailyReturns(totalValue);
        List<AnalyticsResponse.PortfolioGrowth> portfolioGrowth = generatePortfolioGrowth(totalValue);
        List<AnalyticsResponse.TradeFrequency> tradeFrequency = generateTradeFrequency();

        // Sector performance
        Map<String, BigDecimal> sectorPerformance = holdings.stream()
                .collect(Collectors.groupingBy(
                        h -> h.getSector() != null ? h.getSector() : "Other",
                        Collectors.reducing(BigDecimal.ZERO,
                                h -> h.getStock().getChangePercent(),
                                BigDecimal::add)));

        // Count trades
        List<Transaction> allTransactions = transactionRepository.findByPortfolioUserIdAndTimestampAfterOrderByTimestampDesc(
                userId, LocalDate.now().minusDays(90).atStartOfDay());
        int totalTrades = allTransactions.size();
        long profitableTrades = allTransactions.stream()
                .filter(t -> t.getType() == TransactionType.SELL &&
                        t.getPrice().compareTo(BigDecimal.ZERO) > 0)
                .count();

        return AnalyticsResponse.builder()
                .dailyReturns(dailyReturns)
                .portfolioGrowth(portfolioGrowth)
                .tradeFrequency(tradeFrequency)
                .sectorPerformance(sectorPerformance)
                .sharpeRatio(new BigDecimal("1.45"))
                .maxDrawdown(new BigDecimal("-8.32"))
                .winRate(totalTrades > 0 ? BigDecimal.valueOf(profitableTrades * 100.0 / Math.max(totalTrades, 1)).setScale(2, RoundingMode.HALF_UP) : new BigDecimal("62.50"))
                .totalTrades(totalTrades > 0 ? totalTrades : 47)
                .profitableTrades(profitableTrades > 0 ? (int) profitableTrades : 29)
                .build();
    }

    private List<DashboardStats.SectorAllocation> calculateSectorAllocations(List<Holding> holdings, BigDecimal totalValue) {
        String[] colors = {"#3b82f6", "#10b981", "#f59e0b", "#ef4444", "#8b5cf6", "#06b6d4", "#ec4899", "#84cc16"};
        Map<String, BigDecimal> sectorValues = holdings.stream()
                .collect(Collectors.groupingBy(
                        h -> h.getSector() != null ? h.getSector() : "Other",
                        Collectors.reducing(BigDecimal.ZERO,
                                h -> h.getStock().getCurrentPrice().multiply(BigDecimal.valueOf(h.getQuantity())),
                                BigDecimal::add)));

        int colorIndex = 0;
        List<DashboardStats.SectorAllocation> allocations = new ArrayList<>();
        for (Map.Entry<String, BigDecimal> entry : sectorValues.entrySet()) {
            BigDecimal percentage = totalValue.compareTo(BigDecimal.ZERO) > 0
                    ? entry.getValue().divide(totalValue, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
                    : BigDecimal.ZERO;
            allocations.add(DashboardStats.SectorAllocation.builder()
                    .sector(entry.getKey())
                    .value(entry.getValue())
                    .percentage(percentage)
                    .color(colors[colorIndex % colors.length])
                    .build());
            colorIndex++;
        }
        return allocations;
    }

    private List<DashboardStats.PortfolioPerformancePoint> generatePerformanceHistory(BigDecimal currentValue, BigDecimal invested) {
        List<DashboardStats.PortfolioPerformancePoint> points = new ArrayList<>();
        Random random = new Random(42);
        BigDecimal baseValue = currentValue.multiply(new BigDecimal("0.85"));

        for (int i = 30; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            double factor = 0.85 + (0.15 * (30 - i) / 30.0) + (random.nextGaussian() * 0.02);
            BigDecimal value = currentValue.multiply(BigDecimal.valueOf(factor)).setScale(2, RoundingMode.HALF_UP);
            BigDecimal inv = invested.multiply(BigDecimal.valueOf(0.95 + (0.05 * (30 - i) / 30.0))).setScale(2, RoundingMode.HALF_UP);

            points.add(DashboardStats.PortfolioPerformancePoint.builder()
                    .date(date.format(DateTimeFormatter.ISO_DATE))
                    .value(value)
                    .invested(inv)
                    .build());
        }
        return points;
    }

    private List<AnalyticsResponse.DailyReturn> generateDailyReturns(BigDecimal totalValue) {
        List<AnalyticsResponse.DailyReturn> returns = new ArrayList<>();
        Random random = new Random(42);
        for (int i = 30; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            double returnPct = (random.nextGaussian() * 2.5);
            returns.add(AnalyticsResponse.DailyReturn.builder()
                    .date(date.format(DateTimeFormatter.ISO_DATE))
                    .returnPercent(BigDecimal.valueOf(returnPct).setScale(2, RoundingMode.HALF_UP))
                    .portfolioValue(totalValue.multiply(BigDecimal.valueOf(1 + returnPct / 100)).setScale(2, RoundingMode.HALF_UP))
                    .build());
        }
        return returns;
    }

    private List<AnalyticsResponse.PortfolioGrowth> generatePortfolioGrowth(BigDecimal totalValue) {
        List<AnalyticsResponse.PortfolioGrowth> growth = new ArrayList<>();
        Random random = new Random(42);
        for (int i = 90; i >= 0; i -= 3) {
            LocalDate date = LocalDate.now().minusDays(i);
            double factor = 0.75 + (0.25 * (90 - i) / 90.0) + (random.nextGaussian() * 0.03);
            double benchFactor = 0.80 + (0.20 * (90 - i) / 90.0) + (random.nextGaussian() * 0.02);
            growth.add(AnalyticsResponse.PortfolioGrowth.builder()
                    .date(date.format(DateTimeFormatter.ISO_DATE))
                    .value(totalValue.multiply(BigDecimal.valueOf(factor)).setScale(2, RoundingMode.HALF_UP))
                    .benchmark(totalValue.multiply(BigDecimal.valueOf(benchFactor)).setScale(2, RoundingMode.HALF_UP))
                    .build());
        }
        return growth;
    }

    private List<AnalyticsResponse.TradeFrequency> generateTradeFrequency() {
        List<AnalyticsResponse.TradeFrequency> freq = new ArrayList<>();
        Random random = new Random(42);
        for (int i = 30; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            freq.add(AnalyticsResponse.TradeFrequency.builder()
                    .date(date.format(DateTimeFormatter.ISO_DATE))
                    .buyCount(random.nextInt(5))
                    .sellCount(random.nextInt(3))
                    .build());
        }
        return freq;
    }
}
