package ma.enset.inventoryservice.query.handlers;

import lombok.AllArgsConstructor;
import ma.enset.coreapi.inventory.dtos.CategoryDTO;
import ma.enset.coreapi.inventory.dtos.ProductDTO;
import ma.enset.coreapi.inventory.queries.GetAllCategoriesQuery;
import ma.enset.coreapi.inventory.queries.GetAllProductsQuery;
import ma.enset.coreapi.inventory.queries.GetProductByIdQuery;
import ma.enset.coreapi.inventory.queries.GetProductsByCategoryQuery;
import ma.enset.inventoryservice.query.mappers.InventoryMapper;
import ma.enset.inventoryservice.query.repositories.CategoryRepository;
import ma.enset.inventoryservice.query.repositories.ProductRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@AllArgsConstructor
@Transactional(readOnly = true)
public class InventoryQueryHandler {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final InventoryMapper mapper;

    @QueryHandler
    public List<CategoryDTO> on(GetAllCategoriesQuery query) {
        return categoryRepository.findAll().stream()
                .map(c -> mapper.toDTO(c, productRepository.countByCategoryId(c.getId())))
                .toList();
    }

    @QueryHandler
    public List<ProductDTO> on(GetAllProductsQuery query) {
        return productRepository.findAll().stream().map(mapper::toDTO).toList();
    }

    @QueryHandler
    public List<ProductDTO> on(GetProductsByCategoryQuery query) {
        return productRepository.findByCategoryId(query.categoryId()).stream().map(mapper::toDTO).toList();
    }

    /** Aussi utilisee par order-service pour valider les lignes de commande (null si introuvable). */
    @QueryHandler
    public ProductDTO on(GetProductByIdQuery query) {
        return productRepository.findById(query.id()).map(mapper::toDTO).orElse(null);
    }
}
