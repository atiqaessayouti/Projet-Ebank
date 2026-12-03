package ma.enset.ebank.account;

import jakarta.persistence.*;
 import java.math.BigDecimal;
 import java.time.Instant;
 @Entity
 public class BankAccount {
     @Id private String id;
     @Column(nullable=false,precision=19,scale=2) private BigDecimal balance;
     private Instant createdAt;
     @Enumerated(EnumType.STRING) private AccountType type;
     private Long customerId;
     public BankAccount(){}
     public BankAccount(String id, BigDecimal balance, Instant createdAt, AccountType type, Long customerId){this.id=id;this.balance=balance;this.createdAt=createdAt;this.type=type;this.customerId=customerId;}
     public String getId(){return id;} public BigDecimal getBalance(){return balance;} public Instant getCreatedAt(){return createdAt;} public AccountType getType(){return type;} public Long getCustomerId(){return customerId;}
 }