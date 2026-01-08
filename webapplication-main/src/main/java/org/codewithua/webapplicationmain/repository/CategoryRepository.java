package org.codewithua.webapplicationmain.repository;

import org.codewithua.webapplicationmain.entity.Category;
import org.codewithua.webapplicationmain.entity.enums.ProductCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findAllByNameIn(List<ProductCategory> names);
}
