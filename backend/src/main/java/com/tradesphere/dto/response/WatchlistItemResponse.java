package com.tradesphere.dto.response;

import com.tradesphere.entity.Stock;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class WatchlistItemResponse {

    private Long id;
    private Stock stock;
    private BigDecimal targetPrice;
}
