package com.tradesphere.repository;

import com.tradesphere.entity.Transaction;
import com.tradesphere.entity.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Page<Transaction> findByPortfolioUserIdOrderByTimestampDesc(Long userId, Pageable pageable);

    List<Transaction> findByPortfolioUserIdAndTimestampAfterOrderByTimestampDesc(Long userId, LocalDateTime after);

    List<Transaction> findByPortfolioIdOrderByTimestampDesc(Long portfolioId);

    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.portfolio.user.id = :userId AND t.timestamp > :after")
    Integer countTodaysTrades(@Param("userId") Long userId, @Param("after") LocalDateTime after);

    @Query("SELECT t FROM Transaction t WHERE t.portfolio.user.id = :userId AND t.type = :type ORDER BY t.timestamp DESC")
    Page<Transaction> findByUserIdAndType(@Param("userId") Long userId, @Param("type") TransactionType type, Pageable pageable);

    @Query("SELECT t FROM Transaction t WHERE t.portfolio.user.id = :userId ORDER BY t.timestamp DESC")
    List<Transaction> findRecentByUserId(@Param("userId") Long userId, Pageable pageable);
}
