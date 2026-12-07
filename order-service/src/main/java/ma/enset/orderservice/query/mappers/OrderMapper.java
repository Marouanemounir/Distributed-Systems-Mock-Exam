package ma.enset.orderservice.query.mappers;

import ma.enset.orderservice.query.dtos.OrderLineResponseDTO;
import ma.enset.orderservice.query.dtos.OrderResponseDTO;
import ma.enset.orderservice.query.entities.Order;
import org.springframework.stereotype.Component;

@Component
public class OrderMapper {
    public OrderResponseDTO toDTO(Order order) {
        return new OrderResponseDTO(order.getId(), order.getCustomerId(), order.getOrderDate(),
                order.getDeliveryDate(), order.getDeliveryAddress(), order.getStatus(), order.getTotal(),
                order.getLines().stream()
                        .map(l -> new OrderLineResponseDTO(l.getId(), l.getProductId(), l.getProductName(),
                                l.getQuantity(), l.getUnitPrice(), l.getDiscount(), l.getAmount()))
                        .toList());
    }
}
