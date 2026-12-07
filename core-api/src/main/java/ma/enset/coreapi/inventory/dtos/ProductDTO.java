package ma.enset.coreapi.inventory.dtos;

import ma.enset.coreapi.inventory.enums.ProductState;

/**
 * Vue d'un produit exposee aux autres micro-services via le bus de requetes.
 */
public record ProductDTO(String id, String name, double price, int quantity, ProductState state,
                         String categoryId, String categoryName) {
}
