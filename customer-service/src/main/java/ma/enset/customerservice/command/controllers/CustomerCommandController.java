package ma.enset.customerservice.command.controllers;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import ma.enset.coreapi.customer.commands.CreateCustomerCommand;
import ma.enset.coreapi.customer.commands.DeleteCustomerCommand;
import ma.enset.coreapi.customer.commands.UpdateCustomerCommand;
import ma.enset.customerservice.command.dtos.CustomerRequestDTO;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

@RestController
@RequestMapping("/commands/customers")
@AllArgsConstructor
public class CustomerCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    @PostMapping
    public CompletableFuture<String> create(@Valid @RequestBody CustomerRequestDTO request) {
        return commandGateway.send(new CreateCustomerCommand(
                UUID.randomUUID().toString(),
                request.name(), request.address(), request.email(), request.phone()));
    }

    @PutMapping("/{id}")
    public CompletableFuture<String> update(@PathVariable String id, @Valid @RequestBody CustomerRequestDTO request) {
        return commandGateway.send(new UpdateCustomerCommand(
                id, request.name(), request.address(), request.email(), request.phone()))
                .thenApply(r -> id);
    }

    @DeleteMapping("/{id}")
    public CompletableFuture<String> delete(@PathVariable String id) {
        return commandGateway.send(new DeleteCustomerCommand(id)).thenApply(r -> id);
    }

    /** Diagnostic : relit le flux d'evenements de l'agregat directement dans l'Event Store. */
    @GetMapping("/events/{id}")
    public Stream<?> events(@PathVariable String id) {
        return eventStore.readEvents(id).asStream();
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handle(Exception e) {
        Throwable cause = e.getCause() != null ? e.getCause() : e;
        String message = String.valueOf(cause.getMessage());
        // Axon Server prefixe les erreurs distantes ; on ne renvoie que le message metier
        int idx = message.indexOf("component: ");
        if (idx >= 0) message = message.substring(idx + "component: ".length());
        return ResponseEntity.badRequest().body(Map.of("message", message));
    }
}
