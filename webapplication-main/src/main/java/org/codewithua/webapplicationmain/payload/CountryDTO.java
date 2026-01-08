package org.codewithua.webapplicationmain.payload;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CountryDTO {
    private Long id;
    @NotBlank(message = "Name is required")
    private String name;
    @NotBlank(message = "Country code is required")
    private String countryCode;
    private String currency;
    @NotNull(message = "VAT is required")
    @PositiveOrZero(message = "VAT must be positive or zero")
    private Integer vat;
}
