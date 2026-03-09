package kz.webmarket.controller;

import jakarta.validation.Valid;
import kz.webmarket.dto.CartItemRequest;
import kz.webmarket.dto.CartResponse;
import kz.webmarket.model.User;
import kz.webmarket.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public CartResponse getCart(Authentication auth) {
        return cartService.getCart(((User) auth.getPrincipal()).getId());
    }

    @PostMapping
    public CartResponse addToCart(@Valid @RequestBody CartItemRequest request, Authentication auth) {
        return cartService.addToCart(((User) auth.getPrincipal()).getId(), request);
    }

    @PutMapping("/{productId}")
    public CartResponse updateCartItem(@PathVariable Long productId,
                                       @Valid @RequestBody CartItemRequest request,
                                       Authentication auth) {
        return cartService.updateCartItem(((User) auth.getPrincipal()).getId(), productId, request);
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> removeFromCart(@PathVariable Long productId, Authentication auth) {
        cartService.removeFromCart(((User) auth.getPrincipal()).getId(), productId);
        return ResponseEntity.noContent().build();
    }
}
