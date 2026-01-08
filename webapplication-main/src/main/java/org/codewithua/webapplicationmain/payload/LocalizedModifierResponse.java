package org.codewithua.webapplicationmain.payload;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class LocalizedModifierResponse {
    private String id;
    private String label;
    private String description;

    // Base USD price delta
    private BigDecimal priceDelta;
    
    // VATсиз, конвертация қилинган нарх
    private BigDecimal finalPriceDelta;
}