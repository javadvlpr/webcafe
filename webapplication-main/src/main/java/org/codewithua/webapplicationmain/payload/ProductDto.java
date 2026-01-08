package org.codewithua.webapplicationmain.payload;

import lombok.Data;
import org.codewithua.webapplicationmain.entity.Country;

import java.util.List;

@Data
public class ProductDto {
    private List<Country> availableCountries;
}
