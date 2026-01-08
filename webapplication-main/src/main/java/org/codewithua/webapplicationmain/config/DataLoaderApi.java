package org.codewithua.webapplicationmain.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.codewithua.webapplicationmain.entity.*;
import org.codewithua.webapplicationmain.entity.enums.ProductCategory;
import org.codewithua.webapplicationmain.entity.enums.UserRole;
import org.codewithua.webapplicationmain.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataLoaderApi implements CommandLineRunner {
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final CountryRepository countryRepository;
    private final DeliveryZoneRepository deliveryZoneRepository;
    private final PickupLocationRepository pickupLocationRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Value("${app.admin.username}")
    private String adminUsername;

    @Value("${spring.jpa.hibernate.ddl-auto}")
    private String modeType;


    @Override
    @Transactional
    public void run(String... args) {
        if (Objects.equals("create", modeType)) {
            addAdmin();
            List<Country> countryList = addCountry();
            List<Category> categoryList = addCategories();
            addLocs();
            addProducts(countryList, categoryList);
        }
    }

    private void addAdmin() {
        userRepository.save(
                User.builder()
                        .name("Admin")
                        .email(adminUsername)
                        .password(passwordEncoder.encode(adminPassword))
                        .role(UserRole.ADMIN)
                        .isActive(true)
                        .build()
        );
    }

    private List<Country> addCountry() {
        List<Country> countryList = new ArrayList<>();

        countryList.add(countryRepository.save(
                Country.builder()
                        .name("Uzbekistan")
                        .countryCode("UZB")
                        .currency("UZS")
                        .vat(15)
                        .build()
        ));
        countryList.add(countryRepository.save(
                Country.builder()
                        .name("Kazakhstan")
                        .countryCode("KAZ")
                        .currency("KZT ₸")
                        .vat(20)
                        .build()
        ));
        countryList.add(countryRepository.save(
                Country.builder()
                        .name("Georgia")
                        .countryCode("GEO")
                        .currency("GEL ₾")
                        .vat(12)
                        .build()
        ));

        return countryList;
    }

    private void addDeliveryZoneUZB() {
        deliveryZoneRepository.save(
                DeliveryZone.builder()
                        .name("Tashkent Central")
                        .countryCode("UZB")
                        .zoneCode("UZB-TASH-C")
                        .fee(2.5)
                        .minOrderAmount(10.0)
                        .estimatedTime("30-45 min")
                        .cities(List.of("Yunusabad", "Chilanzar"))
                        .active(true)
                        .build()
        );
        deliveryZoneRepository.save(
                DeliveryZone.builder()
                        .name("Tashkent North")
                        .countryCode("UZB")
                        .zoneCode("UZB-TASH-N")
                        .fee(3.0)
                        .minOrderAmount(12.0)
                        .estimatedTime("40-60 min")
                        .cities(List.of("Sergeli", "Bektemir"))
                        .active(true)
                        .build()
        );
        deliveryZoneRepository.save(
                DeliveryZone.builder()
                        .name("Tashkent Suburbs")
                        .countryCode("UZB")
                        .zoneCode("UZB-TASH-S")
                        .fee(3.5)
                        .minOrderAmount(15.0)
                        .estimatedTime("50-70 min")
                        .cities(List.of("Parkent", "Zangiota"))
                        .active(true)
                        .build()
        );
        deliveryZoneRepository.save(
                DeliveryZone.builder()
                        .name("Samarkand Central")
                        .countryCode("UZB")
                        .zoneCode("UZB-SAM-C")
                        .fee(2.0)
                        .minOrderAmount(10.0)
                        .estimatedTime("25-40 min")
                        .cities(List.of("City Center"))
                        .active(true)
                        .build()
        );
        deliveryZoneRepository.save(
                DeliveryZone.builder()
                        .name("Samarkand Outskirts")
                        .countryCode("UZB")
                        .zoneCode("UZB-SAM-O")
                        .fee(2.5)
                        .minOrderAmount(12.0)
                        .estimatedTime("35-50 min")
                        .cities(List.of("Suburbs"))
                        .active(true)
                        .build()
        );
        deliveryZoneRepository.save(
                DeliveryZone.builder()
                        .name("Bukhara Central")
                        .countryCode("UZB")
                        .zoneCode("UZB-BUK-C")
                        .fee(2.0)
                        .minOrderAmount(10.0)
                        .estimatedTime("25-40 min")
                        .cities(List.of("Historic Center"))
                        .active(true)
                        .build()
        );
        deliveryZoneRepository.save(
                DeliveryZone.builder()
                        .name("Bukhara Outskirts")
                        .countryCode("UZB")
                        .zoneCode("UZB-BUK-O")
                        .fee(2.5)
                        .minOrderAmount(12.0)
                        .estimatedTime("35-50 min")
                        .cities(List.of("Suburbs"))
                        .active(true)
                        .build()
        );
    }

    private void addDeliveryZoneKAZ() {
        deliveryZoneRepository.save(
                DeliveryZone.builder()
                        .name("Almaty Central")
                        .countryCode("KAZ")
                        .zoneCode("KAZ-ALM-C")
                        .fee(2.5)
                        .minOrderAmount(10.0)
                        .estimatedTime("30-45 min")
                        .cities(List.of("Medeu", "Bostandyk"))
                        .active(true)
                        .build()
        );
        deliveryZoneRepository.save(
                DeliveryZone.builder()
                        .name("Almaty East")
                        .countryCode("KAZ")
                        .zoneCode("KAZ-ALM-E")
                        .fee(3.0)
                        .minOrderAmount(12.0)
                        .estimatedTime("40-60 min")
                        .cities(List.of("Nauryzbay", "Turksib"))
                        .active(true)
                        .build()
        );
        deliveryZoneRepository.save(
                DeliveryZone.builder()
                        .name("Almaty Suburbs")
                        .countryCode("KAZ")
                        .zoneCode("KAZ-ALM-S")
                        .fee(3.0)
                        .minOrderAmount(15.0)
                        .estimatedTime("50-70 min")
                        .cities(List.of("Kaskelen", "Talgar"))
                        .active(true)
                        .build()
        );
        deliveryZoneRepository.save(
                DeliveryZone.builder()
                        .name("Astana Central")
                        .countryCode("KAZ")
                        .zoneCode("KAZ-AST-C")
                        .fee(2.5)
                        .minOrderAmount(10.0)
                        .estimatedTime("30-45 min")
                        .cities(List.of("Esil", "Saryarka"))
                        .active(true)
                        .build()
        );
        deliveryZoneRepository.save(
                DeliveryZone.builder()
                        .name("Astana Outskirts")
                        .countryCode("KAZ")
                        .zoneCode("KAZ-AST-O")
                        .fee(3.0)
                        .minOrderAmount(12.0)
                        .estimatedTime("40-60 min")
                        .cities(List.of("Baikonyr", "Almat"))
                        .active(true)
                        .build()
        );
        deliveryZoneRepository.save(
                DeliveryZone.builder()
                        .name("Shymkent Central")
                        .countryCode("KAZ")
                        .zoneCode("KAZ-SHY-C")
                        .fee(2.0)
                        .minOrderAmount(10.0)
                        .estimatedTime("25-40 min")
                        .cities(List.of("City Center"))
                        .active(true)
                        .build()
        );
        deliveryZoneRepository.save(
                DeliveryZone.builder()
                        .name("Shymkent Suburbs")
                        .countryCode("KAZ")
                        .zoneCode("KAZ-SHY-S")
                        .fee(2.5)
                        .minOrderAmount(12.0)
                        .estimatedTime("35-50 min")
                        .cities(List.of("Suburbs"))
                        .active(true)
                        .build()
        );
    }

    private void addDeliveryZoneGEO() {
        deliveryZoneRepository.save(
                DeliveryZone.builder()
                        .name("Tbilisi Central")
                        .countryCode("GEO")
                        .zoneCode("GEO-TBS-C")
                        .fee(2.5)
                        .minOrderAmount(10.0)
                        .estimatedTime("30-45 min")
                        .cities(List.of("Vake", "Saburtalo"))
                        .active(true)
                        .build()
        );
        deliveryZoneRepository.save(
                DeliveryZone.builder()
                        .name("Tbilisi East")
                        .countryCode("GEO")
                        .zoneCode("GEO-TBS-E")
                        .fee(3.0)
                        .minOrderAmount(12.0)
                        .estimatedTime("40-60 min")
                        .cities(List.of("Isani", "Samgori"))
                        .active(true)
                        .build()
        );
        deliveryZoneRepository.save(
                DeliveryZone.builder()
                        .name("Tbilisi Suburbs")
                        .countryCode("GEO")
                        .zoneCode("GEO-TBS-S")
                        .fee(3.5)
                        .minOrderAmount(15.0)
                        .estimatedTime("50-70 min")
                        .cities(List.of("Dighomi", "Lilo"))
                        .active(true)
                        .build()
        );
        deliveryZoneRepository.save(
                DeliveryZone.builder()
                        .name("Batumi Central")
                        .countryCode("GEO")
                        .zoneCode("GEO-BAT-C")
                        .fee(2.5)
                        .minOrderAmount(10.0)
                        .estimatedTime("25-40 min")
                        .cities(List.of("City Center"))
                        .active(true)
                        .build()
        );
        deliveryZoneRepository.save(
                DeliveryZone.builder()
                        .name("Batumi Suburbs")
                        .countryCode("GEO")
                        .zoneCode("GEO-BAT-S")
                        .fee(3.0)
                        .minOrderAmount(12.0)
                        .estimatedTime("35-50 min")
                        .cities(List.of("Khelvachauri", "Makhinjauri"))
                        .active(true)
                        .build()
        );
        deliveryZoneRepository.save(
                DeliveryZone.builder()
                        .name("Kutaisi Central")
                        .countryCode("GEO")
                        .zoneCode("GEO-KUT-C")
                        .fee(2.0)
                        .minOrderAmount(10.0)
                        .estimatedTime("25-40 min")
                        .cities(List.of("City Center"))
                        .active(true)
                        .build()
        );
        deliveryZoneRepository.save(
                DeliveryZone.builder()
                        .name("Kutaisi Outskirts")
                        .countryCode("GEO")
                        .zoneCode("GEO-KUT-O")
                        .fee(2.5)
                        .minOrderAmount(12.0)
                        .estimatedTime("35-50 min")
                        .cities(List.of("Suburbs"))
                        .active(true)
                        .build()
        );
    }

    private void addPickUpUZB() {
        pickupLocationRepository.save(
                PickupLocation.builder()
                        .name("Cherry Cake Tashkent Central")
                        .address("12 Amir Temur Street")
                        .city("Tashkent")
                        .phone("+998 71 200 1234")
                        .countryCode("UZB")
                        .venueCode("UZB-TASH-01")
                        .active(true)
                        .build()
        );
        pickupLocationRepository.save(
                PickupLocation.builder()
                        .name("Cherry Cake Tashkent City Mall")
                        .address("45 Shakhrisabz Street, City Mall")
                        .city("Tashkent")
                        .phone("+998 71 200 5678")
                        .countryCode("UZB")
                        .venueCode("UZB-TASH-02")
                        .active(true)
                        .build()
        );
        pickupLocationRepository.save(
                PickupLocation.builder()
                        .name("Cherry Cake Samarkand Registan")
                        .address("3 Registan Square")
                        .city("Samarkand")
                        .phone("+998 66 233 4567")
                        .countryCode("UZB")
                        .venueCode("UZB-SAM-01")
                        .active(true)
                        .build()
        );
        pickupLocationRepository.save(
                PickupLocation.builder()
                        .name("Cherry Cake Bukhara Historic")
                        .address("7 Poi Kalyan Complex")
                        .city("Bukhara")
                        .phone("+998 65 224 7890")
                        .countryCode("UZB")
                        .venueCode("UZB-BUK-01")
                        .active(true)
                        .build()
        );
    }

    private void addPickUpKAZ() {
        pickupLocationRepository.save(
                PickupLocation.builder()
                        .name("Cherry Cake Almaty Tower")
                        .address("88 Al-Farabi Avenue, Tower Business Center")
                        .city("Almaty")
                        .phone("+7 727 350 1234")
                        .countryCode("KAZ")
                        .venueCode("KAZ-ALM-01")
                        .active(true)
                        .build()
        );
        pickupLocationRepository.save(
                PickupLocation.builder()
                        .name("Cherry Cake Almaty Mega Center")
                        .address("247 Rozybakiev Street, Mega Center Almaty")
                        .city("Almaty")
                        .phone("+7 727 350 5678")
                        .countryCode("KAZ")
                        .venueCode("KAZ-ALM-02")
                        .active(true)
                        .build()
        );
        pickupLocationRepository.save(
                PickupLocation.builder()
                        .name("Cherry Cake Astana Capital")
                        .address("10 Kabanbay Batyr Avenue")
                        .city("Astana")
                        .phone("+7 7172 70 4567")
                        .countryCode("KAZ")
                        .venueCode("KAZ-AST-01")
                        .active(true)
                        .build()
        );
        pickupLocationRepository.save(
                PickupLocation.builder()
                        .name("Cherry Cake Shymkent Plaza")
                        .address("34 Tauke Khan Avenue, Plaza Shopping Center")
                        .city("Shymkent")
                        .phone("+7 7252 53 7890")
                        .countryCode("KAZ")
                        .venueCode("KAZ-SHY-01")
                        .active(true)
                        .build()
        );
    }

    private void addPickUpGEO() {
        pickupLocationRepository.save(
                PickupLocation.builder()
                        .name("Cherry Cake Tbilisi Old Town")
                        .address("15 Rustaveli Avenue, Old Tbilisi")
                        .city("Tbilisi")
                        .phone("+995 32 291 1234")
                        .countryCode("GEO")
                        .venueCode("GEO-TBS-01")
                        .active(true)
                        .build()
        );
        pickupLocationRepository.save(
                PickupLocation.builder()
                        .name("Cherry Cake Tbilisi Saburtalo")
                        .address("42 Vazha-Pshavela Avenue, Saburtalo District")
                        .city("Tbilisi")
                        .phone("+995 32 291 5678")
                        .countryCode("GEO")
                        .venueCode("GEO-TBS-02")
                        .active(true)
                        .build()
        );
        pickupLocationRepository.save(
                PickupLocation.builder()
                        .name("Cherry Cake Batumi Seaside")
                        .address("28 Ninoshvili Street, Batumi Boulevard")
                        .city("Batumi")
                        .phone("+995 422 27 4567")
                        .countryCode("GEO")
                        .venueCode("GEO-BAT-01")
                        .active(true)
                        .build()
        );
        pickupLocationRepository.save(
                PickupLocation.builder()
                        .name("Cherry Cake Kutaisi Center")
                        .address("18 Rustaveli Street, City Center")
                        .city("Kutaisi")
                        .phone("+995 431 24 7890")
                        .countryCode("GEO")
                        .venueCode("GEO-KUT-01")
                        .active(true)
                        .build()
        );
    }

    private List<Category> addCategories() {
        return categoryRepository.saveAll(
                List.of(
                        Category.builder()
                                .name(ProductCategory.BIRTHDAY)
                                .build(),
                        Category.builder()
                                .name(ProductCategory.WEDDING)
                                .build(),
                        Category.builder()
                                .name(ProductCategory.ANNIVERSARY)
                                .build(),
                        Category.builder()
                                .name(ProductCategory.CUSTOM)
                                .build()
                )
        );
    }

    private void addLocs() {
        addDeliveryZoneUZB();
        addDeliveryZoneKAZ();
        addDeliveryZoneGEO();
        addPickUpUZB();
        addPickUpKAZ();
        addPickUpGEO();
    }

    private void addProducts(List<Country> countryList, List<Category> categoryList) {
        // Use categories from parameter
        Category birthdayCategory = categoryList.stream()
                .filter(c -> c.getName() == ProductCategory.BIRTHDAY)
                .findFirst().orElse(null);
        Category weddingCategory = categoryList.stream()
                .filter(c -> c.getName() == ProductCategory.WEDDING)
                .findFirst().orElse(null);
        Category anniversaryCategory = categoryList.stream()
                .filter(c -> c.getName() == ProductCategory.ANNIVERSARY)
                .findFirst().orElse(null);
        Category customCategory = categoryList.stream()
                .filter(c -> c.getName() == ProductCategory.CUSTOM)
                .findFirst().orElse(null);

        // Use countries from parameter
        Country uzbekistan = countryList.stream().filter(c -> "UZB".equals(c.getCountryCode())).findFirst().orElse(null);
        Country kazakhstan = countryList.stream().filter(c -> "KAZ".equals(c.getCountryCode())).findFirst().orElse(null);
        Country georgia = countryList.stream().filter(c -> "GEO".equals(c.getCountryCode())).findFirst().orElse(null);

        // === HOME PRODUCTS - Region-specific (12 per country: 3 per category) ===
        
        // UZBEKISTAN (12 products)
        // Birthday (3)
        productRepository.save(Product.builder().name("Uzbek Honey & Walnut Cake")
                .description("Traditional honey-soaked layers with crushed walnuts and sour cream.")
                .basePrice(BigDecimal.valueOf(35.00)).image("https://i.pinimg.com/474x/ab/dd/87/abdd8783d2c7a40f1046b985e886f0b3.jpg")
                .imageAlt("Honey walnut cake with traditional decoration.").categories(List.of(birthdayCategory))
                .availableCountries(List.of(uzbekistan))
                .modifiers(List.of(ProductModifier.builder().id("extra-honey").label("Mountain Honey Drizzle")
                        .description("Premium Uzbek mountain honey.").priceDelta(BigDecimal.valueOf(2.5)).build(),
                        ProductModifier.builder().id("dried-fruits").label("Dried Fruit Mix")
                                .description("Apricots, raisins, and dates.").priceDelta(BigDecimal.valueOf(3.0)).build()))
                .isNew(true).maxQuantity(5).inStock(true).build());

        productRepository.save(Product.builder().name("Classic Tiramisu")
                .description("Italian-style coffee-soaked layers with mascarpone.")
                .basePrice(BigDecimal.valueOf(40.00)).image("https://i.etsystatic.com/41529586/r/il/e0c7e5/6789478454/il_800x800.6789478454_73pi.jpg")
                .imageAlt("Tiramisu cake.").categories(List.of(birthdayCategory))
                .availableCountries(List.of(uzbekistan))
                .modifiers(List.of(ProductModifier.builder().id("extra-espresso").label("Extra Espresso")
                        .description("Stronger coffee flavor.").priceDelta(BigDecimal.valueOf(2.0)).build(),
                        ProductModifier.builder().id("cocoa-dusting").label("Cocoa Dusting")
                                .description("Premium cocoa powder.").priceDelta(BigDecimal.valueOf(1.5)).build()))
                .isNew(false).maxQuantity(5).inStock(true).build());

        productRepository.save(Product.builder().name("Strawberry Cheesecake")
                .description("Creamy cheesecake with fresh strawberry topping.")
                .basePrice(BigDecimal.valueOf(32.00)).image("https://i.pinimg.com/736x/22/53/b0/2253b0991edc0b05fa1a276388fa5f02.jpg")
                .imageAlt("Strawberry cheesecake.").categories(List.of(birthdayCategory))
                .availableCountries(List.of(uzbekistan))
                .modifiers(List.of(ProductModifier.builder().id("strawberry-compote").label("Strawberry Compote")
                        .description("Sweet strawberry sauce.").priceDelta(BigDecimal.valueOf(3.0)).build(),
                        ProductModifier.builder().id("graham-crust").label("Graham Cracker Crust")
                                .description("Extra thick crust.").priceDelta(BigDecimal.valueOf(2.0)).build()))
                .isNew(false).maxQuantity(5).inStock(true).build());

        // Wedding (3)
        productRepository.save(Product.builder().name("Black Forest Classic")
                .description("Rich chocolate sponge with cherry filling and whipped cream.")
                .basePrice(BigDecimal.valueOf(45.00)).image("https://avatars.dzeninfra.ru/get-zen_doc/271828/pub_6895bcdfeb96fd5174986f22_6895ca44285c7b766b4c546c/scale_1200")
                .imageAlt("Black Forest cake with cherries.").categories(List.of(weddingCategory))
                .availableCountries(List.of(uzbekistan))
                .modifiers(List.of(ProductModifier.builder().id("extra-cherries").label("Extra Cherry Compote")
                        .description("Additional cherry filling layer.").priceDelta(BigDecimal.valueOf(3.0)).build(),
                        ProductModifier.builder().id("kirsch-soak").label("Kirsch Liqueur Soak")
                                .description("Traditional cherry liqueur infusion.").priceDelta(BigDecimal.valueOf(3.5)).build()))
                .isNew(false).maxQuantity(5).inStock(true).build());

        productRepository.save(Product.builder().name("Red Velvet Classic")
                .description("Red cocoa sponge with cream cheese frosting.")
                .basePrice(BigDecimal.valueOf(28.00)).image("https://www.infobae.com/resizer/v2/52E6H6YM2NHAHHAR6S7SL47SEM.jpg?auth=297e571a58ee99c362d9f16fab0b2dafa6ffba5a019ccd898a7c4741312ce74f&smart=true&width=1200&height=630&quality=85")
                .imageAlt("Red velvet cake.").categories(List.of(weddingCategory))
                .availableCountries(List.of(uzbekistan))
                .modifiers(List.of(ProductModifier.builder().id("cream-cheese-extra").label("Extra Cream Cheese")
                        .description("Additional frosting.").priceDelta(BigDecimal.valueOf(3.0)).build(),
                        ProductModifier.builder().id("red-velvet-crumb").label("Red Velvet Crumbs")
                                .description("Cake crumb topping.").priceDelta(BigDecimal.valueOf(2.0)).build()))
                .isNew(true).maxQuantity(6).inStock(true).build());

        productRepository.save(Product.builder().name("Chocolate Truffle")
                .description("Rich chocolate layers with truffle ganache.")
                .basePrice(BigDecimal.valueOf(40.00)).image("https://ir.ozone.ru/s3/multimedia-d/w1200/6594222829.jpg")
                .imageAlt("Chocolate truffle cake.").categories(List.of(weddingCategory))
                .availableCountries(List.of(uzbekistan))
                .modifiers(List.of(ProductModifier.builder().id("gold-flakes").label("Gold Flakes")
                        .description("Edible gold decoration.").priceDelta(BigDecimal.valueOf(5.0)).build(),
                        ProductModifier.builder().id("truffle-pieces").label("Truffle Pieces")
                                .description("Chocolate truffle chunks.").priceDelta(BigDecimal.valueOf(4.0)).build()))
                .isNew(false).maxQuantity(4).inStock(true).build());

        // Anniversary (3)
        productRepository.save(Product.builder().name("Lemon Tart")
                .description("Tangy lemon curd on buttery tart base.")
                .basePrice(BigDecimal.valueOf(28.00)).image("https://i.pinimg.com/originals/75/b9/f6/75b9f67ef06e7caa3b936a5301011838.jpg")
                .imageAlt("Lemon tart.").categories(List.of(anniversaryCategory))
                .availableCountries(List.of(uzbekistan))
                .modifiers(List.of(ProductModifier.builder().id("lemon-zest").label("Lemon Zest")
                        .description("Fresh lemon zest.").priceDelta(BigDecimal.valueOf(1.5)).build(),
                        ProductModifier.builder().id("meringue-top").label("Meringue Topping")
                                .description("Toasted meringue.").priceDelta(BigDecimal.valueOf(3.0)).build()))
                .isNew(false).maxQuantity(6).inStock(true).build());

        productRepository.save(Product.builder().name("Pistachio Rose Cake")
                .description("Middle Eastern-inspired pistachio sponge with rose water.")
                .basePrice(BigDecimal.valueOf(25.00)).image("https://i.pinimg.com/originals/5e/08/cc/5e08ccfcb1f4a034ddb287a53e1e47e0.jpg")
                .imageAlt("Pistachio rose cake.").categories(List.of(anniversaryCategory))
                .availableCountries(List.of(uzbekistan))
                .modifiers(List.of(ProductModifier.builder().id("pistachio-crumbs").label("Pistachio Crumbs")
                        .description("Roasted pistachio topping.").priceDelta(BigDecimal.valueOf(3.0)).build(),
                        ProductModifier.builder().id("rose-petals").label("Rose Petals")
                                .description("Edible rose petals.").priceDelta(BigDecimal.valueOf(2.5)).build()))
                .isNew(true).maxQuantity(4).inStock(true).build());

  

        // Custom (3)
        productRepository.save(Product.builder().name("Oreo Cheesecake Fusion")
                .description("Creamy cheesecake with Oreo cookie crust and topping.")
                .basePrice(BigDecimal.valueOf(35.00)).image("https://i.pinimg.com/736x/ab/6f/10/ab6f10bccfd77314d5ec3f1414c27031.jpg")
                .imageAlt("Oreo cheesecake.").categories(List.of(customCategory))
                .availableCountries(List.of(uzbekistan))
                .modifiers(List.of(ProductModifier.builder().id("extra-oreos").label("Extra Oreo Layer")
                        .description("Double Oreo topping.").priceDelta(BigDecimal.valueOf(3.0)).build(),
                        ProductModifier.builder().id("white-chocolate").label("White Chocolate Drizzle")
                                .description("White chocolate sauce.").priceDelta(BigDecimal.valueOf(2.5)).build()))
                .isNew(false).maxQuantity(6).inStock(true).build());

        productRepository.save(Product.builder().name("Brownie Bliss Cake")
                .description("Fudgy brownie layers with chocolate buttercream.")
                .basePrice(BigDecimal.valueOf(28.00)).image("https://i.pinimg.com/736x/a0/ce/c3/a0cec325248c66c583c6d5c150fa2839.jpg")
                .imageAlt("Brownie cake.").categories(List.of(customCategory))
                .availableCountries(List.of(uzbekistan))
                .modifiers(List.of(ProductModifier.builder().id("chocolate-chips").label("Chocolate Chips")
                        .description("Extra chocolate chips.").priceDelta(BigDecimal.valueOf(2.0)).build(),
                        ProductModifier.builder().id("caramel-swirl").label("Caramel Swirl")
                                .description("Caramel throughout.").priceDelta(BigDecimal.valueOf(2.5)).build()))
                .isNew(false).maxQuantity(6).inStock(true).build());

        productRepository.save(Product.builder().name("Peanut Butter Bliss")
                .description("Peanut butter layers with chocolate ganache.")
                .basePrice(BigDecimal.valueOf(35.00)).image("https://i.pinimg.com/originals/11/b6/b3/11b6b33c316a6345c262fd7a243110aa.jpg")
                .imageAlt("Peanut butter cake.").categories(List.of(customCategory))
                .availableCountries(List.of(uzbekistan))
                .modifiers(List.of(ProductModifier.builder().id("peanut-butter-cups").label("Peanut Butter Cups")
                        .description("Reese's style topping.").priceDelta(BigDecimal.valueOf(3.0)).build(),
                        ProductModifier.builder().id("chocolate-drizzle").label("Chocolate Drizzle")
                                .description("Dark chocolate sauce.").priceDelta(BigDecimal.valueOf(2.0)).build()))
                .isNew(false).maxQuantity(5).inStock(true).build());

        // KAZAKHSTAN (12 products)
        // Birthday (3)
        productRepository.save(Product.builder().name("Hazelnut Praline Royale")
                .description("Hazelnut layers with praline cream and chocolate ganache.")
                .basePrice(BigDecimal.valueOf(28.00)).image("https://i.pinimg.com/originals/fd/2d/93/fd2d9325b88e335121cd5309e9235f21.jpg")
                .imageAlt("Hazelnut praline cake.").categories(List.of(birthdayCategory))
                .availableCountries(List.of(kazakhstan))
                .modifiers(List.of(ProductModifier.builder().id("hazelnut-pieces").label("Roasted Hazelnut Pieces")
                        .description("Whole roasted hazelnuts.").priceDelta(BigDecimal.valueOf(3.0)).build(),
                        ProductModifier.builder().id("praline-crunch").label("Praline Crunch")
                                .description("Caramelized praline topping.").priceDelta(BigDecimal.valueOf(2.5)).build()))
                .isNew(true).maxQuantity(5).inStock(true).build());

        productRepository.save(Product.builder().name("Cookies & Cream Delight")
                .description("Vanilla layers with crushed Oreo cookies and cream.")
                .basePrice(BigDecimal.valueOf(40.00)).image("https://i.pinimg.com/736x/ab/6f/10/ab6f10bccfd77314d5ec3f1414c27031.jpg")
                .imageAlt("Cookies and cream cake.").categories(List.of(birthdayCategory))
                .availableCountries(List.of(kazakhstan))
                .modifiers(List.of(ProductModifier.builder().id("oreo-pieces").label("Extra Oreo Pieces")
                        .description("Crushed Oreo topping.").priceDelta(BigDecimal.valueOf(2.0)).build(),
                        ProductModifier.builder().id("vanilla-cream").label("Vanilla Cream")
                                .description("Additional cream layer.").priceDelta(BigDecimal.valueOf(2.5)).build()))
                .isNew(false).maxQuantity(6).inStock(true).build());

        productRepository.save(Product.builder().name("Maple Pecan Perfection")
                .description("Buttery pecan layers with maple cream frosting.")
                .basePrice(BigDecimal.valueOf(30.00)).image("https://i.pinimg.com/736x/28/8f/b4/288fb42d21444e14358dfc63470853ac.jpg")
                .imageAlt("Maple pecan cake.").categories(List.of(birthdayCategory))
                .availableCountries(List.of(kazakhstan))
                .modifiers(List.of(ProductModifier.builder().id("pecan-pieces").label("Extra Pecans")
                        .description("Candied pecan topping.").priceDelta(BigDecimal.valueOf(3.0)).build(),
                        ProductModifier.builder().id("maple-glaze").label("Maple Glaze")
                                .description("Pure maple syrup glaze.").priceDelta(BigDecimal.valueOf(2.0)).build()))
                .isNew(false).maxQuantity(5).inStock(true).build());

        // Wedding (3)
        productRepository.save(Product.builder().name("Kazakh Napoleon Cake")
                .description("Crispy puff pastry layers with custard cream and honey.")
                .basePrice(BigDecimal.valueOf(32.00)).image("https://i.ytimg.com/vi/zV0EfWb-7Yo/maxresdefault.jp")
                .imageAlt("Napoleon cake with many layers.").categories(List.of(weddingCategory))
                .availableCountries(List.of(kazakhstan))
                .modifiers(List.of(ProductModifier.builder().id("condensed-milk").label("Condensed Milk Topping")
                        .description("Traditional sweetened condensed milk.").priceDelta(BigDecimal.valueOf(2.0)).build(),
                        ProductModifier.builder().id("pistachios-kaz").label("Crushed Pistachios")
                                .description("Premium pistachios from local markets.").priceDelta(BigDecimal.valueOf(3.0)).build()))
                .isNew(true).maxQuantity(5).inStock(true).build());

        productRepository.save(Product.builder().name("Vanilla Berry Medley")
                .description("Light vanilla layers with mixed berry compote.")
                .basePrice(BigDecimal.valueOf(35.00)).image("https://i.ytimg.com/vi/UTxOe8jM-Q4/hqdefault.jpg")
                .imageAlt("Vanilla berry cake.").categories(List.of(weddingCategory))
                .availableCountries(List.of(kazakhstan))
                .modifiers(List.of(ProductModifier.builder().id("fresh-berries-kaz").label("Fresh Berries")
                        .description("Seasonal berry mix.").priceDelta(BigDecimal.valueOf(3.5)).build(),
                        ProductModifier.builder().id("vanilla-bean").label("Vanilla Bean Pods")
                                .description("Madagascar vanilla beans.").priceDelta(BigDecimal.valueOf(2.5)).build()))
                .isNew(false).maxQuantity(5).inStock(true).build());

        productRepository.save(Product.builder().name("White Chocolate Raspberry")
                .description("White chocolate layers with raspberry mousse.")
                .basePrice(BigDecimal.valueOf(38.00)).image("https://i.pinimg.com/736x/61/c0/17/61c017df50bc62aac6e893bb6088b6d1.jpg")
                .imageAlt("White chocolate raspberry cake.").categories(List.of(weddingCategory))
                .availableCountries(List.of(kazakhstan))
                .modifiers(List.of(ProductModifier.builder().id("white-chocolate-shavings").label("White Chocolate Shavings")
                        .description("Belgian white chocolate.").priceDelta(BigDecimal.valueOf(3.0)).build(),
                        ProductModifier.builder().id("raspberry-coulis").label("Raspberry Coulis")
                                .description("Fresh raspberry sauce.").priceDelta(BigDecimal.valueOf(2.5)).build()))
                .isNew(true).maxQuantity(4).inStock(true).build());

        // Anniversary (3)
        productRepository.save(Product.builder().name("Carrot Walnut Cake")
                .description("Moist carrot cake with walnuts and cream cheese.")
                .basePrice(BigDecimal.valueOf(32.00)).image("https://i.pinimg.com/736x/6b/8b/99/6b8b99361270a86501463ac101acb64f.jpg")
                .imageAlt("Carrot cake.").categories(List.of(anniversaryCategory))
                .availableCountries(List.of(kazakhstan))
                .modifiers(List.of(ProductModifier.builder().id("walnut-pieces").label("Walnut Pieces")
                        .description("Extra crunchy walnuts.").priceDelta(BigDecimal.valueOf(2.5)).build(),
                        ProductModifier.builder().id("maple-drizzle").label("Maple Drizzle")
                                .description("Maple syrup topping.").priceDelta(BigDecimal.valueOf(2.0)).build()))
                .isNew(false).maxQuantity(5).inStock(true).build());

        productRepository.save(Product.builder().name("Coffee Walnut Torte")
                .description("Coffee-infused layers with walnut praline cream.")
                .basePrice(BigDecimal.valueOf(30.00)).image("/cakes/product-kaz-5.jpg")
                .imageAlt("Coffee walnut cake.").categories(List.of(anniversaryCategory))
                .availableCountries(List.of(kazakhstan))
                .modifiers(List.of(ProductModifier.builder().id("espresso-shot").label("Espresso Shot")
                        .description("Extra espresso flavor.").priceDelta(BigDecimal.valueOf(2.0)).build(),
                        ProductModifier.builder().id("walnut-praline").label("Walnut Praline")
                                .description("Caramelized walnut topping.").priceDelta(BigDecimal.valueOf(3.0)).build()))
                .isNew(false).maxQuantity(5).inStock(true).build());

        productRepository.save(Product.builder().name("Almond Amaretto Cake")
                .description("Almond sponge with amaretto cream and toasted almonds.")
                .basePrice(BigDecimal.valueOf(33.00)).image("https://avatars.mds.yandex.net/i?id=51aef5121715e06e54b4a44a5ddc9d9d19bd07fb-4769309-images-thumbs&n=13")
                .imageAlt("Almond amaretto cake.").categories(List.of(anniversaryCategory))
                .availableCountries(List.of(kazakhstan))
                .modifiers(List.of(ProductModifier.builder().id("almond-flakes").label("Almond Flakes")
                        .description("Toasted almond slices.").priceDelta(BigDecimal.valueOf(2.5)).build(),
                        ProductModifier.builder().id("amaretto-soak").label("Amaretto Soak")
                                .description("Almond liqueur infusion.").priceDelta(BigDecimal.valueOf(2.0)).build()))
                .isNew(false).maxQuantity(5).inStock(true).build());

        // Custom (3)
        productRepository.save(Product.builder().name("Peanut Butter Bliss")
                .description("Peanut butter layers with chocolate ganache.")
                .basePrice(BigDecimal.valueOf(35.00)).image("https://i.pinimg.com/originals/11/b6/b3/11b6b33c316a6345c262fd7a243110aa.jpg")
                .imageAlt("Peanut butter cake.").categories(List.of(customCategory))
                .availableCountries(List.of(kazakhstan))
                .modifiers(List.of(ProductModifier.builder().id("peanut-butter-cups").label("Peanut Butter Cups")
                        .description("Reese's style topping.").priceDelta(BigDecimal.valueOf(3.0)).build(),
                        ProductModifier.builder().id("chocolate-drizzle").label("Chocolate Drizzle")
                                .description("Dark chocolate sauce.").priceDelta(BigDecimal.valueOf(2.0)).build()))
                .isNew(false).maxQuantity(5).inStock(true).build());

        productRepository.save(Product.builder().name("Brownie Bliss Cake")
                .description("Fudgy brownie layers with chocolate buttercream.")
                .basePrice(BigDecimal.valueOf(28.00)).image("https://i.pinimg.com/736x/a0/ce/c3/a0cec325248c66c583c6d5c150fa2839.jpg")
                .imageAlt("Brownie cake.").categories(List.of(customCategory))
                .availableCountries(List.of(kazakhstan))
                .modifiers(List.of(ProductModifier.builder().id("chocolate-chips").label("Chocolate Chips")
                        .description("Extra chocolate chips.").priceDelta(BigDecimal.valueOf(2.0)).build(),
                        ProductModifier.builder().id("caramel-swirl-kaz").label("Caramel Swirl")
                                .description("Caramel throughout.").priceDelta(BigDecimal.valueOf(2.5)).build()))
                .isNew(false).maxQuantity(6).inStock(true).build());

        productRepository.save(Product.builder().name("Mint Chocolate Chip")
                .description("Chocolate layers with mint cream and chocolate chips.")
                .basePrice(BigDecimal.valueOf(30.00)).image("/cakes/product-kaz-7.jpg")
                .imageAlt("Mint chocolate cake.").categories(List.of(customCategory))
                .availableCountries(List.of(kazakhstan))
                .modifiers(List.of(ProductModifier.builder().id("mint-chips").label("Mint Chips")
                        .description("After Eight style chips.").priceDelta(BigDecimal.valueOf(2.5)).build(),
                        ProductModifier.builder().id("chocolate-ganache-kaz").label("Chocolate Ganache")
                                .description("Rich chocolate ganache.").priceDelta(BigDecimal.valueOf(3.0)).build()))
                .isNew(false).maxQuantity(5).inStock(true).build());
        
        // GEORGIA (12 products)
        // Birthday (3)
        productRepository.save(Product.builder().name("Honey Lavender Delight")
                .description("Honey sponge with lavender cream and honey glaze.")
                .basePrice(BigDecimal.valueOf(30.00)).image("https://delectablerecipe.com/wp-content/uploads/2024/10/36-5.jpg")
                .imageAlt("Honey lavender cake.").categories(List.of(birthdayCategory))
                .availableCountries(List.of(georgia))
                .modifiers(List.of(ProductModifier.builder().id("lavender-petals").label("Lavender Petals")
                        .description("Edible lavender flowers.").priceDelta(BigDecimal.valueOf(2.0)).build(),
                        ProductModifier.builder().id("honey-comb").label("Honeycomb Pieces")
                                .description("Natural honeycomb topping.").priceDelta(BigDecimal.valueOf(3.0)).build()))
                .isNew(false).maxQuantity(5).inStock(true).build());

        productRepository.save(Product.builder().name("Blueberry Lemon Burst")
                .description("Lemon sponge with fresh blueberry compote.")
                .basePrice(BigDecimal.valueOf(32.00)).image("https://images.unsplash.com/photo-1464349095431-e9a21285b5f3?w=500")
                .imageAlt("Blueberry lemon cake.").categories(List.of(birthdayCategory))
                .availableCountries(List.of(georgia))
                .modifiers(List.of(ProductModifier.builder().id("blueberry-sauce").label("Blueberry Sauce")
                        .description("Fresh blueberry sauce.").priceDelta(BigDecimal.valueOf(2.5)).build(),
                        ProductModifier.builder().id("lemon-zest-top").label("Lemon Zest Topping")
                                .description("Fresh lemon zest.").priceDelta(BigDecimal.valueOf(1.5)).build()))
                .isNew(false).maxQuantity(5).inStock(true).build());

        productRepository.save(Product.builder().name("Strawberry Shortcake")
                .description("Light vanilla sponge with fresh strawberries and cream.")
                .basePrice(BigDecimal.valueOf(30.00)).image("https://i.pinimg.com/originals/e2/b2/3e/e2b23e7266ea9d1d718b3dbf6eff71dd.jpg")
                .imageAlt("Strawberry shortcake.").categories(List.of(birthdayCategory))
                .availableCountries(List.of(georgia))
                .modifiers(List.of(ProductModifier.builder().id("whipped-cream").label("Extra Whipped Cream")
                        .description("Additional cream layers.").priceDelta(BigDecimal.valueOf(2.0)).build(),
                        ProductModifier.builder().id("fresh-strawberries").label("Fresh Strawberries")
                                .description("Premium strawberry topping.").priceDelta(BigDecimal.valueOf(3.0)).build()))
                .isNew(false).maxQuantity(6).inStock(true).build());

        // Wedding (3)
        productRepository.save(Product.builder().name("Georgian Churchkhela Fusion Cake")
                .description("Walnut and grape must inspired cake with hazelnut layers.")
                .basePrice(BigDecimal.valueOf(40.00)).image("https://e0.edimdoma.ru/data/posts/0003/9763/39763-ed4_wide.jpg?1757447003")
                .imageAlt("Georgian fusion cake with walnuts.").categories(List.of(weddingCategory))
                .availableCountries(List.of(georgia))
                .modifiers(List.of(ProductModifier.builder().id("walnut-cream").label("Walnut Cream Layer")
                        .description("Rich walnut cream filling.").priceDelta(BigDecimal.valueOf(3.5)).build(),
                        ProductModifier.builder().id("grape-sauce").label("Grape Must Sauce")
                                .description("Traditional Georgian grape concentrate.").priceDelta(BigDecimal.valueOf(2.5)).build()))
                .isNew(true).maxQuantity(4).inStock(true).build());

        productRepository.save(Product.builder().name("Wedding Vanilla Dream")
                .description("Elegant vanilla layers with buttercream roses.")
                .basePrice(BigDecimal.valueOf(38.00)).image("https://i.pinimg.com/736x/eb/a3/47/eba3472e1c3f651ddc61f8662ed80e57.jpg")
                .imageAlt("Wedding vanilla cake.").categories(List.of(weddingCategory))
                .availableCountries(List.of(georgia))
                .modifiers(List.of(ProductModifier.builder().id("sugar-flowers").label("Sugar Flowers")
                        .description("Handmade sugar flowers.").priceDelta(BigDecimal.valueOf(6.0)).build(),
                        ProductModifier.builder().id("pearl-decoration").label("Pearl Decoration")
                                .description("Edible pearl details.").priceDelta(BigDecimal.valueOf(4.0)).build()))
                .isNew(true).maxQuantity(3).inStock(true).build());

        productRepository.save(Product.builder().name("Champagne Raspberry Royal")
                .description("Champagne-infused sponge with raspberry cream.")
                .basePrice(BigDecimal.valueOf(42.00)).image("https://i.pinimg.com/736x/14/a0/b9/14a0b959640a2aa6bab98f930f60d18a.jpg")
                .imageAlt("Champagne raspberry cake.").categories(List.of(weddingCategory))
                .availableCountries(List.of(georgia))
                .modifiers(List.of(ProductModifier.builder().id("champagne-soak").label("Champagne Soak")
                        .description("Premium champagne infusion.").priceDelta(BigDecimal.valueOf(5.0)).build(),
                        ProductModifier.builder().id("raspberry-filling").label("Raspberry Filling")
                                .description("Fresh raspberry cream.").priceDelta(BigDecimal.valueOf(3.0)).build()))
                .isNew(true).maxQuantity(4).inStock(true).build());

        // Anniversary (3)
        productRepository.save(Product.builder().name("Cherry Almond Dream")
                .description("Almond sponge with cherry compote and marzipan.")
                .basePrice(BigDecimal.valueOf(30.00)).image("https://i.pinimg.com/474x/36/d6/1e/36d61e301b04381676ab19d76d4f1988.jpg?nii=t")
                .imageAlt("Cherry almond cake.").categories(List.of(anniversaryCategory))
                .availableCountries(List.of(georgia))
                .modifiers(List.of(ProductModifier.builder().id("marzipan-layer").label("Extra Marzipan Layer")
                        .description("Almond marzipan filling.").priceDelta(BigDecimal.valueOf(3.0)).build(),
                        ProductModifier.builder().id("amaretto-soak-geo").label("Amaretto Soak")
                                .description("Almond liqueur infusion.").priceDelta(BigDecimal.valueOf(2.5)).build()))
                .isNew(false).maxQuantity(6).inStock(true).build());

        productRepository.save(Product.builder().name("Mixed Berry Tart")
                .description("Light sponge with fresh berries and vanilla cream.")
                .basePrice(BigDecimal.valueOf(42.00)).image("https://assets.wsimgs.com/wsimgs/ab/images/dp/recipe/202508/0004/img124l.jpg")
                .imageAlt("Berry tart.").categories(List.of(anniversaryCategory))
                .availableCountries(List.of(georgia))
                .modifiers(List.of(ProductModifier.builder().id("fresh-berries-geo").label("Fresh Berries")
                        .description("Extra berry topping.").priceDelta(BigDecimal.valueOf(3.0)).build(),
                        ProductModifier.builder().id("berry-coulis").label("Berry Coulis")
                                .description("Berry sauce.").priceDelta(BigDecimal.valueOf(2.0)).build()))
                .isNew(false).maxQuantity(5).inStock(true).build());

        productRepository.save(Product.builder().name("Pistachio Rose Cake")
                .description("Middle Eastern-inspired pistachio sponge with rose water.")
                .basePrice(BigDecimal.valueOf(25.00)).image("https://i.pinimg.com/originals/5e/08/cc/5e08ccfcb1f4a034ddb287a53e1e47e0.jpg")
                .imageAlt("Pistachio rose cake.").categories(List.of(anniversaryCategory))
                .availableCountries(List.of(georgia))
                .modifiers(List.of(ProductModifier.builder().id("pistachio-crumbs").label("Pistachio Crumbs")
                        .description("Roasted pistachio topping.").priceDelta(BigDecimal.valueOf(3.0)).build(),
                        ProductModifier.builder().id("rose-petals").label("Rose Petals")
                                .description("Edible rose petals.").priceDelta(BigDecimal.valueOf(2.5)).build()))
                .isNew(true).maxQuantity(4).inStock(true).build());

        // Custom (3)
        productRepository.save(Product.builder().name("Nutella Hazelnut Heaven")
                .description("Chocolate hazelnut layers with Nutella cream.")
                .basePrice(BigDecimal.valueOf(35.00)).image("https://i.pinimg.com/originals/f4/b1/67/f4b1674a797c87d0c3cb4d998e28b45e.jpg")
                .imageAlt("Nutella cake.").categories(List.of(customCategory))
                .availableCountries(List.of(georgia))
                .modifiers(List.of(ProductModifier.builder().id("nutella-filling").label("Extra Nutella")
                        .description("Additional Nutella layers.").priceDelta(BigDecimal.valueOf(3.0)).build(),
                        ProductModifier.builder().id("hazelnut-crunch").label("Hazelnut Crunch")
                                .description("Roasted hazelnut topping.").priceDelta(BigDecimal.valueOf(2.5)).build()))
                .isNew(false).maxQuantity(5).inStock(true).build());

        productRepository.save(Product.builder().name("Lemon Tart")
                .description("Tangy lemon curd on buttery tart base.")
                .basePrice(BigDecimal.valueOf(28.00)).image("https://i.pinimg.com/originals/75/b9/f6/75b9f67ef06e7caa3b936a5301011838.jpg")
                .imageAlt("Lemon tart.").categories(List.of(customCategory))
                .availableCountries(List.of(georgia))
                .modifiers(List.of(ProductModifier.builder().id("lemon-zest-geo").label("Lemon Zest")
                        .description("Fresh lemon zest.").priceDelta(BigDecimal.valueOf(1.5)).build(),
                        ProductModifier.builder().id("meringue-top").label("Meringue Topping")
                                .description("Toasted meringue.").priceDelta(BigDecimal.valueOf(3.0)).build()))
                .isNew(false).maxQuantity(6).inStock(true).build());

        productRepository.save(Product.builder().name("Banoffee Bliss")
                .description("Banana layers with toffee and whipped cream.")
                .basePrice(BigDecimal.valueOf(30.00)).image("https://i.pinimg.com/736x/b8/e1/9c/b8e19c3518db3b49c85984b772f12a54.jpg")
                .imageAlt("Banoffee cake.").categories(List.of(customCategory))
                .availableCountries(List.of(georgia))
                .modifiers(List.of(ProductModifier.builder().id("toffee-sauce").label("Toffee Sauce")
                        .description("Homemade toffee drizzle.").priceDelta(BigDecimal.valueOf(2.5)).build(),
                        ProductModifier.builder().id("banana-slices").label("Fresh Banana Slices")
                                .description("Caramelized banana topping.").priceDelta(BigDecimal.valueOf(2.0)).build()))
                .isNew(false).maxQuantity(5).inStock(true).build());
        
        // === MENU PRODUCTS - Available in all regions (16 products) ===
        
        // Birthday & Wedding universal
        productRepository.save(Product.builder().name("Classic Chocolate Cake")
                .description("Decadent Belgian chocolate sponge with silky ganache layers.")
                .basePrice(BigDecimal.valueOf(45.00)).image("https://womenzz.ru/wp-content/uploads/2025/06/classic-chocolate-cake-recipe_198067-676.jpg")
                .imageAlt("Classic chocolate cake topped with chocolate curls and ganache.")
                .categories(List.of())
                .availableCountries(List.of(uzbekistan, kazakhstan, georgia))
                .modifiers(List.of(ProductModifier.builder().id("berries-topping").label("Fresh Berry Topping")
                        .description("Hand-picked berries folded into the finishing ganache.").priceDelta(BigDecimal.valueOf(4.0)).build(),
                        ProductModifier.builder().id("sparkle-candles").label("Sparkler Candles")
                                .description("Five celebratory sparklers for a dramatic reveal.").priceDelta(BigDecimal.valueOf(2.0)).build(),
                        ProductModifier.builder().id("chocolate-shavings").label("Extra Chocolate Shavings")
                                .description("Premium dark chocolate curls.").priceDelta(BigDecimal.valueOf(2.5)).build()))
                .isNew(true).maxQuantity(6).inStock(false).build());

        productRepository.save(Product.builder().name("Salted Caramel Crunch")
                .description("Butter caramel layers with praline crunch and fleur de sel.")
                .basePrice(BigDecimal.valueOf(32.00)).image("https://i.ytimg.com/vi/DN67iBNfcKA/maxresdefault.jpg")
                .imageAlt("Salted caramel cake topped with caramel drip and praline shards.")
                .categories(List.of())
                .availableCountries(List.of(uzbekistan, kazakhstan, georgia))
                .modifiers(List.of(ProductModifier.builder().id("extra-caramel").label("Extra Caramel Drip")
                        .description("Additional golden caramel served on the side.").priceDelta(BigDecimal.valueOf(3.0)).build(),
                        ProductModifier.builder().id("hazelnut-crumble").label("Hazelnut Crumble")
                                .description("Roasted hazelnut praline crumble for added texture.").priceDelta(BigDecimal.valueOf(2.5)).build(),
                        ProductModifier.builder().id("sea-salt-finish").label("Fleur de Sel Finish")
                                .description("Premium French sea salt topping.").priceDelta(BigDecimal.valueOf(1.5)).build()))
                .isNew(false).maxQuantity(5).inStock(true).build());

        productRepository.save(Product.builder().name("Kyiv Cake Classic")
                .description("Ukrainian classic with hazelnut meringue and buttercream.")
                .basePrice(BigDecimal.valueOf(35.00)).image("https://i.pinimg.com/originals/f1/9a/98/f19a984bc8243ec499210ab6fdeae04d.jpg")
                .imageAlt("Kyiv cake.").categories(List.of())
                .availableCountries(List.of(uzbekistan, kazakhstan, georgia))
                .modifiers(List.of(ProductModifier.builder().id("hazelnut-layer").label("Extra Hazelnut Layer")
                        .description("Additional hazelnut meringue.").priceDelta(BigDecimal.valueOf(3.0)).build(),
                        ProductModifier.builder().id("chocolate-glaze-kyiv").label("Chocolate Glaze")
                                .description("Dark chocolate coating.").priceDelta(BigDecimal.valueOf(2.5)).build()))
                .isNew(false).maxQuantity(5).inStock(true).build());

        productRepository.save(Product.builder().name("Vanilla Raspberry Swirl")
                .description("Vanilla sponge with raspberry compote swirls.")
                .basePrice(BigDecimal.valueOf(30.00)).image("https://avatars.mds.yandex.net/i?id=28907d9132c15807639704df3cec2bb15a94bc09-4055578-images-thumbs&n=13")
                .imageAlt("Vanilla raspberry cake.").categories(List.of())
                .availableCountries(List.of(uzbekistan, kazakhstan, georgia))
                .modifiers(List.of(ProductModifier.builder().id("raspberry-filling").label("Extra Raspberry Filling")
                        .description("Additional raspberry compote.").priceDelta(BigDecimal.valueOf(2.5)).build(),
                        ProductModifier.builder().id("vanilla-glaze").label("Vanilla Glaze")
                                .description("Sweet vanilla icing.").priceDelta(BigDecimal.valueOf(2.0)).build()))
                .isNew(false).maxQuantity(5).inStock(true).build());

        // Anniversary
        productRepository.save(Product.builder().name("Almond Amaretto Cake")
                .description("Almond sponge with amaretto buttercream.")
                .basePrice(BigDecimal.valueOf(35.00)).image("https://avatars.mds.yandex.net/i?id=51aef5121715e06e54b4a44a5ddc9d9d19bd07fb-4769309-images-thumbs&n=13")
                .imageAlt("Almond amaretto cake.").categories(List.of())
                .availableCountries(List.of(uzbekistan, kazakhstan, georgia))
                .modifiers(List.of(ProductModifier.builder().id("almond-flakes").label("Toasted Almond Flakes")
                        .description("Crunchy almond topping.").priceDelta(BigDecimal.valueOf(2.5)).build(),
                        ProductModifier.builder().id("amaretto-syrup").label("Amaretto Syrup")
                                .description("Almond liqueur syrup.").priceDelta(BigDecimal.valueOf(3.0)).build()))
                .isNew(false).maxQuantity(5).inStock(true).build());

        productRepository.save(Product.builder().name("Chocolate Hazelnut Dream")
                .description("Chocolate sponge with hazelnut praline cream.")
                .basePrice(BigDecimal.valueOf(38.00)).image("https://i.pinimg.com/474x/cb/33/4e/cb334e84d5ad78c9b2bb7bd879b746ce.jpg")
                .imageAlt("Chocolate hazelnut cake.").categories(List.of())
                .availableCountries(List.of(uzbekistan, kazakhstan, georgia))
                .modifiers(List.of(ProductModifier.builder().id("nutella-filling").label("Nutella Filling")
                        .description("Rich hazelnut chocolate spread.").priceDelta(BigDecimal.valueOf(3.5)).build(),
                        ProductModifier.builder().id("hazelnut-brittle").label("Hazelnut Brittle")
                                .description("Caramelized hazelnut pieces.").priceDelta(BigDecimal.valueOf(3.0)).build()))
                .isNew(false).maxQuantity(5).inStock(true).build());

        productRepository.save(Product.builder().name("White Chocolate Raspberry")
                .description("White chocolate sponge with raspberry mousse.")
                .basePrice(BigDecimal.valueOf(40.00)).image("https://i.pinimg.com/474x/a4/0f/86/a40f86bca797256bea93af7a426e10be.jpg?nii=t")
                .imageAlt("White chocolate raspberry cake.").categories(List.of())
                .availableCountries(List.of(uzbekistan, kazakhstan, georgia))
                .modifiers(List.of(ProductModifier.builder().id("white-choc-ganache").label("White Chocolate Ganache")
                        .description("Extra white chocolate layer.").priceDelta(BigDecimal.valueOf(3.5)).build(),
                        ProductModifier.builder().id("raspberry-coulis-menu").label("Raspberry Coulis")
                                .description("Fresh raspberry sauce.").priceDelta(BigDecimal.valueOf(2.5)).build()))
                .isNew(true).maxQuantity(4).inStock(true).build());

        // Custom universal
        productRepository.save(Product.builder().name("Coconut Lime Cake")
                .description("Coconut sponge with lime zest and cream.")
                .basePrice(BigDecimal.valueOf(32.00)).image("https://i.pinimg.com/originals/c5/f9/d7/c5f9d77a8625fb19a55c348d7fb93eb5.jpg")
                .imageAlt("Coconut lime cake.").categories(List.of())
                .availableCountries(List.of(uzbekistan, kazakhstan, georgia))
                .modifiers(List.of(ProductModifier.builder().id("coconut-flakes").label("Toasted Coconut Flakes")
                        .description("Crunchy coconut topping.").priceDelta(BigDecimal.valueOf(2.0)).build(),
                        ProductModifier.builder().id("lime-curd").label("Lime Curd")
                                .description("Tangy lime filling.").priceDelta(BigDecimal.valueOf(2.5)).build()))
                .isNew(false).maxQuantity(6).inStock(true).build());

        productRepository.save(Product.builder().name("Mocha Espresso Cake")
                .description("Coffee and chocolate sponge with espresso buttercream.")
                .basePrice(BigDecimal.valueOf(35.00)).image("https://i.pinimg.com/736x/fa/7b/4a/fa7b4a6b926b9b643b43f0c773dff60f.jpg")
                .imageAlt("Mocha espresso cake.").categories(List.of())
                .availableCountries(List.of(uzbekistan, kazakhstan, georgia))
                .modifiers(List.of(ProductModifier.builder().id("espresso-shot-menu").label("Espresso Shot Soak")
                        .description("Strong espresso infusion.").priceDelta(BigDecimal.valueOf(2.0)).build(),
                        ProductModifier.builder().id("mocha-ganache").label("Mocha Ganache")
                                .description("Coffee chocolate ganache.").priceDelta(BigDecimal.valueOf(3.0)).build()))
                .isNew(false).maxQuantity(5).inStock(true).build());

        productRepository.save(Product.builder().name("Orange Cardamom Cake")
                .description("Orange sponge with cardamom buttercream.")
                .basePrice(BigDecimal.valueOf(30.00)).image("https://avatars.mds.yandex.net/i?id=fff50085823a127ad0294769c25fa27670cc12c1-10414034-images-thumbs&n=13g")
                .imageAlt("Orange cardamom cake.").categories(List.of())
                .availableCountries(List.of(uzbekistan, kazakhstan, georgia))
                .modifiers(List.of(ProductModifier.builder().id("candied-orange").label("Candied Orange Peel")
                        .description("Sweet orange decoration.").priceDelta(BigDecimal.valueOf(2.5)).build(),
                        ProductModifier.builder().id("cardamom-syrup").label("Cardamom Syrup")
                                .description("Spiced syrup soak.").priceDelta(BigDecimal.valueOf(2.0)).build()))
                .isNew(false).maxQuantity(5).inStock(true).build());

        productRepository.save(Product.builder().name("Banana Caramel Cake")
                .description("Banana sponge with salted caramel buttercream.")
                .basePrice(BigDecimal.valueOf(32.00)).image("https://i.pinimg.com/736x/66/61/24/6661246f1aa17695b37d369e77b0d93a.jpg")
                .imageAlt("Banana caramel cake.").categories(List.of())
                .availableCountries(List.of(uzbekistan, kazakhstan, georgia))
                .modifiers(List.of(ProductModifier.builder().id("caramel-drip").label("Caramel Drip")
                        .description("Salted caramel sauce.").priceDelta(BigDecimal.valueOf(2.5)).build(),
                        ProductModifier.builder().id("banana-chips").label("Banana Chips")
                                .description("Crispy banana topping.").priceDelta(BigDecimal.valueOf(2.0)).build()))
                .isNew(false).maxQuantity(5).inStock(true).build());

        productRepository.save(Product.builder().name("Strawberry Champagne Cake")
                .description("Champagne sponge with strawberry compote.")
                .basePrice(BigDecimal.valueOf(45.00)).image("https://i.pinimg.com/736x/f6/89/7a/f6897aceb91ec88963a069eccc056605.jpg")
                .imageAlt("Strawberry champagne cake.").categories(List.of())
                .availableCountries(List.of(uzbekistan, kazakhstan, georgia))
                .modifiers(List.of(ProductModifier.builder().id("champagne-soak-menu").label("Champagne Soak")
                        .description("Extra champagne flavor.").priceDelta(BigDecimal.valueOf(4.0)).build(),
                        ProductModifier.builder().id("strawberry-roses").label("Strawberry Roses")
                                .description("Decorative strawberry garnish.").priceDelta(BigDecimal.valueOf(3.0)).build()))
                .isNew(true).maxQuantity(4).inStock(true).build());

        productRepository.save(Product.builder().name("Apple Cinnamon Cake")
                .description("Spiced apple sponge with cinnamon cream cheese frosting.")
                .basePrice(BigDecimal.valueOf(28.00)).image("https://avatars.mds.yandex.net/i?id=b71c0aafe0615a42354351b0e1a544131d82bf3c-3770350-images-thumbs&n=13")
                .imageAlt("Apple cinnamon cake.").categories(List.of())
                .availableCountries(List.of(uzbekistan, kazakhstan, georgia))
                .modifiers(List.of(ProductModifier.builder().id("caramelized-apples").label("Caramelized Apples")
                        .description("Sweet apple topping.").priceDelta(BigDecimal.valueOf(2.5)).build(),
                        ProductModifier.builder().id("cinnamon-crumble").label("Cinnamon Crumble")
                                .description("Spiced crumb topping.").priceDelta(BigDecimal.valueOf(2.0)).build()))
                .isNew(false).maxQuantity(6).inStock(true).build());

        productRepository.save(Product.builder().name("Mint Chocolate Chip Cake")
                .description("Mint sponge with chocolate ganache and chips.")
                .basePrice(BigDecimal.valueOf(32.00)).image("https://avatars.mds.yandex.net/i?id=9d757bc7e062c41ae4a54a0ad884f1487b0820c0-3443020-images-thumbs&n=13")
                .imageAlt("Mint chocolate chip cake.").categories(List.of())
                .availableCountries(List.of(uzbekistan, kazakhstan, georgia))
                .modifiers(List.of(ProductModifier.builder().id("mint-buttercream").label("Mint Buttercream")
                        .description("Extra mint frosting.").priceDelta(BigDecimal.valueOf(2.0)).build(),
                        ProductModifier.builder().id("chocolate-chips-mint").label("Chocolate Chips")
                                .description("Dark chocolate chips.").priceDelta(BigDecimal.valueOf(2.5)).build()))
                .isNew(false).maxQuantity(5).inStock(true).build());

        productRepository.save(Product.builder().name("Earl Grey Elegance")
                .description("Earl Grey infused sponge with lavender buttercream.")
                .basePrice(BigDecimal.valueOf(30.00)).image("https://images.unsplash.com/photo-1557925923-cd4648e211a0?w=500")
                .imageAlt("Earl Grey cake.").categories(List.of())
                .availableCountries(List.of(uzbekistan, kazakhstan, georgia))
                .modifiers(List.of(ProductModifier.builder().id("lavender-sugar-menu").label("Lavender Sugar")
                        .description("Candied lavender topping.").priceDelta(BigDecimal.valueOf(2.0)).build(),
                        ProductModifier.builder().id("bergamot-glaze").label("Bergamot Glaze")
                                .description("Citrus glaze.").priceDelta(BigDecimal.valueOf(2.5)).build()))
                .isNew(false).maxQuantity(5).inStock(true).build());

        log.info("✅ Added 51 products to database (36 region-specific + 15 universal)");
    }
}
