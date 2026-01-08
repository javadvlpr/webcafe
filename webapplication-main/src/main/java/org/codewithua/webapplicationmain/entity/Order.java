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
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Пользователь
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Номер заказа (уникальный)
    @Column(unique = true, nullable = false)
    private String orderNumber;

    // Статус заказа
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    // Способ доставки
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FulfillmentType fulfillmentType;

    // Дата и время доставки/самовывоза
    @Column(nullable = false)
    private LocalDateTime fulfillmentDateTime;

    // Адрес доставки (если delivery)
    private String deliveryAddress;
    private String deliveryZone;
    private BigDecimal deliveryFee;

    // Точка самовывоза (если pickup)
    private String pickupLocation;
    private String pickupAddress;

    // Контактная информация
    @Column(nullable = false)
    private String customerName;
    
    @Column(nullable = false)
    private String customerPhone;
    
    private String customerEmail;

    // Финансовая информация
    @Column(nullable = false)
    private BigDecimal subtotal;
    
    @Column(nullable = false)
    private BigDecimal deliveryCharge;
    
    private BigDecimal discount;
    
    private String promocode;
    
    @Column(nullable = false)
    private BigDecimal vatAmount;
    
    @Column(nullable = false)
    private BigDecimal total;

    @Column(nullable = false)
    private String currency;

    // Страна
    @Column(nullable = false)
    private String countryCode;

    // Комментарий к заказу
    @Column(length = 500)
    private String notes;

    // Метод оплаты
    private String paymentMethod;
    private String paymentStatus;

    // Товары в заказе
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items;

    // Временные метки
    @Column(nullable = false)
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    private LocalDateTime completedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = OrderStatus.PENDING;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
        if (this.status == OrderStatus.COMPLETED && this.completedAt == null) {
            this.completedAt = LocalDateTime.now();
        }
    }

    public enum OrderStatus {
        PENDING,      // В ожидании
        CONFIRMED,    // Подтвержден
        PREPARING,    // Готовится
        READY,        // Готов к выдаче/доставке
        IN_DELIVERY,  // В доставке
        COMPLETED,    // Выполнен
        CANCELLED     // Отменен
    }

    public enum FulfillmentType {
        DELIVERY,     // Доставка
        PICKUP        // Самовывоз
    }
}
