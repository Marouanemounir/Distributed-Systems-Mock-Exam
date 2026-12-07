package ma.enset.orderservice.command.controllers;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import ma.enset.coreapi.order.commands.ChangeOrderStatusCommand;
import ma.enset.orderservice.command.dtos.OrderRequestDTO;
import ma.enset.orderservice.command.dtos.OrderStatusRequestDTO;
import ma.enset.orderservice.command.services.OrderCommandService;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

@RestController
@RequestMapping("/commands/orders")
@AllArgsConstructor
public class OrderCommandController {

    private final OrderCommandService orderCommandService;
    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    @PostMapping
    public CompletableFuture<String> create(@Valid @RequestBody OrderRequestDTO request) {
        return orderCommandService.createOrder(request);
    }

    @PutMapping("/{id}/status")
    public CompletableFuture<String> changeStatus(@PathVariable String id, @Valid @RequestBody OrderStatusRequestDTO request) {
        return commandGateway.send(new ChangeOrderStatusCommand(id, request.status())).thenApply(r -> id);
    }

    @GetMapping("/events/{id}")
    public Stream<?> events(@PathVariable String id) {
        return eventStore.readEvents(id).asStream();
    }
}
