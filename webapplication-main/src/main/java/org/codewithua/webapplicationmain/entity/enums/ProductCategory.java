package org.codewithua.webapplicationmain.entity.enums;

public enum ProductCategory {

    // Категорияларнинг String қийматларини UPPERCASE (катта ҳарф) билан ёзамиз
    BIRTHDAY("Birthday"),
    WEDDING("Wedding"),
    ANNIVERSARY("Anniversary"),
    CUSTOM("Custom"); // Maxsus buyurtmalar

    // Эслатма: "All" категорияси фильтрлаш учун ишлатилади ва одатда DB'га сақланмайди.

    private final String displayName;

    ProductCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}