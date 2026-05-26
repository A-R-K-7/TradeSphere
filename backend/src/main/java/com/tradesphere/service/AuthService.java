package com.tradesphere.service;

import com.tradesphere.dto.request.LoginRequest;
import com.tradesphere.dto.request.SignupRequest;
import com.tradesphere.dto.response.AuthResponse;
import com.tradesphere.entity.Portfolio;
import com.tradesphere.entity.User;
import com.tradesphere.entity.Watchlist;
import com.tradesphere.exception.BadRequestException;
import com.tradesphere.repository.UserRepository;
import com.tradesphere.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;

    @Transactional
    public AuthResponse signup(SignupRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered");
        }

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .balance(new BigDecimal("1000000.00"))
                .portfolios(new ArrayList<>())
                .watchlists(new ArrayList<>())
                .priceAlerts(new ArrayList<>())
                .build();

        // Create default portfolio
        Portfolio defaultPortfolio = Portfolio.builder()
                .name("My Portfolio")
                .user(user)
                .totalValue(BigDecimal.ZERO)
                .investedAmount(BigDecimal.ZERO)
                .holdings(new ArrayList<>())
                .transactions(new ArrayList<>())
                .build();
        user.getPortfolios().add(defaultPortfolio);

        // Create default watchlist
        Watchlist defaultWatchlist = Watchlist.builder()
                .name("My Watchlist")
                .user(user)
                .items(new ArrayList<>())
                .build();
        user.getWatchlists().add(defaultWatchlist);

        userRepository.save(user);

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtService.generateToken(userDetails);

        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .fullName(user.getFullName())
                .userId(user.getId())
                .balance(user.getBalance())
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("Invalid credentials"));

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtService.generateToken(userDetails);

        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .fullName(user.getFullName())
                .userId(user.getId())
                .balance(user.getBalance())
                .build();
    }
}
