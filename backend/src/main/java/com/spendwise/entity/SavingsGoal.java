package com.spendwise.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity @Table(name="savings_goals")
public class SavingsGoal {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private Long userId;
    @Column(nullable=false) private String name;
    @Column(nullable=false, precision=15, scale=2) private BigDecimal targetAmount;
    @Column(nullable=false, precision=15, scale=2) private BigDecimal savedAmount = BigDecimal.ZERO;
    private LocalDate targetDate;

    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Long getUserId(){return userId;} public void setUserId(Long userId){this.userId=userId;}
    public String getName(){return name;} public void setName(String name){this.name=name;}
    public BigDecimal getTargetAmount(){return targetAmount;} public void setTargetAmount(BigDecimal targetAmount){this.targetAmount=targetAmount;}
    public BigDecimal getSavedAmount(){return savedAmount;} public void setSavedAmount(BigDecimal savedAmount){this.savedAmount=savedAmount;}
    public LocalDate getTargetDate(){return targetDate;} public void setTargetDate(LocalDate targetDate){this.targetDate=targetDate;}
}
