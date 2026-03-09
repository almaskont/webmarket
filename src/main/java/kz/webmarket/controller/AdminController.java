package kz.webmarket.controller;

import jakarta.validation.Valid;
import kz.webmarket.dto.OrderResponse;
import kz.webmarket.dto.OrderStatusUpdateRequest;
import kz.webmarket.model.User;
import kz.webmarket.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final OrderService orderService;

    @GetMapping("/orders")
    public List<OrderResponse> getAllOrders() {
        return orderService.getAllOrders();
    }

    @PutMapping("/orders/{id}/status")
    public OrderResponse updateOrderStatus(@PathVariable Long id,
                                           @Valid @RequestBody OrderStatusUpdateRequest request,
                                           Authentication auth) {
        return orderService.updateOrderStatus(id, request.status(), (User) auth.getPrincipal());
    }
}
