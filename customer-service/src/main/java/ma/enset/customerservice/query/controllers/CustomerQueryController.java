package ma.enset.customerservice.query.controllers;

import lombok.AllArgsConstructor;
import ma.enset.coreapi.customer.dtos.CustomerDTO;
import ma.enset.coreapi.customer.queries.GetAllCustomersQuery;
import ma.enset.coreapi.customer.queries.GetCustomerByIdQuery;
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
@RequestMapping("/queries/customers")
@AllArgsConstructor
public class CustomerQueryController {

    private final QueryGateway queryGateway;

    @GetMapping
    public CompletableFuture<List<CustomerDTO>> customers() {
        return queryGateway.query(new GetAllCustomersQuery(), ResponseTypes.multipleInstancesOf(CustomerDTO.class));
    }

    @GetMapping("/{id}")
    public CompletableFuture<ResponseEntity<CustomerDTO>> customer(@PathVariable String id) {
        return queryGateway.query(new GetCustomerByIdQuery(id), ResponseTypes.instanceOf(CustomerDTO.class))
                .thenApply(c -> c == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(c));
    }
}
