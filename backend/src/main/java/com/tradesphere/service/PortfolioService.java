package com.tradesphere.service;

import com.tradesphere.dto.response.HoldingResponse;
import com.tradesphere.dto.response.PortfolioResponse;
import com.tradesphere.entity.Holding;
import com.tradesphere.entity.Portfolio;
import com.tradesphere.entity.User;
import com.tradesphere.exception.ResourceNotFoundException;
import com.tradesphere.repository.HoldingRepository;
import com.tradesphere.repository.PortfolioRepository;
import com.tradesphere.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PortfolioService {

    private final PortfolioRepository portfolioRepository;
    private final HoldingRepository holdingRepository;
    private final UserRepository userRepository;

    public List<PortfolioResponse> getUserPortfolios(Long userId) {
        List<Portfolio> portfolios = portfolioRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return portfolios.stream().map(this::toPortfolioResponse).collect(Collectors.toList());
    }

    public PortfolioResponse getPortfolio(Long portfolioId) {
        Portfolio portfolio = portfolioRepository.findById(portfolioId)
                .orElseThrow(() -> new ResourceNotFoundException("Portfolio", "id", portfolioId));
        return toPortfolioResponse(portfolio);
    }

    @Transactional
    public PortfolioResponse createPortfolio(Long userId, String name) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Portfolio portfolio = Portfolio.builder()
                .name(name)
                .user(user)
                .totalValue(BigDecimal.ZERO)
                .investedAmount(BigDecimal.ZERO)
                .build();

        portfolioRepository.save(portfolio);
        return toPortfolioResponse(portfolio);
    }

    @Transactional
    public void recalculatePortfolioValue(Long portfolioId) {
        Portfolio portfolio = portfolioRepository.findById(portfolioId)
                .orElseThrow(() -> new ResourceNotFoundException("Portfolio", "id", portfolioId));

        List<Holding> holdings = holdingRepository.findByPortfolioId(portfolioId);

        BigDecimal totalValue = BigDecimal.ZERO;
        BigDecimal investedAmount = BigDecimal.ZERO;

        for (Holding holding : holdings) {
            BigDecimal currentValue = holding.getStock().getCurrentPrice()
                    .multiply(BigDecimal.valueOf(holding.getQuantity()));
            holding.setCurrentValue(currentValue);
            holding.setInvestedValue(holding.getAvgBuyPrice()
                    .multiply(BigDecimal.valueOf(holding.getQuantity())));

            totalValue = totalValue.add(currentValue);
            investedAmount = investedAmount.add(holding.getInvestedValue());
        }

        portfolio.setTotalValue(totalValue);
        portfolio.setInvestedAmount(investedAmount);
        portfolioRepository.save(portfolio);
        holdingRepository.saveAll(holdings);
    }

    private PortfolioResponse toPortfolioResponse(Portfolio portfolio) {
        BigDecimal totalValue = BigDecimal.ZERO;
        BigDecimal investedAmount = portfolio.getInvestedAmount() != null ? portfolio.getInvestedAmount() : BigDecimal.ZERO;

        List<HoldingResponse> holdingResponses = null;
        if (portfolio.getHoldings() != null) {
            holdingResponses = portfolio.getHoldings().stream()
                    .map(this::toHoldingResponse)
                    .collect(Collectors.toList());

            totalValue = portfolio.getHoldings().stream()
                    .map(h -> h.getStock().getCurrentPrice().multiply(BigDecimal.valueOf(h.getQuantity())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        BigDecimal profitLoss = totalValue.subtract(investedAmount);
        BigDecimal profitLossPercent = investedAmount.compareTo(BigDecimal.ZERO) > 0
                ? profitLoss.divide(investedAmount, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
                : BigDecimal.ZERO;

        return PortfolioResponse.builder()
                .id(portfolio.getId())
                .name(portfolio.getName())
                .totalValue(totalValue)
                .investedAmount(investedAmount)
                .profitLoss(profitLoss)
                .profitLossPercent(profitLossPercent)
                .holdingsCount(portfolio.getHoldings() != null ? portfolio.getHoldings().size() : 0)
                .createdAt(portfolio.getCreatedAt())
                .holdings(holdingResponses)
                .build();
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
