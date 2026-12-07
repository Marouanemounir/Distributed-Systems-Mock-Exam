package ma.enset.orderservice.query.repositories;

import ma.enset.orderservice.query.entities.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, String> {
    List<Order> findByCustomerIdOrderByOrderDateDesc(String customerId);
    List<Order> findAllByOrderByOrderDateDesc();
}
