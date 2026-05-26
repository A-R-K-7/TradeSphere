package com.tradesphere.controller;

import com.tradesphere.dto.response.ApiResponse;
import com.tradesphere.dto.response.HoldingResponse;
import com.tradesphere.entity.User;
import com.tradesphere.repository.UserRepository;
import com.tradesphere.service.HoldingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/holdings")
@RequiredArgsConstructor
@Tag(name = "Holdings", description = "Holdings management endpoints")
public class HoldingController {

    private final HoldingService holdingService;
    private final UserRepository userRepository;

    @GetMapping
    @Operation(summary = "Get all user holdings across portfolios")
    public ResponseEntity<ApiResponse<List<HoldingResponse>>> getUserHoldings(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        List<HoldingResponse> holdings = holdingService.getUserHoldings(user.getId());
        return ResponseEntity.ok(ApiResponse.success(holdings));
    }

    @GetMapping("/portfolio/{portfolioId}")
    @Operation(summary = "Get holdings for a specific portfolio")
    public ResponseEntity<ApiResponse<List<HoldingResponse>>> getPortfolioHoldings(
            @PathVariable Long portfolioId) {
        List<HoldingResponse> holdings = holdingService.getPortfolioHoldings(portfolioId);
        return ResponseEntity.ok(ApiResponse.success(holdings));
    }
}
