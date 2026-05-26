package com.tradesphere.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WatchlistStockRequest {

    @NotBlank(message = "Stock symbol is required")
    private String stockSymbol;

    private BigDecimal targetPrice;
}
