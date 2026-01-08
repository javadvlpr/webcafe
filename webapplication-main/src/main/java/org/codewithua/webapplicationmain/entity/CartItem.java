package org.codewithua.webapplicationmain.entity;

import lombok.*;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "cart_items")
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Фойдаланувчи
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Маҳсулот
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    private Integer quantity;

    // 💡 Саватчага қўшилган пайтдаги якка нарх (Модификаторлар ва VAT қўшилган)
    private BigDecimal unitPrice;

    private String currency;

    private LocalDateTime addedAt;

    // Танланган модификаторлар ID'ларини сақлаймиз
    @ElementCollection
    private List<String> selectedModifiers;

    @PrePersist
    protected void onCreate() {
        this.addedAt = LocalDateTime.now();
    }
}