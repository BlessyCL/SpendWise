package com.spendwise.repository;
import com.spendwise.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
public interface TransactionRepository extends JpaRepository<Transaction,Long>{
 List<Transaction> findByUserIdOrderByDateTimeDesc(Long userId);
 List<Transaction> findByUserIdAndDateTimeBetween(Long userId, LocalDateTime start, LocalDateTime end);
 Optional<Transaction> findByExternalReference(String externalReference);
}
