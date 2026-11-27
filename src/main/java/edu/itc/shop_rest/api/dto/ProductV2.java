package edu.itc.shop_rest.api.dto;

import java.math.BigDecimal;
import edu.itc.shop_rest.domain.Money;
import edu.itc.shop_rest.domain.Product;

public record ProductV2(
    long id,
    String name,
    String sku,
    Money price,
    int stock,
    boolean available
) {

    public static ProductV2 from(Product product) {

        return new ProductV2(
            product.id(),
            product.name(),
            product.sku(),
            new Money(product.price(), "EUR"),
            product.stock(),
            product.stock() > 0
        );
    }
}