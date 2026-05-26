package com.tradesphere.controller;

import com.tradesphere.dto.request.WatchlistRequest;
import com.tradesphere.dto.request.WatchlistStockRequest;
import com.tradesphere.dto.response.ApiResponse;
import com.tradesphere.dto.response.WatchlistItemResponse;
import com.tradesphere.dto.response.WatchlistResponse;
import com.tradesphere.entity.User;
import com.tradesphere.repository.UserRepository;
import com.tradesphere.service.WatchlistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/watchlists")
@RequiredArgsConstructor
@Tag(name = "Watchlist", description = "Watchlist management endpoints")
public class WatchlistController {

    private final WatchlistService watchlistService;
    private final UserRepository userRepository;

    @GetMapping
    @Operation(summary = "Get all user watchlists")
    public ResponseEntity<ApiResponse<List<WatchlistResponse>>> getUserWatchlists(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        return ResponseEntity.ok(ApiResponse.success(watchlistService.getUserWatchlists(user.getId())));
    }

    @PostMapping
    @Operation(summary = "Create a new watchlist")
    public ResponseEntity<ApiResponse<WatchlistResponse>> createWatchlist(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody WatchlistRequest request) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        WatchlistResponse watchlist = watchlistService.createWatchlist(user.getId(), request.getName());
        return ResponseEntity.ok(ApiResponse.success("Watchlist created", watchlist));
    }

    @PostMapping("/{watchlistId}/stocks")
    @Operation(summary = "Add stock to watchlist")
    public ResponseEntity<ApiResponse<WatchlistItemResponse>> addStock(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long watchlistId,
            @Valid @RequestBody WatchlistStockRequest request) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        WatchlistItemResponse item = watchlistService.addStockToWatchlist(
                user.getId(), watchlistId, request.getStockSymbol(), request.getTargetPrice());
        return ResponseEntity.ok(ApiResponse.success("Stock added to watchlist", item));
    }

    @DeleteMapping("/{watchlistId}/stocks/{stockId}")
    @Operation(summary = "Remove stock from watchlist")
    public ResponseEntity<ApiResponse<?>> removeStock(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long watchlistId,
            @PathVariable Long stockId) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        watchlistService.removeStockFromWatchlist(user.getId(), watchlistId, stockId);
        return ResponseEntity.ok(ApiResponse.success("Stock removed from watchlist", null));
    }

    @GetMapping("/{watchlistId}/items")
    @Operation(summary = "Get watchlist items")
    public ResponseEntity<ApiResponse<List<WatchlistItemResponse>>> getWatchlistItems(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long watchlistId) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        return ResponseEntity.ok(ApiResponse.success(watchlistService.getWatchlistItems(user.getId(), watchlistId)));
    }

    @DeleteMapping("/{watchlistId}")
    @Operation(summary = "Delete a watchlist")
    public ResponseEntity<ApiResponse<?>> deleteWatchlist(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long watchlistId) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        watchlistService.deleteWatchlist(user.getId(), watchlistId);
        return ResponseEntity.ok(ApiResponse.success("Watchlist deleted", null));
    }
}
