package org.codewithua.webapplicationmain.service.impl;

import lombok.RequiredArgsConstructor;
import org.codewithua.webapplicationmain.entity.*;
import org.codewithua.webapplicationmain.entity.enums.ProductCategory;
import org.codewithua.webapplicationmain.payload.*;
import org.codewithua.webapplicationmain.repository.*;
import org.codewithua.webapplicationmain.service.*;
import org.springframework.stereotype.Service;

import java.util.List;
import jakarta.persistence.EntityNotFoundException;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CountryRepository countryRepository;
    private final CategoryRepository categoryRepository;

    @Override
    public Product createProduct(ProductRequest request) {
        System.out.println("🆕 Creating product: " + request.getName());
        System.out.println("📋 Categories requested: " + request.getCategories());
        System.out.println("🌍 Country codes: " + request.getAvailableCountryCodes());
        
        List<String> countryCodes = request.getAvailableCountryCodes();
        List<Country> availableCountries = countryRepository.findAllByCountryCodeIn(countryCodes);

        if (availableCountries.size() != countryCodes.size()) {
            System.out.println("❌ Countries not found! Requested: " + countryCodes.size() + ", Found: " + availableCountries.size());
            throw new EntityNotFoundException("Barcha kiritilgan davlat kodlari topilmadi.");
        }

        List<ProductCategory> categoryEnums = request.getCategories();
        List<Category> categoryEntities = categoryRepository.findAllByNameIn(categoryEnums);
        
        System.out.println("✅ Category entities found: " + categoryEntities.size());
        if (categoryEntities.isEmpty()) {
            System.out.println("⚠️ WARNING: No categories found in database!");
        }

        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .basePrice(request.getBasePrice())
                .image(request.getImage())
                .imageAlt(request.getImageAlt())
                .maxQuantity(request.getMaxQuantity())
                .inStock(request.getInStock())
                .categories(categoryEntities)
                .isNew(request.getIsNew())
                .modifiers(request.getModifiers())
                .availableCountries(availableCountries)
                .build();

        Product saved = productRepository.save(product);
        System.out.println("💾 Product saved with ID: " + saved.getId());
        return saved;
    }


    @Override
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Override
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Mahsulot ID: " + id + " topilmadi"));
    }

    @Override
    public Product updateProduct(Long id, ProductRequest request) {
        Product product = getProductById(id);

        List<String> countryCodes = request.getAvailableCountryCodes();
        List<Country> updatedCountries = countryRepository.findAllByCountryCodeIn(countryCodes);

        if (updatedCountries.size() != countryCodes.size()) {
            throw new EntityNotFoundException("Yangilash uchun berilgan barcha davlat kodlari topilmadi.");
        }


        List<ProductCategory> categoryEnums = request.getCategories();
        List<Category> updatedCategoryEntities = categoryRepository.findAllByNameIn(categoryEnums);


        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setBasePrice(request.getBasePrice());
        product.setCategories(updatedCategoryEntities);
        product.setImage(request.getImage());
        product.setImageAlt(request.getImageAlt());
        product.setMaxQuantity(request.getMaxQuantity());
        product.setInStock(request.getInStock());
        product.setIsNew(request.getIsNew());
        product.setModifiers(request.getModifiers());
        product.setAvailableCountries(updatedCountries);

        return productRepository.save(product);
    }

    @Override
    public void deleteProduct(Long id) {
        System.out.println("🗑️ Attempting to delete product with ID: " + id);
        
        if (!productRepository.existsById(id)) {
            System.out.println("❌ Product not found with ID: " + id);
            throw new EntityNotFoundException("Mahsulot ID: " + id + " topilmadi");
        }
        
        productRepository.deleteById(id);
        System.out.println("✅ Product deleted successfully: " + id);
    }
}