package com.tradesphere.controller;

import com.tradesphere.dto.response.AnalyticsResponse;
import com.tradesphere.dto.response.ApiResponse;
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
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "Portfolio analytics and performance metrics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final UserRepository userRepository;

    @GetMapping
    @Operation(summary = "Get portfolio analytics")
    public ResponseEntity<ApiResponse<AnalyticsResponse>> getAnalytics(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        AnalyticsResponse analytics = analyticsService.getAnalytics(user.getId());
        return ResponseEntity.ok(ApiResponse.success(analytics));
    }
}
