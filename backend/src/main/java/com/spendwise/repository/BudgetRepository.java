package com.spendwise.repository;
import com.spendwise.entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface BudgetRepository extends JpaRepository<Budget,Long>{ List<Budget> findByUserIdAndMonth(Long userId,String month); }
