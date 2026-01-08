package org.codewithua.webapplicationmain.payload;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class ProductResponse {

    // Асосий идентификаторлар
    private Long id;
    private String name;
    private String description;

    // Нарх локализацияси
    private BigDecimal finalPrice; // VAT қўшилган якуний нарх
    private String currency;       // Танланган давлат валютаси (UZS, KZT, USD)

    // Асосий маълумотлар
    private String image;
    private String imageAlt;
    private Integer maxQuantity;
    private Boolean inStock;
    private Boolean isNew;
    private List<String> categories; // Changed to List<String> for frontend compatibility
    private List<LocalizedModifierResponse> modifiers;

    // Қўшимча: Маҳсулотнинг асл нархи ва давлат маълумоти
    private BigDecimal basePrice; // Аслий нархи (USD)
    private String countryCode;   // Қайси давлат учун нарх ҳисоблангани

    // Эслатма: availableCountries Entity'ни қайтармаймиз, чунки бу мураккабликни оширади.
}