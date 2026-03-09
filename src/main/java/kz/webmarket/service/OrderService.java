package kz.webmarket.service;

import kz.webmarket.dto.OrderItemResponse;
import kz.webmarket.dto.OrderResponse;
import kz.webmarket.exception.InsufficientStockException;
import kz.webmarket.exception.ResourceNotFoundException;
import kz.webmarket.model.*;
import kz.webmarket.repository.OrderRepository;
import kz.webmarket.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CartService cartService;

    public OrderResponse checkout(User user) {
        List<CartItem> cartItems = cartService.getRawCartItems(user.getId());
        if (cartItems.isEmpty()) {
            throw new IllegalArgumentException("Cart is empty");
        }

        List<Long> productIds = cartItems.stream().map(CartItem::getProductId).toList();
        Map<Long, Product> productMap = productRepository.findAllById(productIds).stream()
                .collect(Collectors.toMap(Product::getId, p -> p));

        for (CartItem item : cartItems) {
            Product product = productMap.get(item.getProductId());
            if (product.getStockQuantity() < item.getQuantity()) {
                throw new InsufficientStockException(product.getName());
            }
        }

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CartItem item : cartItems) {
            Product product = productMap.get(item.getProductId());
            product.setStockQuantity(product.getStockQuantity() - item.getQuantity());
            product.setOrderCount(product.getOrderCount() + item.getQuantity());

            BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            totalAmount = totalAmount.add(lineTotal);

            orderItems.add(OrderItem.builder()
                    .productId(product.getId())
                    .productNameSnapshot(product.getName())
                    .priceAtPurchase(product.getPrice())
                    .quantity(item.getQuantity())
                    .lineTotal(lineTotal)
                    .build());
        }

        productRepository.saveAll(productMap.values());

        Order order = Order.builder()
                .userId(user.getId())
                .createdAt(LocalDateTime.now())
                .status(OrderStatus.PENDING)
                .totalAmount(totalAmount)
                .items(orderItems)
                .build();

        orderItems.forEach(oi -> oi.setOrder(order));
        Order saved = orderRepository.save(order);

        cartService.clearCart(user.getId());

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long id, User caller) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));
        if (caller.getRole() != Role.ADMIN && !order.getUserId().equals(caller.getId())) {
            throw new AccessDeniedException("Access denied");
        }
        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toResponse).toList();
    }

    public OrderResponse updateOrderStatus(Long id, OrderStatus status, User caller) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));
        order.setStatus(status);
        return toResponse(orderRepository.save(order));
    }

    private OrderResponse toResponse(Order o) {
        List<OrderItemResponse> itemResponses = o.getItems().stream()
                .map(i -> new OrderItemResponse(
                        i.getProductId(), i.getProductNameSnapshot(),
                        i.getPriceAtPurchase(), i.getQuantity(), i.getLineTotal()))
                .toList();
        return new OrderResponse(o.getId(), o.getUserId(), o.getCreatedAt(),
                o.getStatus(), o.getTotalAmount(), itemResponses);
    }
}
