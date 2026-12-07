package ma.enset.inventoryservice.query.controllers;

import lombok.AllArgsConstructor;
import ma.enset.coreapi.inventory.dtos.CategoryDTO;
import ma.enset.coreapi.inventory.dtos.ProductDTO;
import ma.enset.coreapi.inventory.queries.GetAllCategoriesQuery;
import ma.enset.coreapi.inventory.queries.GetAllProductsQuery;
import ma.enset.coreapi.inventory.queries.GetProductByIdQuery;
import ma.enset.coreapi.inventory.queries.GetProductsByCategoryQuery;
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
@RequestMapping("/queries")
@AllArgsConstructor
public class InventoryQueryController {

    private final QueryGateway queryGateway;

    @GetMapping("/categories")
    public CompletableFuture<List<CategoryDTO>> categories() {
        return queryGateway.query(new GetAllCategoriesQuery(), ResponseTypes.multipleInstancesOf(CategoryDTO.class));
    }

    @GetMapping("/categories/{id}/products")
    public CompletableFuture<List<ProductDTO>> productsByCategory(@PathVariable String id) {
        return queryGateway.query(new GetProductsByCategoryQuery(id), ResponseTypes.multipleInstancesOf(ProductDTO.class));
    }

    @GetMapping("/products")
    public CompletableFuture<List<ProductDTO>> products() {
        return queryGateway.query(new GetAllProductsQuery(), ResponseTypes.multipleInstancesOf(ProductDTO.class));
    }

    @GetMapping("/products/{id}")
    public CompletableFuture<ResponseEntity<ProductDTO>> product(@PathVariable String id) {
        return queryGateway.query(new GetProductByIdQuery(id), ResponseTypes.instanceOf(ProductDTO.class))
                .thenApply(p -> p == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(p));
    }
}
