package ma.enset.orderservice.query.handlers;

import lombok.AllArgsConstructor;
import ma.enset.coreapi.order.queries.GetAllOrdersQuery;
import ma.enset.coreapi.order.queries.GetOrderByIdQuery;
import ma.enset.coreapi.order.queries.GetOrdersByCustomerQuery;
import ma.enset.orderservice.query.dtos.OrderResponseDTO;
import ma.enset.orderservice.query.mappers.OrderMapper;
import ma.enset.orderservice.query.repositories.OrderRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@AllArgsConstructor
@Transactional(readOnly = true)
public class OrderQueryHandler {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;

    @QueryHandler
    public List<OrderResponseDTO> on(GetAllOrdersQuery query) {
        return orderRepository.findAllByOrderByOrderDateDesc().stream().map(orderMapper::toDTO).toList();
    }

    @QueryHandler
    public List<OrderResponseDTO> on(GetOrdersByCustomerQuery query) {
        return orderRepository.findByCustomerIdOrderByOrderDateDesc(query.customerId()).stream()
                .map(orderMapper::toDTO).toList();
    }

    @QueryHandler
    public OrderResponseDTO on(GetOrderByIdQuery query) {
        return orderRepository.findById(query.id()).map(orderMapper::toDTO).orElse(null);
    }
}
