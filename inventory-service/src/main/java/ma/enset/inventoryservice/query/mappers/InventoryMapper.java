package ma.enset.inventoryservice.query.mappers;

import ma.enset.coreapi.inventory.dtos.CategoryDTO;
import ma.enset.coreapi.inventory.dtos.ProductDTO;
import ma.enset.inventoryservice.query.entities.Category;
import ma.enset.inventoryservice.query.entities.Product;
import org.springframework.stereotype.Component;

@Component
public class InventoryMapper {

    public ProductDTO toDTO(Product p) {
        Category c = p.getCategory();
        return new ProductDTO(p.getId(), p.getName(), p.getPrice(), p.getQuantity(), p.getState(),
                c != null ? c.getId() : null, c != null ? c.getName() : null);
    }

    public CategoryDTO toDTO(Category c, long productsCount) {
        return new CategoryDTO(c.getId(), c.getName(), c.getDescription(), productsCount);
    }
}
