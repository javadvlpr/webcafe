package org.codewithua.webapplicationmain.service;


import org.codewithua.webapplicationmain.entity.Product;
import org.codewithua.webapplicationmain.payload.ProductRequest;

import java.util.List;

public interface ProductService {
    Product createProduct(ProductRequest request);
    List<Product> getAllProducts();
    Product getProductById(Long id);
    Product updateProduct(Long id, ProductRequest request);
    void deleteProduct(Long id);
}