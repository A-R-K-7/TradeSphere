package com.tradesphere.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class WatchlistResponse {

    private Long id;
    private String name;
    private int itemsCount;
    private LocalDateTime createdAt;
}
