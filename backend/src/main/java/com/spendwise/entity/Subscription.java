package com.spendwise.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity @Table(name="subscriptions")
public class Subscription {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private Long userId;
    @Column(nullable=false) private String serviceName;
    @Column(nullable=false,precision=15,scale=2) private BigDecimal amount;
    @Column(nullable=false) private String frequency;
    private LocalDate renewalDate;
    private String status="ACTIVE";

    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Long getUserId(){return userId;} public void setUserId(Long userId){this.userId=userId;}
    public String getServiceName(){return serviceName;} public void setServiceName(String serviceName){this.serviceName=serviceName;}
    public BigDecimal getAmount(){return amount;} public void setAmount(BigDecimal amount){this.amount=amount;}
    public String getFrequency(){return frequency;} public void setFrequency(String frequency){this.frequency=frequency;}
    public LocalDate getRenewalDate(){return renewalDate;} public void setRenewalDate(LocalDate renewalDate){this.renewalDate=renewalDate;}
    public String getStatus(){return status;} public void setStatus(String status){this.status=status;}
}
