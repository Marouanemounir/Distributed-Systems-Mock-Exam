package ma.enset.inventoryservice.command.controllers;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import ma.enset.coreapi.inventory.commands.CreateCategoryCommand;
import ma.enset.coreapi.inventory.commands.UpdateCategoryCommand;
import ma.enset.inventoryservice.command.dtos.CategoryRequestDTO;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/categories")
@AllArgsConstructor
public class CategoryCommandController {

    private final CommandGateway commandGateway;

    @PostMapping
    public CompletableFuture<String> create(@Valid @RequestBody CategoryRequestDTO request) {
        return commandGateway.send(new CreateCategoryCommand(UUID.randomUUID().toString(), request.name(), request.description()));
    }

    @PutMapping("/{id}")
    public CompletableFuture<String> update(@PathVariable String id, @Valid @RequestBody CategoryRequestDTO request) {
        return commandGateway.send(new UpdateCategoryCommand(id, request.name(), request.description())).thenApply(r -> id);
    }
}
