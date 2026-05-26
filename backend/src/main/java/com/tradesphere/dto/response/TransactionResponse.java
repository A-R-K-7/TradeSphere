package com.tradesphere.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.tradesphere.entity.TransactionType;
import com.tradesphere.entity.TransactionStatus;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionResponse {
    private Long id;
    private String stockSymbol;
    private String stockName;
    private TransactionType type;
    private Integer quantity;
    private BigDecimal price;
    private BigDecimal totalAmount;
    private TransactionStatus status;
    private LocalDateTime timestamp;
    private String portfolioName;
}
