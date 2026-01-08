package org.codewithua.webapplicationmain.service;


import org.codewithua.webapplicationmain.payload.AddToCartRequest;
import org.codewithua.webapplicationmain.payload.CartResponse;

public interface CartService {

    CartResponse addProductToCart(Long userId, AddToCartRequest request);

    CartResponse updateCartItemQuantity(Long userId, Long cartItemId, Integer newQuantity);

    CartResponse getCart(Long userId);

    void removeProductFromCart(Long userId, Long cartItemId);

    void clearCart(Long userId);
}