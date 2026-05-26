package com.tradesphere.controller;

import com.tradesphere.dto.response.ApiResponse;
import com.tradesphere.dto.response.StockPriceUpdate;
import com.tradesphere.entity.Stock;
import com.tradesphere.service.StockService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stocks")
@RequiredArgsConstructor
@Tag(name = "Stocks", description = "Stock data and market information")
public class StockController {

    private final StockService stockService;

    @GetMapping
    @Operation(summary = "Get all stocks")
    public ResponseEntity<ApiResponse<List<Stock>>> getAllStocks() {
        return ResponseEntity.ok(ApiResponse.success(stockService.getAllStocks()));
    }

    @GetMapping("/{symbol}")
    @Operation(summary = "Get stock by symbol")
    public ResponseEntity<ApiResponse<Stock>> getStock(@PathVariable String symbol) {
        return ResponseEntity.ok(ApiResponse.success(stockService.getStockBySymbol(symbol)));
    }

    @GetMapping("/search")
    @Operation(summary = "Search stocks by name or symbol")
    public ResponseEntity<ApiResponse<List<Stock>>> searchStocks(@RequestParam String q) {
        return ResponseEntity.ok(ApiResponse.success(stockService.searchStocks(q)));
    }

    @GetMapping("/gainers")
    @Operation(summary = "Get top gaining stocks")
    public ResponseEntity<ApiResponse<List<Stock>>> getTopGainers(
            @RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(ApiResponse.success(stockService.getTopGainers(limit)));
    }

    @GetMapping("/losers")
    @Operation(summary = "Get top losing stocks")
    public ResponseEntity<ApiResponse<List<Stock>>> getTopLosers(
            @RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(ApiResponse.success(stockService.getTopLosers(limit)));
    }

    @GetMapping("/prices")
    @Operation(summary = "Get all current stock prices")
    public ResponseEntity<ApiResponse<List<StockPriceUpdate>>> getAllPrices() {
        return ResponseEntity.ok(ApiResponse.success(stockService.getAllStockUpdates()));
    }

    @GetMapping("/sector/{sector}")
    @Operation(summary = "Get stocks by sector")
    public ResponseEntity<ApiResponse<List<Stock>>> getStocksBySector(@PathVariable String sector) {
        return ResponseEntity.ok(ApiResponse.success(stockService.getStocksBySector(sector)));
    }
}
