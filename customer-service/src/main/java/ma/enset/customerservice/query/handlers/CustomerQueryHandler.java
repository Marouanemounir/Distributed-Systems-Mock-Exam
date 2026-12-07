package ma.enset.customerservice.query.handlers;

import lombok.AllArgsConstructor;
import ma.enset.coreapi.customer.dtos.CustomerDTO;
import ma.enset.coreapi.customer.queries.GetAllCustomersQuery;
import ma.enset.coreapi.customer.queries.GetCustomerByIdQuery;
import ma.enset.customerservice.query.mappers.CustomerMapper;
import ma.enset.customerservice.query.repositories.CustomerRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@AllArgsConstructor
public class CustomerQueryHandler {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    @QueryHandler
    public List<CustomerDTO> on(GetAllCustomersQuery query) {
        return customerRepository.findAll().stream().map(customerMapper::toDTO).toList();
    }

    /** Aussi utilisee par order-service pour verifier qu'un client existe (null si introuvable). */
    @QueryHandler
    public CustomerDTO on(GetCustomerByIdQuery query) {
        return customerRepository.findById(query.id()).map(customerMapper::toDTO).orElse(null);
    }
}
