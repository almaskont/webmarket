package kz.webmarket.service;

import kz.webmarket.dto.ProductFilterRequest;
import kz.webmarket.dto.ProductRequest;
import kz.webmarket.dto.ProductResponse;
import kz.webmarket.exception.ResourceNotFoundException;
import kz.webmarket.model.Product;
import kz.webmarket.model.Role;
import kz.webmarket.model.User;
import kz.webmarket.repository.ProductRepository;
import kz.webmarket.util.ProductSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {

    private final ProductRepository productRepository;

    public ProductResponse createProduct(ProductRequest request, User supplier) {
        Product product = Product.builder()
                .name(request.name())
                .description(request.description())
                .price(request.price())
                .stockQuantity(request.stockQuantity())
                .category(request.category())
                .imageUrl(request.imageUrl())
                .supplierId(supplier.getId())
                .build();
        return toResponse(productRepository.save(product));
    }

    public ProductResponse updateProduct(Long id, ProductRequest request, User caller) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
        if (caller.getRole() == Role.SUPPLIER && !product.getSupplierId().equals(caller.getId())) {
            throw new AccessDeniedException("You do not own this product");
        }
        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
        product.setCategory(request.category());
        product.setImageUrl(request.imageUrl());
        return toResponse(productRepository.save(product));
    }

    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
        productRepository.delete(product);
    }

    @Transactional(readOnly = true)
    public ProductResponse getProduct(Long id) {
        return toResponse(productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id)));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getPopularProducts() {
        return productRepository.findTop10ByOrderByOrderCountDesc().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getMyProducts(User supplier) {
        return productRepository.findBySupplierId(supplier.getId()).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> searchProducts(String name) {
        return productRepository.findByNameContainingIgnoreCase(name).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsByCategory(String category) {
        return productRepository.findByCategory(category).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> filterProducts(ProductFilterRequest filter) {
        String sortField = switch (filter.sortBy() == null ? "" : filter.sortBy()) {
            case "price" -> "price";
            case "name" -> "name";
            case "popularity" -> "orderCount";
            default -> "id";
        };
        Sort.Direction dir = "desc".equalsIgnoreCase(filter.sortDir()) ? Sort.Direction.DESC : Sort.Direction.ASC;
        int pageSize = filter.size() > 0 ? filter.size() : 20;
        int pageNum = filter.page() >= 0 ? filter.page() : 0;
        Pageable pageable = PageRequest.of(pageNum, pageSize, Sort.by(dir, sortField));
        return productRepository.findAll(ProductSpecification.from(filter), pageable).map(this::toResponse);
    }

    public ProductResponse updateImageUrl(Long id, String imageUrl, User caller) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
        if (caller.getRole() == Role.SUPPLIER && !product.getSupplierId().equals(caller.getId())) {
            throw new AccessDeniedException("You do not own this product");
        }
        product.setImageUrl(imageUrl);
        return toResponse(productRepository.save(product));
    }

    private ProductResponse toResponse(Product p) {
        return new ProductResponse(
                p.getId(), p.getName(), p.getDescription(), p.getPrice(),
                p.getStockQuantity(), p.getCategory(), p.getImageUrl(),
                p.getOrderCount(), p.getSupplierId()
        );
    }
}
