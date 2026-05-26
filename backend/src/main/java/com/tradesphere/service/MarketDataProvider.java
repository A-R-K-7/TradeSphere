package com.tradesphere.service;

import com.tradesphere.dto.response.StockPriceUpdate;
import java.util.List;

/**
 * Abstraction for market data sources.
 * Implement this interface to swap data providers (e.g., Flattrade API).
 */
public interface MarketDataProvider {

    /**
     * Fetch latest price updates for all tracked stocks.
     */
    List<StockPriceUpdate> fetchLatestPrices();

    /**
     * Whether this provider is currently active/connected.
     */
    boolean isActive();

    /**
     * Provider name for logging/display.
     */
    String getProviderName();
}
