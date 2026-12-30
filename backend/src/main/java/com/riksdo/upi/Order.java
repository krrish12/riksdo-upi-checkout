package com.riksdo.upi;
import jakarta.persistence.*;
import java.time.*;
@Entity @Table(name="orders")
public class Order {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(name="order_code",nullable=false,unique=true) public String orderCode;
 @Column(name="customer_name",nullable=false) public String customerName;
 @Column(nullable=false) public String email;
 @Column(nullable=false) public String whatsapp;
 @Column(name="amount_paise",nullable=false) public Integer amountPaise;
 @Column(nullable=false) public String currency="INR";
 @Column(name="upi_id",nullable=false) public String upiId;
 public String utr;
 @Column(name="payment_date") public LocalDate paymentDate;
 @Column(nullable=false) public String status;
 @Column(name="download_token_hash") public String downloadTokenHash;
 @Column(name="download_token_expires_at") public OffsetDateTime downloadTokenExpiresAt;
 @Column(name="created_at",nullable=false) public OffsetDateTime createdAt=OffsetDateTime.now();
 @Column(name="verified_at") public OffsetDateTime verifiedAt;
 @Column(name="delivered_at") public OffsetDateTime deliveredAt;
}