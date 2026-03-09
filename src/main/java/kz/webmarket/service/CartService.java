package kz.webmarket.service;

import kz.webmarket.dto.CartItemRequest;
import kz.webmarket.dto.CartItemResponse;
import kz.webmarket.dto.CartResponse;
import kz.webmarket.exception.ResourceNotFoundException;
import kz.webmarket.model.CartItem;
import kz.webmarket.model.Product;
import kz.webmarket.repository.CartItemRepository;
import kz.webmarket.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public CartResponse getCart(Long userId) {
        List<CartItem> cartItems = cartItemRepository.findByUserId(userId);
        List<Long> productIds = cartItems.stream().map(CartItem::getProductId).toList();
        Map<Long, Product> products = productRepository.findAllById(productIds).stream()
                .collect(Collectors.toMap(Product::getId, p -> p));

        List<CartItemResponse> responses = cartItems.stream()
                .map(item -> {
                    Product p = products.get(item.getProductId());
                    BigDecimal lineTotal = p.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                    return new CartItemResponse(item.getId(), item.getProductId(),
                            p.getName(), p.getPrice(), item.getQuantity(), lineTotal);
                })
                .toList();

        BigDecimal grandTotal = responses.stream()
                .map(CartItemResponse::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponse(responses, grandTotal);
    }

    public CartResponse addToCart(Long userId, CartItemRequest request) {
        productRepository.findById(request.productId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + request.productId()));

        cartItemRepository.findByUserIdAndProductId(userId, request.productId())
                .ifPresentOrElse(
                        item -> {
                            item.setQuantity(item.getQuantity() + request.quantity());
                            cartItemRepository.save(item);
                        },
                        () -> cartItemRepository.save(CartItem.builder()
                                .userId(userId)
                                .productId(request.productId())
                                .quantity(request.quantity())
                                .build())
                );

        return getCart(userId);
    }

    public CartResponse updateCartItem(Long userId, Long productId, CartItemRequest request) {
        CartItem item = cartItemRepository.findByUserIdAndProductId(userId, productId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));

        if (request.quantity() == 0) {
            cartItemRepository.delete(item);
        } else {
            item.setQuantity(request.quantity());
            cartItemRepository.save(item);
        }

        return getCart(userId);
    }

    public void removeFromCart(Long userId, Long productId) {
        cartItemRepository.deleteByUserIdAndProductId(userId, productId);
    }

    void clearCart(Long userId) {
        cartItemRepository.deleteByUserId(userId);
    }

    List<CartItem> getRawCartItems(Long userId) {
        return cartItemRepository.findByUserId(userId);
    }
}
