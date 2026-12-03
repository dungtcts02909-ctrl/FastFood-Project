package com.fastfood.service;

import com.fastfood.model.Models.Order;
import com.fastfood.model.Models.OrderItem;
import com.fastfood.model.Models.OrderStatus;

import java.util.List;
import java.util.Optional;

public interface OrderService {
    Order create(long userId, List<OrderItem> items);

    List<Order> findByUser(long userId);

    Optional<Order> findById(long orderId);

    Order updateStatus(long orderId, OrderStatus status);
}
