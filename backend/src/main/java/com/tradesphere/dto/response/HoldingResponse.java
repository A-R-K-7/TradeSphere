package com.tradesphere.dto.response;

import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HoldingResponse {
    private Long id;
    private String stockSymbol;
    private String stockName;
    private String sector;
    private Integer quantity;
    private BigDecimal avgBuyPrice;
    private BigDecimal currentPrice;
    private BigDecimal currentValue;
    private BigDecimal investedValue;
    private BigDecimal profitLoss;
    private BigDecimal profitLossPercent;
    private BigDecimal dayChangePercent;
}
