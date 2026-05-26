package com.tradesphere.repository;

import com.tradesphere.entity.Holding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface HoldingRepository extends JpaRepository<Holding, Long> {
    List<Holding> findByPortfolioId(Long portfolioId);

    @Query("SELECT h FROM Holding h WHERE h.portfolio.user.id = :userId")
    List<Holding> findByUserId(@Param("userId") Long userId);

    Optional<Holding> findByPortfolioIdAndStockId(Long portfolioId, Long stockId);

    @Query("SELECT h.sector, SUM(h.currentValue) FROM Holding h WHERE h.portfolio.user.id = :userId GROUP BY h.sector")
    List<Object[]> findSectorAllocationByUserId(@Param("userId") Long userId);

    @Query("SELECT COUNT(h) FROM Holding h WHERE h.portfolio.user.id = :userId")
    Integer countByUserId(@Param("userId") Long userId);
}
