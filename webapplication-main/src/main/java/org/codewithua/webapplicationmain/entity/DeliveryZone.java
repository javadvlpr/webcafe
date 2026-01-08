package org.codewithua.webapplicationmain.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "delivery_zones")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class DeliveryZone {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    private String countryCode;
    private String zoneCode;
    private Double fee;
    private Double minOrderAmount;
    private String estimatedTime;
    
    @ElementCollection
    @CollectionTable(name = "delivery_zone_cities", joinColumns = @JoinColumn(name = "zone_id"))
    @Column(name = "city")
    private List<String> cities = new ArrayList<>();
    
    private boolean active = true;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
