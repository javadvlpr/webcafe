package org.codewithua.webapplicationmain.service.impl;

import org.codewithua.webapplicationmain.entity.Country;
import org.codewithua.webapplicationmain.entity.Product;
import org.codewithua.webapplicationmain.entity.ProductModifier;
import org.codewithua.webapplicationmain.payload.LocalizedModifierResponse;
import org.codewithua.webapplicationmain.payload.ProductResponse;
import org.codewithua.webapplicationmain.service.CountryService;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CurrencyService {

    private final CountryService countryService;

    private static final BigDecimal USD_TO_UZS_RATE = new BigDecimal("12600.00");
    private static final BigDecimal USD_TO_KZT_RATE = new BigDecimal("450.00");
    private static final BigDecimal USD_TO_GEL_RATE = new BigDecimal("2.70");

    /**
     * Get currency code for a country
     */
    public String getCurrencyForCountry(String countryCode) {
        if (countryCode == null) return "USD";
        
        Country country = countryService.getCountryByCode(countryCode);
        return country.getCurrency();
    }

    public BigDecimal convertBasePrice(BigDecimal basePriceUsd, Country country) {
        String code = country.getCountryCode();
        BigDecimal rate;

        if (code.equals("UZB")) rate = USD_TO_UZS_RATE;
        else if (code.equals("KAZ")) rate = USD_TO_KZT_RATE;
        else if (code.equals("GEO")) rate = USD_TO_GEL_RATE;
        else if (country.getCurrency().equals("USD")) rate = BigDecimal.ONE;
        else throw new EntityNotFoundException("Davlat uchun konvertatsiya kursi topilmadi: " + code);

        return basePriceUsd.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateFinalPrice(BigDecimal convertedPrice, Integer vatPercentage) {
        BigDecimal vatRate = new BigDecimal(vatPercentage)
                .divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);

        BigDecimal finalPrice = convertedPrice.multiply(
                BigDecimal.ONE.add(vatRate)
        );

        return finalPrice.setScale(2, RoundingMode.HALF_UP);
    }


    public ProductResponse getLocalizedProduct(Product product, String countryCode) {

        Country country = countryService.getCountryByCode(countryCode);

        BigDecimal priceInLocalCurrency = convertBasePrice(product.getBasePrice(), country);
        BigDecimal finalPriceWithVat = calculateFinalPrice(priceInLocalCurrency, country.getVat());

        List<LocalizedModifierResponse> localizedModifiers = product.getModifiers().stream()
                .map(modifier -> {
                    BigDecimal finalDeltaPrice = convertBasePrice(modifier.getPriceDelta(), country);

                    return LocalizedModifierResponse.builder()
                            .id(modifier.getId())
                            .label(modifier.getLabel())
                            .description(modifier.getDescription())
                            .priceDelta(modifier.getPriceDelta()) // Base USD price delta
                            .finalPriceDelta(finalDeltaPrice) // Converted price delta (without VAT)
                            .build();
                })
                .collect(Collectors.toList());

        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .image(product.getImage())
                .imageAlt(product.getImageAlt())
                .maxQuantity(product.getMaxQuantity())
                .inStock(product.getInStock())
                .isNew(product.getIsNew())
                .categories(product.getCategories().stream()
                        .map(category -> category.getName().getDisplayName())
                        .collect(Collectors.toList()))

                .finalPrice(finalPriceWithVat)
                .currency(country.getCurrency())
                .countryCode(country.getCountryCode())
                .modifiers(localizedModifiers)
                .basePrice(product.getBasePrice())
                .build();
    }

    /**
     * 🟢 Саватчага қўшиш учун маҳсулотнинг ЯКУНИЙ БАЗА (USD) нархини ҳисоблайди.
     * @param product Product Entity.
     * @param modifierIds Танланган модификатор ID'лари.
     * @return Модификаторлар қўшилган якуний USD нарх.
     */
    public BigDecimal calculateFinalBasePrice(Product product, List<String> modifierIds) {
        BigDecimal finalBasePrice = product.getBasePrice();

        if (modifierIds == null || modifierIds.isEmpty()) {
            return finalBasePrice;
        }

        // Танланган модификаторларнинг USD нархини қўшиш
        for (String modifierId : modifierIds) {
            Optional<ProductModifier> modifier = product.getModifiers().stream()
                    .filter(m -> m.getId().equals(modifierId))
                    .findFirst();

            if (modifier.isPresent()) {
                finalBasePrice = finalBasePrice.add(modifier.get().getPriceDelta());
            } else {
                // Агар нотўғри ID юборилса, хато бериш мумкин
                throw new EntityNotFoundException("Tanlangan modifier topilmadi: " + modifierId);
            }
        }

        return finalBasePrice;
    }
}