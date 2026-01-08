package org.codewithua.webapplicationmain.controller;

import lombok.RequiredArgsConstructor;
import org.codewithua.webapplicationmain.entity.Product;
import org.codewithua.webapplicationmain.payload.ProductRequest;
import org.codewithua.webapplicationmain.payload.ProductResponse;
import org.codewithua.webapplicationmain.service.impl.CurrencyService;
import org.codewithua.webapplicationmain.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final CurrencyService currencyService;

    // --- ADMIN CRUD (Ўзгаришсиз) ---

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Product> createProduct(@Valid @RequestBody ProductRequest request) {
        Product createdProduct = productService.createProduct(request);
        return new ResponseEntity<>(createdProduct, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        Product updatedProduct = productService.updateProduct(id, request);
        return ResponseEntity.ok(updatedProduct);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    // --- GET ALL PRODUCTS ---

    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAllProducts(
            // 'BASE' сўровини ҳам қабул қилади
            @RequestHeader(name = "X-Country-Code", defaultValue = "UZB") String countryCode
    ) {
        List<Product> products = productService.getAllProducts();

        List<ProductResponse> localizedProducts = products.stream()
                // BASE ҳолатида фильтрламаймиз
                .filter(product -> countryCode.equalsIgnoreCase("BASE") ||
                        product.getAvailableCountries().stream()
                                .anyMatch(c -> c.getCountryCode().equalsIgnoreCase(countryCode)))
                // CurrencyService барча логикани бажаради (локализация ва BASE ҳолатини)
                .map(product -> currencyService.getLocalizedProduct(product, countryCode))
                .collect(Collectors.toList());

        return ResponseEntity.ok(localizedProducts);
    }

    // --- GET PRODUCT BY ID (Тўғриланган) ---

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(
            @PathVariable Long id,
            @RequestHeader(name = "X-Country-Code", defaultValue = "UZB") String countryCode
    ) {
        // 1. Product Entity'сини бир марта юклаш
        Product product = productService.getProductById(id);

        // 2. BASE бўлмаган ҳолат учун мавжудликни текшириш
        if (!countryCode.equalsIgnoreCase("BASE") &&
                product.getAvailableCountries().stream().noneMatch(c -> c.getCountryCode().equalsIgnoreCase(countryCode))) {

            throw new RuntimeException("Mahsulot " + countryCode + " davlatida mavjud emas.");
        }

        // 3. CurrencyService орқали локализация қилиш (BASE ҳолати ҳам шу ерда бошқарилади)
        ProductResponse localizedProduct = currencyService.getLocalizedProduct(product, countryCode);

        return ResponseEntity.ok(localizedProduct);
    }

}