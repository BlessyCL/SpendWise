package com.spendwise.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name="transactions", indexes=@Index(name="idx_txn_user_date", columnList="userId,dateTime"))
public class Transaction {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private Long userId;
    @Column(nullable=false, precision=15, scale=2) private BigDecimal amount;
    @Column(nullable=false) private String type;
    @Column(nullable=false) private String category;
    private String merchant;
    @Column(nullable=false) private String paymentMethod;
    @Column(nullable=false) private LocalDateTime dateTime = LocalDateTime.now();
    private String description;
    @Column(nullable=false) private String status = "CONFIRMED";
    private String receiptPath;
    @Column(unique=true) private String externalReference;

    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Long getUserId(){return userId;} public void setUserId(Long userId){this.userId=userId;}
    public BigDecimal getAmount(){return amount;} public void setAmount(BigDecimal amount){this.amount=amount;}
    public String getType(){return type;} public void setType(String type){this.type=type;}
    public String getCategory(){return category;} public void setCategory(String category){this.category=category;}
    public String getMerchant(){return merchant;} public void setMerchant(String merchant){this.merchant=merchant;}
    public String getPaymentMethod(){return paymentMethod;} public void setPaymentMethod(String paymentMethod){this.paymentMethod=paymentMethod;}
    public LocalDateTime getDateTime(){return dateTime;} public void setDateTime(LocalDateTime dateTime){this.dateTime=dateTime;}
    public String getDescription(){return description;} public void setDescription(String description){this.description=description;}
    public String getStatus(){return status;} public void setStatus(String status){this.status=status;}
    public String getReceiptPath(){return receiptPath;} public void setReceiptPath(String receiptPath){this.receiptPath=receiptPath;}
    public String getExternalReference(){return externalReference;} public void setExternalReference(String externalReference){this.externalReference=externalReference;}
}
