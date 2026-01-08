package org.codewithua.webapplicationmain.payload;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.List;
import jakarta.validation.constraints.*;
import org.codewithua.webapplicationmain.entity.ProductModifier;
import org.codewithua.webapplicationmain.entity.enums.ProductCategory;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequest {

    // ID avtomatik generatsiya bo'lgani uchun, DTO'dan olib tashladik

    @NotBlank(message = "Mahsulot nomi bo'sh bo'lishi mumkin emas")
    private String name;

    private String description;

    @NotNull(message = "Asosiy narx kiritilishi shart")
    @Min(value = 0, message = "Narx manfiy bo'lishi mumkin emas")
    private BigDecimal basePrice;

    private String image;
    private String imageAlt;
    private Integer maxQuantity;

    @NotNull(message = "Sklad holati ko'rsatilishi shart")
    private Boolean inStock;

    private List<ProductCategory> categories;
    private Boolean isNew;
    private List<ProductModifier> modifiers;

    @NotEmpty(message = "Mahsulot kamida bitta davlatda mavjud bo'lishi kerak")
    private List<String> availableCountryCodes;
}