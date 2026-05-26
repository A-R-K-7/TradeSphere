package com.tradesphere.service;

import com.tradesphere.dto.response.HoldingResponse;
import com.tradesphere.entity.Holding;
import com.tradesphere.repository.HoldingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HoldingService {

    private final HoldingRepository holdingRepository;

    public List<HoldingResponse> getUserHoldings(Long userId) {
        List<Holding> holdings = holdingRepository.findByUserId(userId);
        return holdings.stream().map(this::toHoldingResponse).collect(Collectors.toList());
    }

    public List<HoldingResponse> getPortfolioHoldings(Long portfolioId) {
        List<Holding> holdings = holdingRepository.findByPortfolioId(portfolioId);
        return holdings.stream().map(this::toHoldingResponse).collect(Collectors.toList());
    }

    public Integer countUserHoldings(Long userId) {
        return holdingRepository.countByUserId(userId);
    }

    private HoldingResponse toHoldingResponse(Holding holding) {
        BigDecimal currentPrice = holding.getStock().getCurrentPrice();
        BigDecimal currentValue = currentPrice.multiply(BigDecimal.valueOf(holding.getQuantity()));
        BigDecimal investedValue = holding.getAvgBuyPrice().multiply(BigDecimal.valueOf(holding.getQuantity()));
        BigDecimal profitLoss = currentValue.subtract(investedValue);
        BigDecimal profitLossPercent = investedValue.compareTo(BigDecimal.ZERO) > 0
                ? profitLoss.divide(investedValue, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
                : BigDecimal.ZERO;

        return HoldingResponse.builder()
                .id(holding.getId())
                .stockSymbol(holding.getStock().getSymbol())
                .stockName(holding.getStock().getName())
                .sector(holding.getSector())
                .quantity(holding.getQuantity())
                .avgBuyPrice(holding.getAvgBuyPrice())
                .currentPrice(currentPrice)
                .currentValue(currentValue)
                .investedValue(investedValue)
                .profitLoss(profitLoss)
                .profitLossPercent(profitLossPercent)
                .dayChangePercent(holding.getStock().getChangePercent())
                .build();
    }
}
