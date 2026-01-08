package org.codewithua.webapplicationmain.service.impl;

import lombok.RequiredArgsConstructor;
import org.codewithua.webapplicationmain.entity.CartItem;
import org.codewithua.webapplicationmain.entity.Country;
import org.codewithua.webapplicationmain.entity.Product;
import org.codewithua.webapplicationmain.entity.User;
import org.codewithua.webapplicationmain.payload.AddToCartRequest;
import org.codewithua.webapplicationmain.payload.CartItemResponse;
import org.codewithua.webapplicationmain.payload.CartResponse;
import org.codewithua.webapplicationmain.repository.CartItemRepository;
import org.codewithua.webapplicationmain.repository.CountryRepository;
import org.codewithua.webapplicationmain.repository.UserRepository;
import org.codewithua.webapplicationmain.service.CartService;
import org.codewithua.webapplicationmain.service.ProductService;
import org.springframework.stereotype.Service;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductService productService;
    private final CurrencyService currencyService;
    private final UserRepository userRepository;
    private final CountryRepository countryRepository;

    @Override
    @Transactional
    public CartResponse addProductToCart(Long userId, AddToCartRequest request) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User topilmadi: " + userId));
        Product product = productService.getProductById(request.getProductId());

        if (request.getQuantity() > product.getMaxQuantity()) {
            throw new RuntimeException("Mahsulot miqdori maksimal ruxsat etilgan " + product.getMaxQuantity() + " dan oshib ketdi.");
        }

        Country country = countryRepository.findByCountryCode(request.getCountryCode()).orElseThrow();

        BigDecimal finalBasePrice = currencyService.calculateFinalBasePrice(
                product, request.getSelectedModifierIds());

        BigDecimal convertedPrice = currencyService.convertBasePrice(finalBasePrice, country);
        BigDecimal unitPrice = currencyService.calculateFinalPrice(convertedPrice, country.getVat());
        String currency = country.getCurrency();

        // Find existing cart item with same product AND same modifiers
        List<CartItem> userCartItems = cartItemRepository.findAllByUserId(userId);
        Optional<CartItem> existingItem = userCartItems.stream()
            .filter(item -> item.getProduct().getId().equals(product.getId()))
            .filter(item -> {
                List<String> itemModifiers = item.getSelectedModifiers() != null ? item.getSelectedModifiers() : Collections.emptyList();
                List<String> requestModifiers = request.getSelectedModifierIds() != null ? request.getSelectedModifierIds() : Collections.emptyList();
                return new HashSet<>(itemModifiers).equals(new HashSet<>(requestModifiers));
            })
            .findFirst();

        CartItem cartItem;
        if (existingItem.isPresent()) {
            cartItem = existingItem.get();
            int newTotalQuantity = cartItem.getQuantity() + request.getQuantity();

            if (newTotalQuantity > product.getMaxQuantity()) {
                throw new RuntimeException("Mahsulotning umumiy miqdori maksimal ruxsat etilgan " + product.getMaxQuantity() + " dan oshib ketdi.");
            }

            cartItem.setQuantity(newTotalQuantity);
            cartItem.setUnitPrice(unitPrice);

        } else {
            cartItem = CartItem.builder()
                    .user(user)
                    .product(product)
                    .quantity(request.getQuantity())
                    .unitPrice(unitPrice)
                    .currency(currency)
                    .selectedModifiers(request.getSelectedModifierIds())
                    .build();
        }

        cartItemRepository.save(cartItem);
        return getCart(userId);
    }


    @Override
    @Transactional
    public CartResponse updateCartItemQuantity(Long userId, Long cartItemId, Integer newQuantity) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new EntityNotFoundException("Savatcha elementi topilmadi: " + cartItemId));

        if (!item.getUser().getId().equals(userId)) {
            throw new RuntimeException("Ruxsat etilmagan harakat!");
        }

        Product product = item.getProduct();

        if (newQuantity > product.getMaxQuantity()) {
            throw new RuntimeException("Miqdor maksimal ruxsat etilgan " + product.getMaxQuantity() + " dan oshib ketdi.");
        }

        if (newQuantity <= 0) {
            cartItemRepository.delete(item);
        } else {
            item.setQuantity(newQuantity);
            cartItemRepository.save(item);
        }

        return getCart(userId);
    }


    @Override
    @Transactional(readOnly = true)
    public CartResponse getCart(Long userId) {
        List<CartItem> items = cartItemRepository.findAllByUserId(userId);

        BigDecimal totalPrice = items.stream()
                .map(item -> item.getUnitPrice().multiply(new BigDecimal(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP); // Аниқликни белгилаш

        int totalQuantity = items.stream()
                .mapToInt(CartItem::getQuantity)
                .sum();

        String currency = items.isEmpty() ? null : items.get(0).getCurrency();

        List<CartItemResponse> responseItems = items.stream().map(item -> {
            BigDecimal itemTotalPrice = item.getUnitPrice().multiply(new BigDecimal(item.getQuantity()));

            return CartItemResponse.builder()
                    .cartItemId(item.getId())
                    .productId(item.getProduct().getId())
                    .productName(item.getProduct().getName())
                    .imageUrl(item.getProduct().getImage())
                    .quantity(item.getQuantity())
                    .unitPrice(item.getUnitPrice())
                    .itemTotalPrice(itemTotalPrice)
                    .currency(item.getCurrency())
                    .selectedModifiers(item.getSelectedModifiers())
                    .build();
        }).collect(Collectors.toList());

        return CartResponse.builder()
                .userId(userId)
                .items(responseItems)
                .totalItems(totalQuantity)
                .totalPrice(totalPrice)
                .currency(currency)
                .build();
    }


    @Override
    @Transactional
    public void removeProductFromCart(Long userId, Long cartItemId) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new EntityNotFoundException("Savatcha elementi topilmadi: " + cartItemId));

        // Хавфсизлик учун текшириш
        if (!item.getUser().getId().equals(userId)) {
            throw new RuntimeException("Ruxsat etilmagan harakat! Ushbu element sizga tegishli emas.");
        }

        cartItemRepository.delete(item);
    }


    @Override
    @Transactional
    public void clearCart(Long userId) {
        cartItemRepository.deleteAllByUserId(userId);
    }
}