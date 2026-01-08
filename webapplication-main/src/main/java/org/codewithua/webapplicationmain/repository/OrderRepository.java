package org.codewithua.webapplicationmain.repository;

import org.codewithua.webapplicationmain.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findAllByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<Order> findByOrderNumber(String orderNumber);

    @Query("SELECT o FROM Order o WHERE o.user.id = :userId AND o.id = :orderId")
    Optional<Order> findByUserIdAndOrderId(Long userId, Long orderId);

    List<Order> findAllByStatusOrderByCreatedAtDesc(Order.OrderStatus status);
}
