package org.codewithua.webapplicationmain.payload;

import lombok.Data;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

@Data
public class AddToCartRequest {

    @NotNull(message = "Mahsulot IDsi majburiy")
    private Long productId;

    // Quantity 0 dan katta bo'lishi kerak, update PUT metodida qilinadi
    @Min(value = 1, message = "Miqdor 1 dan kam bo'lishi mumkin emas")
    private Integer quantity;

    @NotBlank(message = "Davlat kodi majburiy")
    private String countryCode;

    // Танланган модификаторлар ID'лари
    private List<String> selectedModifierIds;
}