package com.etoxto.orderprocessor.repository;

import com.etoxto.orderprocessor.data.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Long, OrderEntity> {}
