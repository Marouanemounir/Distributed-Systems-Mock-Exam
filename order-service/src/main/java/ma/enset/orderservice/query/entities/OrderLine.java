package ma.enset.orderservice.query.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderLine {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String productId;
    private String productName;
    private int quantity;
    private double unitPrice;
    private double discount;   // pourcentage 0..100
    @ManyToOne(fetch = FetchType.LAZY)
    private Order order;

    public double getAmount() {
        return quantity * unitPrice * (1 - discount / 100);
    }
}
