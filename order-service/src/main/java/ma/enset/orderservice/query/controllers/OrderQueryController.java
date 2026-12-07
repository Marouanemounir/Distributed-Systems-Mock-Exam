package ma.enset.orderservice.query.controllers;

import lombok.AllArgsConstructor;
import ma.enset.coreapi.order.queries.GetAllOrdersQuery;
import ma.enset.coreapi.order.queries.GetOrderByIdQuery;
import ma.enset.coreapi.order.queries.GetOrdersByCustomerQuery;
import ma.enset.orderservice.query.dtos.OrderResponseDTO;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/queries/orders")
@AllArgsConstructor
public class OrderQueryController {

    private final QueryGateway queryGateway;

    @GetMapping
    public CompletableFuture<List<OrderResponseDTO>> orders() {
        return queryGateway.query(new GetAllOrdersQuery(), ResponseTypes.multipleInstancesOf(OrderResponseDTO.class));
    }

    @GetMapping("/{id}")
    public CompletableFuture<ResponseEntity<OrderResponseDTO>> order(@PathVariable String id) {
        return queryGateway.query(new GetOrderByIdQuery(id), ResponseTypes.instanceOf(OrderResponseDTO.class))
                .thenApply(o -> o == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(o));
    }

    @GetMapping("/customer/{customerId}")
    public CompletableFuture<List<OrderResponseDTO>> ordersByCustomer(@PathVariable String customerId) {
        return queryGateway.query(new GetOrdersByCustomerQuery(customerId), ResponseTypes.multipleInstancesOf(OrderResponseDTO.class));
    }
}
