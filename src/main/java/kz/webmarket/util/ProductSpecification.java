package kz.webmarket.util;

import kz.webmarket.dto.ProductFilterRequest;
import kz.webmarket.model.Product;
import org.springframework.data.jpa.domain.Specification;

public class ProductSpecification {

    public static Specification<Product> from(ProductFilterRequest filter) {
        Specification<Product> spec = Specification.where((Specification<Product>) null);

        if (filter.name() != null && !filter.name().isBlank()) {
            spec = spec.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("name")), "%" + filter.name().toLowerCase() + "%"));
        }

        if (filter.category() != null && !filter.category().isBlank()) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("category"), filter.category()));
        }

        if (filter.minPrice() != null) {
            spec = spec.and((root, query, cb) ->
                    cb.greaterThanOrEqualTo(root.get("price"), filter.minPrice()));
        }

        if (filter.maxPrice() != null) {
            spec = spec.and((root, query, cb) ->
                    cb.lessThanOrEqualTo(root.get("price"), filter.maxPrice()));
        }

        if (filter.inStockOnly()) {
            spec = spec.and((root, query, cb) ->
                    cb.greaterThan(root.get("stockQuantity"), 0));
        }

        return spec;
    }
}
