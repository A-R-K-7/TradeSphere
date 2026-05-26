package com.tradesphere.service;

import com.tradesphere.dto.response.StockPriceUpdate;
import com.tradesphere.entity.Stock;
import com.tradesphere.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * Simulated market data provider using realistic random walk price generation.
 * Replace with FlattradeMarketDataProvider for live data.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class SimulatedMarketDataProvider implements MarketDataProvider {

    private final StockRepository stockRepository;
    private final Random random = new Random();

    @Override
    public List<StockPriceUpdate> fetchLatestPrices() {
        List<Stock> stocks = stockRepository.findAll();

        for (Stock stock : stocks) {
            updateStockPrice(stock);
        }

        stockRepository.saveAll(stocks);

        return stocks.stream()
                .map(stock -> StockPriceUpdate.builder()
                        .symbol(stock.getSymbol())
                        .name(stock.getName())
                        .currentPrice(stock.getCurrentPrice())
                        .previousClose(stock.getPreviousClose())
                        .changePercent(stock.getChangePercent())
                        .dayHigh(stock.getDayHigh())
                        .dayLow(stock.getDayLow())
                        .volume(stock.getVolume())
                        .timestamp(System.currentTimeMillis())
                        .build())
                .collect(Collectors.toList());
    }

    private void updateStockPrice(Stock stock) {
        BigDecimal currentPrice = stock.getCurrentPrice();
        BigDecimal previousClose = stock.getPreviousClose();

        // Random walk with mean reversion — creates realistic price movements
        double volatility = 0.002; // 0.2% per tick
        double meanReversion = 0.001;
        double drift = (previousClose.doubleValue() - currentPrice.doubleValue()) / previousClose.doubleValue() * meanReversion;
        double change = (random.nextGaussian() * volatility + drift) * currentPrice.doubleValue();

        BigDecimal newPrice = currentPrice.add(BigDecimal.valueOf(change)).setScale(4, RoundingMode.HALF_UP);

        // Ensure price doesn't go below a minimum threshold
        if (newPrice.compareTo(BigDecimal.ONE) < 0) {
            newPrice = currentPrice;
        }

        stock.setCurrentPrice(newPrice);

        // Update day high/low
        if (newPrice.compareTo(stock.getDayHigh()) > 0) {
            stock.setDayHigh(newPrice);
        }
        if (newPrice.compareTo(stock.getDayLow()) < 0) {
            stock.setDayLow(newPrice);
        }

        // Calculate change percent from previous close
        if (previousClose.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal changePercent = newPrice.subtract(previousClose)
                    .divide(previousClose, 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            stock.setChangePercent(changePercent);
        }

        // Simulate volume changes
        stock.setVolume(stock.getVolume() + (long) (random.nextDouble() * 10000));
    }

    @Override
    public boolean isActive() {
        return true;
    }

    @Override
    public String getProviderName() {
        return "Simulated Market Data Engine";
    }
}
