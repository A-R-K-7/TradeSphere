package com.tradesphere.controller;

import com.tradesphere.dto.response.ApiResponse;
import com.tradesphere.dto.response.DashboardStats;
import com.tradesphere.entity.User;
import com.tradesphere.repository.UserRepository;
import com.tradesphere.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Dashboard statistics and overview")
public class DashboardController {

    private final AnalyticsService analyticsService;
    private final UserRepository userRepository;

    @GetMapping
    @Operation(summary = "Get dashboard statistics")
    public ResponseEntity<ApiResponse<DashboardStats>> getDashboardStats(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        DashboardStats stats = analyticsService.getDashboardStats(user.getId());
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
}
