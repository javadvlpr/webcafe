package org.codewithua.webapplicationmain.entity;

import lombok.*;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Заказ
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    // Продукт
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    // Название продукта (на момент заказа)
    @Column(nullable = false)
    private String productName;

    // Изображение
    private String productImage;

    // Количество
    @Column(nullable = false)
    private Integer quantity;

    // Цена за единицу (на момент заказа)
    @Column(nullable = false)
    private BigDecimal unitPrice;

    // Общая цена за товар
    @Column(nullable = false)
    private BigDecimal totalPrice;

    // Выбранные модификаторы
    @ElementCollection
    private List<String> selectedModifiers;

    // Валюта
    @Column(nullable = false)
    private String currency;
}
