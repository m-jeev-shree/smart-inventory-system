package com.jeevitha.inventory.repository;

import com.jeevitha.inventory.model.StockTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * TransactionRepository — data access layer for StockTransaction entity.
 */
@Repository
public interface TransactionRepository extends JpaRepository<StockTransaction, Long> {

    Page<StockTransaction> findByProductId(Long productId, Pageable pageable);

    List<StockTransaction> findByProductIdAndTransactionTypeAndCreatedAtAfter(
            Long productId,
            StockTransaction.TransactionType transactionType,
            LocalDateTime createdAt);

    List<StockTransaction> findByCreatedAtAfter(LocalDateTime createdAt);
}
