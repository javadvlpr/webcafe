package org.codewithua.webapplicationmain.repository;

import org.codewithua.webapplicationmain.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

// Product ID turini Long ga o'zgartiramiz
public interface ProductRepository extends JpaRepository<Product, Long> {
}