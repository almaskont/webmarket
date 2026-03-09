package kz.webmarket.controller;

import jakarta.validation.Valid;
import kz.webmarket.dto.OrderResponse;
import kz.webmarket.dto.OrderStatusUpdateRequest;
import kz.webmarket.dto.ProductResponse;
import kz.webmarket.model.User;
import kz.webmarket.service.OrderService;
import kz.webmarket.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/supplier")
@RequiredArgsConstructor
public class SupplierController {

    private final ProductService productService;
    private final OrderService orderService;

    @GetMapping("/products")
    public List<ProductResponse> getMyProducts(Authentication auth) {
        return productService.getMyProducts((User) auth.getPrincipal());
    }

    @PutMapping("/orders/{id}/status")
    public OrderResponse updateOrderStatus(@PathVariable Long id,
                                           @Valid @RequestBody OrderStatusUpdateRequest request,
                                           Authentication auth) {
        return orderService.updateOrderStatus(id, request.status(), (User) auth.getPrincipal());
    }
}
