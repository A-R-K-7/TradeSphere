package com.tradesphere.repository;

import com.tradesphere.entity.PriceAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PriceAlertRepository extends JpaRepository<PriceAlert, Long> {
    List<PriceAlert> findByUserId(Long userId);
    List<PriceAlert> findByTriggeredFalse();
    List<PriceAlert> findByUserIdAndTriggeredFalse(Long userId);
}
