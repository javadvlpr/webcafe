package org.codewithua.webapplicationmain.controller;

import lombok.RequiredArgsConstructor;
import org.codewithua.webapplicationmain.entity.User;
import org.codewithua.webapplicationmain.payload.AddToCartRequest;
import org.codewithua.webapplicationmain.payload.CartResponse;
import org.codewithua.webapplicationmain.service.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class CartController {

    private final CartService cartService;


    @PostMapping
    public ResponseEntity<CartResponse> addToCart(
            @Valid @RequestBody AddToCartRequest request,
            @AuthenticationPrincipal User user
    ) {
        CartResponse cart = cartService.addProductToCart(user.getId(), request);
        return ResponseEntity.ok(cart);
    }


    @GetMapping
    public ResponseEntity<CartResponse> getCart(
            @AuthenticationPrincipal User user
    ) {
        CartResponse cart = cartService.getCart(user.getId());
        return ResponseEntity.ok(cart);
    }

    @PutMapping("/{cartItemId}/quantity")
    public ResponseEntity<CartResponse> updateCartItem(
            @AuthenticationPrincipal User user,
            @PathVariable Long cartItemId,
            @RequestParam @Min(value = 0, message = "Miqdor manfiy bo'lishi mumkin emas") Integer quantity
    ) {
        CartResponse cart = cartService.updateCartItemQuantity(user.getId(), cartItemId, quantity);
        return ResponseEntity.ok(cart);
    }


    @DeleteMapping("/{cartItemId}")
    public ResponseEntity<Void> removeFromCart(
            @AuthenticationPrincipal User user,
            @PathVariable Long cartItemId
    ) {
        cartService.removeProductFromCart(user.getId(), cartItemId);
        return ResponseEntity.noContent().build();
    }


    @DeleteMapping("/clear")
    public ResponseEntity<Void> clearCart(
            @AuthenticationPrincipal User user
    ) {
        cartService.clearCart(user.getId());
        return ResponseEntity.noContent().build();
    }
}