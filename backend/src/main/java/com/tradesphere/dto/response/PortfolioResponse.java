package com.tradesphere.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PortfolioResponse {
    private Long id;
    private String name;
    private BigDecimal totalValue;
    private BigDecimal investedAmount;
    private BigDecimal profitLoss;
    private BigDecimal profitLossPercent;
    private Integer holdingsCount;
    private LocalDateTime createdAt;
    private List<HoldingResponse> holdings;
}
