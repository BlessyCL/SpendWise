package com.spendwise.repository;
import com.spendwise.entity.SavingsGoal;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface SavingsGoalRepository extends JpaRepository<SavingsGoal,Long>{ List<SavingsGoal> findByUserId(Long userId); }
