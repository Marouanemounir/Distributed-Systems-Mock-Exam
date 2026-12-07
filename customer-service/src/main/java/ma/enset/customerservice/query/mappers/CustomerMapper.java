package ma.enset.customerservice.query.mappers;

import ma.enset.coreapi.customer.dtos.CustomerDTO;
import ma.enset.customerservice.query.entities.Customer;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {
    public CustomerDTO toDTO(Customer customer) {
        return new CustomerDTO(customer.getId(), customer.getName(), customer.getAddress(),
                customer.getEmail(), customer.getPhone());
    }
}
