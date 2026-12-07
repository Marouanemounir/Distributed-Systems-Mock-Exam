package ma.enset.inventoryservice.command.controllers;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import ma.enset.coreapi.inventory.commands.*;
import ma.enset.inventoryservice.command.dtos.ProductRequestDTO;
import ma.enset.inventoryservice.command.dtos.StateRequestDTO;
import ma.enset.inventoryservice.command.dtos.StockRequestDTO;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

@RestController
@RequestMapping("/commands/products")
@AllArgsConstructor
public class ProductCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    @PostMapping
    public CompletableFuture<String> create(@Valid @RequestBody ProductRequestDTO request) {
        return commandGateway.send(new CreateProductCommand(UUID.randomUUID().toString(),
                request.name(), request.price(), request.quantity(), request.categoryId()));
    }

    @PutMapping("/{id}")
    public CompletableFuture<String> update(@PathVariable String id, @Valid @RequestBody ProductRequestDTO request) {
        return commandGateway.send(new UpdateProductCommand(id, request.name(), request.price(), request.categoryId()))
                .thenApply(r -> id);
    }

    @PostMapping("/{id}/stock")
    public CompletableFuture<String> addStock(@PathVariable String id, @Valid @RequestBody StockRequestDTO request) {
        return commandGateway.send(new AddProductStockCommand(id, request.quantity())).thenApply(r -> id);
    }

    @PutMapping("/{id}/state")
    public CompletableFuture<String> changeState(@PathVariable String id, @Valid @RequestBody StateRequestDTO request) {
        return commandGateway.send(new ChangeProductStateCommand(id, request.state())).thenApply(r -> id);
    }

    @GetMapping("/events/{id}")
    public Stream<?> events(@PathVariable String id) {
        return eventStore.readEvents(id).asStream();
    }
}
