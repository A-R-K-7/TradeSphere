package com.tradesphere.service;

import com.tradesphere.dto.response.WatchlistItemResponse;
import com.tradesphere.dto.response.WatchlistResponse;
import com.tradesphere.entity.*;
import com.tradesphere.exception.BadRequestException;
import com.tradesphere.exception.ResourceNotFoundException;
import com.tradesphere.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WatchlistService {

    private final WatchlistRepository watchlistRepository;
    private final WatchlistItemRepository watchlistItemRepository;
    private final StockRepository stockRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<WatchlistResponse> getUserWatchlists(Long userId) {
        return watchlistRepository.findByUserId(userId).stream()
                .map(this::toWatchlistResponse)
                .toList();
    }

    @Transactional
    public WatchlistResponse createWatchlist(Long userId, String name) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Watchlist watchlist = Watchlist.builder()
                .name(name)
                .user(user)
                .build();

        return toWatchlistResponse(watchlistRepository.save(watchlist));
    }

    @Transactional
    public WatchlistItemResponse addStockToWatchlist(Long userId, Long watchlistId, String stockSymbol, BigDecimal targetPrice) {
        Watchlist watchlist = getUserWatchlist(userId, watchlistId);

        Stock stock = stockRepository.findBySymbol(stockSymbol.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Stock", "symbol", stockSymbol));

        if (watchlistItemRepository.existsByWatchlistIdAndStockId(watchlistId, stock.getId())) {
            throw new BadRequestException("Stock already exists in watchlist");
        }

        WatchlistItem item = WatchlistItem.builder()
                .watchlist(watchlist)
                .stock(stock)
                .targetPrice(targetPrice)
                .build();

        return toWatchlistItemResponse(watchlistItemRepository.save(item));
    }

    @Transactional
    public void removeStockFromWatchlist(Long userId, Long watchlistId, Long stockId) {
        getUserWatchlist(userId, watchlistId);
        WatchlistItem item = watchlistItemRepository.findByWatchlistIdAndStockId(watchlistId, stockId)
                .orElseThrow(() -> new ResourceNotFoundException("Stock not found in watchlist"));
        watchlistItemRepository.delete(item);
    }

    @Transactional(readOnly = true)
    public List<WatchlistItemResponse> getWatchlistItems(Long userId, Long watchlistId) {
        getUserWatchlist(userId, watchlistId);
        return watchlistItemRepository.findByWatchlistId(watchlistId).stream()
                .map(this::toWatchlistItemResponse)
                .toList();
    }

    @Transactional
    public void deleteWatchlist(Long userId, Long watchlistId) {
        watchlistRepository.delete(getUserWatchlist(userId, watchlistId));
    }

    private Watchlist getUserWatchlist(Long userId, Long watchlistId) {
        Watchlist watchlist = watchlistRepository.findById(watchlistId)
                .orElseThrow(() -> new ResourceNotFoundException("Watchlist", "id", watchlistId));
        if (!watchlist.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Watchlist", "id", watchlistId);
        }
        return watchlist;
    }

    private WatchlistResponse toWatchlistResponse(Watchlist watchlist) {
        return WatchlistResponse.builder()
                .id(watchlist.getId())
                .name(watchlist.getName())
                .itemsCount(watchlist.getItems() != null ? watchlist.getItems().size() : 0)
                .createdAt(watchlist.getCreatedAt())
                .build();
    }

    private WatchlistItemResponse toWatchlistItemResponse(WatchlistItem item) {
        return WatchlistItemResponse.builder()
                .id(item.getId())
                .stock(item.getStock())
                .targetPrice(item.getTargetPrice())
                .build();
    }
}
