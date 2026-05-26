package com.tradesphere.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "stocks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String symbol;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String sector;

    @Column(nullable = false, precision = 12, scale = 4)
    private BigDecimal currentPrice;

    @Column(precision = 12, scale = 4)
    private BigDecimal previousClose;

    @Column(precision = 12, scale = 4)
    private BigDecimal dayHigh;

    @Column(precision = 12, scale = 4)
    private BigDecimal dayLow;

    @Column(precision = 8, scale = 4)
    @Builder.Default
    private BigDecimal changePercent = BigDecimal.ZERO;

    @Builder.Default
    private Long volume = 0L;

    @Column(precision = 19, scale = 4)
    private BigDecimal marketCap;

    @Column(nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
