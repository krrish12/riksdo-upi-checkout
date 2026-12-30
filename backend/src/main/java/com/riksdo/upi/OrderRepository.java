package com.riksdo.upi;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface OrderRepository extends JpaRepository<Order,Long> {
 Optional<Order> findByOrderCode(String orderCode);
 boolean existsByUtr(String utr);
 List<Order> findAllByOrderByCreatedAtDesc();
}