package com.tradesphere.service;

import com.tradesphere.dto.response.StockPriceUpdate;
import com.tradesphere.entity.Stock;
import com.tradesphere.exception.ResourceNotFoundException;
import com.tradesphere.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StockService {

    private final StockRepository stockRepository;

    public List<Stock> getAllStocks() {
        return stockRepository.findAll();
    }

    public Stock getStockBySymbol(String symbol) {
        return stockRepository.findBySymbol(symbol.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Stock", "symbol", symbol));
    }

    public Stock getStockById(Long id) {
        return stockRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stock", "id", id));
    }

    public List<Stock> searchStocks(String query) {
        return stockRepository.searchStocks(query);
    }

    public List<Stock> getTopGainers(int limit) {
        return stockRepository.findTopGainers(PageRequest.of(0, limit));
    }

    public List<Stock> getTopLosers(int limit) {
        return stockRepository.findTopLosers(PageRequest.of(0, limit));
    }

    public List<Stock> getStocksBySector(String sector) {
        return stockRepository.findBySector(sector);
    }

    public StockPriceUpdate toStockPriceUpdate(Stock stock) {
        return StockPriceUpdate.builder()
                .symbol(stock.getSymbol())
                .name(stock.getName())
                .currentPrice(stock.getCurrentPrice())
                .previousClose(stock.getPreviousClose())
                .changePercent(stock.getChangePercent())
                .dayHigh(stock.getDayHigh())
                .dayLow(stock.getDayLow())
                .volume(stock.getVolume())
                .timestamp(System.currentTimeMillis())
                .build();
    }

    public List<StockPriceUpdate> getAllStockUpdates() {
        return stockRepository.findAll().stream()
                .map(this::toStockPriceUpdate)
                .collect(Collectors.toList());
    }
}
