package com.abig.Cartify.repository;

import com.abig.Cartify.model.Order;
import com.abig.Cartify.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Integer> {
    List<Order> findByUserOrderByCreatedAtDesc(User user);
}