package kz.webmarket.service;

import kz.webmarket.dto.SavedItemResponse;
import kz.webmarket.exception.ResourceNotFoundException;
import kz.webmarket.model.Product;
import kz.webmarket.model.SavedItem;
import kz.webmarket.repository.ProductRepository;
import kz.webmarket.repository.SavedItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class SavedItemService {

    private final SavedItemRepository savedItemRepository;
    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public List<SavedItemResponse> getSavedItems(Long userId) {
        List<SavedItem> items = savedItemRepository.findByUserId(userId);
        List<Long> productIds = items.stream().map(SavedItem::getProductId).toList();
        Map<Long, Product> products = productRepository.findAllById(productIds).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));
        return items.stream().map(item -> toResponse(item, products.get(item.getProductId()))).toList();
    }

    public SavedItemResponse saveItem(Long userId, Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));
        if (savedItemRepository.existsByUserIdAndProductId(userId, productId)) {
            SavedItem existing = savedItemRepository.findByUserIdAndProductId(userId, productId).get();
            return toResponse(existing, product);
        }
        SavedItem saved = savedItemRepository.save(SavedItem.builder()
                .userId(userId)
                .productId(productId)
                .build());
        return toResponse(saved, product);
    }

    public void removeSavedItem(Long userId, Long productId) {
        if (!savedItemRepository.existsByUserIdAndProductId(userId, productId)) {
            throw new ResourceNotFoundException("Saved item not found for product: " + productId);
        }
        savedItemRepository.deleteByUserIdAndProductId(userId, productId);
    }

    @Transactional(readOnly = true)
    public boolean isItemSaved(Long userId, Long productId) {
        return savedItemRepository.existsByUserIdAndProductId(userId, productId);
    }

    private SavedItemResponse toResponse(SavedItem item, Product product) {
        return new SavedItemResponse(
                item.getId(),
                item.getProductId(),
                product != null ? product.getName() : null,
                product != null ? product.getPrice() : null,
                product != null ? product.getImageUrl() : null,
                item.getSavedAt()
        );
    }
}
