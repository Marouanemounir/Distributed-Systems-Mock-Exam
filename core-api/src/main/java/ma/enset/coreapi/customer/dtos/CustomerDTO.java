package ma.enset.coreapi.customer.dtos;

/**
 * Vue d'un client exposee aux autres micro-services via le bus de requetes.
 */
public record CustomerDTO(String id, String name, String address, String email, String phone) {
}
