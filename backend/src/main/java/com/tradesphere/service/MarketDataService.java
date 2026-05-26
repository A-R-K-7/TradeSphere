package com.tradesphere.service;

import com.tradesphere.dto.response.StockPriceUpdate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Orchestrates market data updates from the active provider and
 * broadcasts via WebSocket.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MarketDataService {

    private final MarketDataProvider marketDataProvider;
    private final SimpMessagingTemplate messagingTemplate;

    /**
     * Fetch and broadcast price updates every 3 seconds.
     */
    @Scheduled(fixedRate = 3000)
    public void broadcastPriceUpdates() {
        try {
            List<StockPriceUpdate> updates = marketDataProvider.fetchLatestPrices();

            StockPriceUpdate.BatchUpdate batchUpdate = StockPriceUpdate.BatchUpdate.builder()
                    .updates(updates)
                    .timestamp(System.currentTimeMillis())
                    .build();

            messagingTemplate.convertAndSend("/topic/prices", batchUpdate);
        } catch (Exception e) {
            log.error("Error broadcasting price updates: {}", e.getMessage());
        }
    }

    public String getProviderName() {
        return marketDataProvider.getProviderName();
    }

    public boolean isProviderActive() {
        return marketDataProvider.isActive();
    }
}
