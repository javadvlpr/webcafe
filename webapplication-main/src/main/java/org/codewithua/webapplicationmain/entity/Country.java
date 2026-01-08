package org.codewithua.webapplicationmain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity(name = "country")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class Country {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;

    @Column(unique = true)
    private String countryCode; // UK, UZ
    private String currency;
    private Integer vat;
}