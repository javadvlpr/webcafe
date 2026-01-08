package org.codewithua.webapplicationmain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.codewithua.webapplicationmain.entity.enums.ProductCategory;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    private ProductCategory name;
}
