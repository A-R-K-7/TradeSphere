package com.tradesphere.controller;

import com.tradesphere.dto.request.TradeRequest;
import com.tradesphere.dto.response.ApiResponse;
import com.tradesphere.dto.response.TransactionResponse;
import com.tradesphere.entity.TransactionType;
import com.tradesphere.entity.User;
import com.tradesphere.repository.UserRepository;
import com.tradesphere.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Tag(name = "Transactions", description = "Trade execution and transaction history")
public class TransactionController {

    private final TransactionService transactionService;
    private final UserRepository userRepository;

    @PostMapping("/trade")
    @Operation(summary = "Execute a buy/sell trade")
    public ResponseEntity<ApiResponse<TransactionResponse>> executeTrade(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody TradeRequest request) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        TransactionResponse response = transactionService.executeTrade(user.getId(), request);
        return ResponseEntity.ok(ApiResponse.success("Trade executed successfully", response));
    }

    @GetMapping
    @Operation(summary = "Get transaction history with pagination")
    public ResponseEntity<ApiResponse<Page<TransactionResponse>>> getTransactions(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) TransactionType type) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();

        Page<TransactionResponse> transactions;
        if (type != null) {
            transactions = transactionService.getUserTransactionsByType(user.getId(), type, page, size);
        } else {
            transactions = transactionService.getUserTransactions(user.getId(), page, size);
        }
        return ResponseEntity.ok(ApiResponse.success(transactions));
    }

    @GetMapping("/recent")
    @Operation(summary = "Get recent transactions")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getRecentTransactions(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "10") int limit) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        List<TransactionResponse> transactions = transactionService.getRecentTransactions(user.getId(), limit);
        return ResponseEntity.ok(ApiResponse.success(transactions));
    }
}
