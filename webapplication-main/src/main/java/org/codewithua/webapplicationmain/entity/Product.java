package org.codewithua.webapplicationmain.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Long ID va Avtomatik generatsiya
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private BigDecimal basePrice;

    private String image;
    private String imageAlt;
    private Integer maxQuantity;
    private Boolean inStock;
    private Boolean isNew;

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.EAGER)
    private List<Category> categories;

    // 🟢 Модификаторлар: EAGER Fetching
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "product_modifiers", joinColumns = @JoinColumn(name = "product_id"))
    private List<ProductModifier> modifiers;

    // 🔵 Давлатлар: ManyToMany (EAGER ёки LAZY қолиши мумкин, лекин GET /products учун EAGER маъқул)
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "product_available_countries",
            joinColumns = @JoinColumn(name = "product_id"),
            inverseJoinColumns = @JoinColumn(name = "country_id")
    )
    private List<Country> availableCountries;

    @Column(updatable = false)
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.inStock == null) this.inStock = true;
        if (this.isNew == null) this.isNew = true;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}