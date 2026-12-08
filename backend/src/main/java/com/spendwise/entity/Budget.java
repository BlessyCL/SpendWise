package com.spendwise.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity @Table(name="budgets")
public class Budget {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private Long userId;
    @Column(name="budget_month", nullable=false) private String month;
    @Column(nullable=false) private String category;
    @Column(nullable=false, precision=15, scale=2) private BigDecimal limitAmount;
    private BigDecimal dailyLimit;

    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Long getUserId(){return userId;} public void setUserId(Long userId){this.userId=userId;}
    public String getMonth(){return month;} public void setMonth(String month){this.month=month;}
    public String getCategory(){return category;} public void setCategory(String category){this.category=category;}
    public BigDecimal getLimitAmount(){return limitAmount;} public void setLimitAmount(BigDecimal limitAmount){this.limitAmount=limitAmount;}
    public BigDecimal getDailyLimit(){return dailyLimit;} public void setDailyLimit(BigDecimal dailyLimit){this.dailyLimit=dailyLimit;}
}
