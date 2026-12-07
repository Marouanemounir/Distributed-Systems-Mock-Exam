package ma.enset.orderservice.command.services;

import lombok.AllArgsConstructor;
import ma.enset.coreapi.customer.dtos.CustomerDTO;
import ma.enset.coreapi.customer.queries.GetCustomerByIdQuery;
import ma.enset.coreapi.inventory.dtos.ProductDTO;
import ma.enset.coreapi.inventory.enums.ProductState;
import ma.enset.coreapi.inventory.queries.GetProductByIdQuery;
import ma.enset.coreapi.order.commands.CreateOrderCommand;
import ma.enset.coreapi.order.dtos.OrderLineDTO;
import ma.enset.orderservice.command.dtos.OrderLineRequestDTO;
import ma.enset.orderservice.command.dtos.OrderRequestDTO;
import ma.enset.orderservice.command.exceptions.InvalidOrderException;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Prepare la commande CreateOrderCommand : verifie le client et les produits en interrogeant
 * customer-service et inventory-service par le bus de requetes d'Axon Server.
 */
@Service
@AllArgsConstructor
public class OrderCommandService {

    private final CommandGateway commandGateway;
    private final QueryGateway queryGateway;

    public CompletableFuture<String> createOrder(OrderRequestDTO request) {
        CustomerDTO customer = queryGateway
                .query(new GetCustomerByIdQuery(request.customerId()), ResponseTypes.instanceOf(CustomerDTO.class))
                .join();
        if (customer == null)
            throw new InvalidOrderException(String.format("Customer %s not found", request.customerId()));

        List<OrderLineDTO> lines = new ArrayList<>();
        for (OrderLineRequestDTO line : request.lines()) {
            ProductDTO product = queryGateway
                    .query(new GetProductByIdQuery(line.productId()), ResponseTypes.instanceOf(ProductDTO.class))
                    .join();
            if (product == null)
                throw new InvalidOrderException(String.format("Product %s not found", line.productId()));
            if (product.state() != ProductState.AVAILABLE)
                throw new InvalidOrderException(String.format("Product %s is not available (%s)", product.name(), product.state()));
            if (product.quantity() < line.quantity())
                throw new InvalidOrderException(String.format("Insufficient stock for %s: requested %d, available %d",
                        product.name(), line.quantity(), product.quantity()));
            lines.add(new OrderLineDTO(product.id(), product.name(), line.quantity(), product.price(), line.discount()));
        }

        String address = request.deliveryAddress() != null ? request.deliveryAddress() : customer.address();
        return commandGateway.send(new CreateOrderCommand(UUID.randomUUID().toString(), customer.id(),
                request.deliveryDate(), address, lines));
    }
}
