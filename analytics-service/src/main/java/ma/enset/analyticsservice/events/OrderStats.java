package ma.enset.analyticsservice.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Agregat d'une fenetre de 5 secondes : nombre de commandes et chiffre d'affaires. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderStats {
    private long count;
    private double total;
    private long windowStart;
    private long windowEnd;

    public OrderStats add(double orderTotal) {
        this.count++;
        this.total += orderTotal;
        return this;
    }
}
