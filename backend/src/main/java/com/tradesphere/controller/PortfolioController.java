package com.tradesphere.controller;

import com.tradesphere.dto.response.ApiResponse;
import com.tradesphere.dto.response.PortfolioResponse;
import com.tradesphere.entity.User;
import com.tradesphere.repository.UserRepository;
import com.tradesphere.service.PortfolioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/portfolios")
@RequiredArgsConstructor
@Tag(name = "Portfolio", description = "Portfolio management endpoints")
public class PortfolioController {

    private final PortfolioService portfolioService;
    private final UserRepository userRepository;

    @GetMapping
    @Operation(summary = "Get all user portfolios")
    public ResponseEntity<ApiResponse<List<PortfolioResponse>>> getUserPortfolios(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        List<PortfolioResponse> portfolios = portfolioService.getUserPortfolios(user.getId());
        return ResponseEntity.ok(ApiResponse.success(portfolios));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get portfolio by ID")
    public ResponseEntity<ApiResponse<PortfolioResponse>> getPortfolio(@PathVariable Long id) {
        PortfolioResponse portfolio = portfolioService.getPortfolio(id);
        return ResponseEntity.ok(ApiResponse.success(portfolio));
    }

    @PostMapping
    @Operation(summary = "Create a new portfolio")
    public ResponseEntity<ApiResponse<PortfolioResponse>> createPortfolio(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, String> request) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        PortfolioResponse portfolio = portfolioService.createPortfolio(user.getId(), request.get("name"));
        return ResponseEntity.ok(ApiResponse.success("Portfolio created", portfolio));
    }
}
