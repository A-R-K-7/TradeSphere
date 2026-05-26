package com.tradesphere.dto.request;

import com.tradesphere.entity.AlertCondition;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PriceAlertRequest {

    @NotBlank(message = "Stock symbol is required")
    private String stockSymbol;

    @NotNull(message = "Target price is required")
    private BigDecimal targetPrice;

    @NotNull(message = "Alert condition is required")
    private AlertCondition condition;
}
