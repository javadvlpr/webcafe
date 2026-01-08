package org.codewithua.webapplicationmain.payload;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class SelectedModifier {
    private String modifierId;
    private String label;
    private BigDecimal priceDelta;
}