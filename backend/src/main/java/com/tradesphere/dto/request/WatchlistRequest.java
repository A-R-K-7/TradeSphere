package com.tradesphere.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WatchlistRequest {

    @NotBlank(message = "Watchlist name is required")
    private String name;

    private String stockSymbol;

    private java.math.BigDecimal targetPrice;
}
