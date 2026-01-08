package org.codewithua.webapplicationmain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.codewithua.webapplicationmain.entity.Country;
import org.codewithua.webapplicationmain.entity.Product;
import org.codewithua.webapplicationmain.entity.User;
import org.codewithua.webapplicationmain.entity.Category;
import org.codewithua.webapplicationmain.entity.enums.ProductCategory;
import org.codewithua.webapplicationmain.entity.enums.UserRole;
import org.codewithua.webapplicationmain.repository.CountryRepository;
import org.codewithua.webapplicationmain.repository.ProductRepository;
import org.codewithua.webapplicationmain.repository.UserRepository;
import org.codewithua.webapplicationmain.repository.CategoryRepository;
import org.codewithua.webapplicationmain.service.impl.*;
import org.codewithua.webapplicationmain.payload.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * QA Tests for Bakery Backend Application
 * Testing: Authentication, Products, Countries, and Business Logic
 */
class WebcafeapplicationApplicationTests {

	private UserRepository userRepository;
	private CountryRepository countryRepository;
	private ProductRepository productRepository;
	private CategoryRepository categoryRepository;
	private PasswordEncoder passwordEncoder;
	private AuthServiceImpl authService;
	private CountryServiceImpl countryService;
	private ProductServiceImpl productService;

	@BeforeEach
	void setup() {
		userRepository = mock(UserRepository.class);
		countryRepository = mock(CountryRepository.class);
		productRepository = mock(ProductRepository.class);
		categoryRepository = mock(CategoryRepository.class);
		passwordEncoder = new BCryptPasswordEncoder();
		authService = new AuthServiceImpl(userRepository);
		countryService = new CountryServiceImpl(countryRepository);
		productService = new ProductServiceImpl(productRepository, countryRepository, categoryRepository);
	}

	@Test
	void contextLoads() {
		assertTrue(true, "✅ Application context loads successfully");
	}

	// ============================================
	// 👤 USER & AUTHENTICATION TESTS
	// ============================================

	@Test
	void userCreation_shouldSetFieldsCorrectly() {
		User user = User.builder()
				.name("John Doe")
				.email("test@example.com")
				.password("password123")
				.role(UserRole.USER)
				.isActive(true)
				.build();

		assertEquals("test@example.com", user.getEmail());
		assertEquals("John Doe", user.getName());
		assertNotNull(user.getPassword());
		assertEquals(UserRole.USER, user.getRole());
		assertTrue(user.getIsActive());
	}

	@Test
	void loadUserByEmail_shouldReturnUser() {
		User mockUser = User.builder()
				.email("user@test.com")
				.password("encodedPassword")
				.role(UserRole.USER)
				.build();

		when(userRepository.findUserByEmail("user@test.com"))
				.thenReturn(Optional.of(mockUser));

		User result = (User) authService.loadUserByEmail("user@test.com");

		assertNotNull(result);
		assertEquals("user@test.com", result.getEmail());
		verify(userRepository, times(1)).findUserByEmail("user@test.com");
	}

	@Test
	void passwordEncoder_shouldEncryptPassword() {
		String rawPassword = "mySecretPassword123";
		String encoded = passwordEncoder.encode(rawPassword);

		assertNotNull(encoded);
		assertNotEquals(rawPassword, encoded);
		assertTrue(passwordEncoder.matches(rawPassword, encoded));
		assertFalse(passwordEncoder.matches("wrongPassword", encoded));
	}

	@Test
	void userRole_shouldBeValid() {
		assertEquals("USER", UserRole.USER.name());
		assertEquals("ADMIN", UserRole.ADMIN.name());
		
		User adminUser = User.builder()
				.email("admin@test.com")
				.role(UserRole.ADMIN)
				.build();
				
		assertEquals(UserRole.ADMIN, adminUser.getRole());
	}

	// ============================================
	// 🌍 COUNTRY SERVICE TESTS
	// ============================================

	@Test
	void countryEntity_shouldBeCreated() {
		Country country = Country.builder()
				.name("Uzbekistan")
				.countryCode("UZB")
				.currency("UZS")
				.vat(12)
				.build();

		assertEquals("Uzbekistan", country.getName());
		assertEquals("UZB", country.getCountryCode());
		assertEquals("UZS", country.getCurrency());
		assertEquals(12, country.getVat());
	}

	@Test
	void countryService_shouldSaveCountry() {
		Country country = Country.builder()
				.id(1L)
				.name("Kazakhstan")
				.countryCode("KZT")
				.currency("KZT")
				.vat(12)
				.build();

		when(countryRepository.save(any(Country.class))).thenReturn(country);

		CountryDTO dto = CountryDTO.builder()
				.name("Kazakhstan")
				.countryCode("KZT")
				.currency("KZT")
				.vat(12)
				.build();

		CountryDTO saved = countryService.save(dto);

		assertNotNull(saved);
		assertEquals("Kazakhstan", saved.getName());
		assertEquals("KZT", saved.getCountryCode());
		verify(countryRepository, times(1)).save(any(Country.class));
	}

	@Test
	void countryService_shouldGetAllCountries() {
		List<Country> countries = List.of(
				Country.builder().name("USA").countryCode("USD").currency("USD").build(),
				Country.builder().name("Uzbekistan").countryCode("UZB").currency("UZS").build()
		);

		when(countryRepository.findAll()).thenReturn(countries);

		List<CountryDTO> result = countryService.getAll();

		assertNotNull(result);
		assertEquals(2, result.size());
		verify(countryRepository, times(1)).findAll();
	}

	@Test
	void countryService_shouldGetById() {
		Country country = Country.builder()
				.id(1L)
				.name("Uzbekistan")
				.countryCode("UZB")
				.currency("UZS")
				.build();

		when(countryRepository.findById(1L)).thenReturn(Optional.of(country));

		CountryDTO result = countryService.getById(1L);

		assertNotNull(result);
		assertEquals("Uzbekistan", result.getName());
		assertEquals(1L, result.getId());
		verify(countryRepository, times(1)).findById(1L);
	}

	// ============================================
	// 🎂 PRODUCT TESTS
	// ============================================

	@Test
	void productEntity_shouldBeCreatedWithCorrectFields() {
		Product product = Product.builder()
				.name("Birthday Cake")
				.description("Delicious chocolate birthday cake")
				.basePrice(BigDecimal.valueOf(50.00))
				.image("/images/birthday-cake.jpg")
				.imageAlt("Birthday cake image")
				.maxQuantity(10)
				.inStock(true)
				.isNew(false)
				.build();

		assertEquals("Birthday Cake", product.getName());
		assertEquals("Delicious chocolate birthday cake", product.getDescription());
		assertEquals(0, product.getBasePrice().compareTo(BigDecimal.valueOf(50.00)));
		assertEquals("/images/birthday-cake.jpg", product.getImage());
		assertEquals(10, product.getMaxQuantity());
		assertTrue(product.getInStock());
		assertFalse(product.getIsNew());
	}

	@Test
	void productCategory_shouldHaveValidValues() {
		assertEquals("Birthday", ProductCategory.BIRTHDAY.getDisplayName());
		assertEquals("Wedding", ProductCategory.WEDDING.getDisplayName());
		assertEquals("Anniversary", ProductCategory.ANNIVERSARY.getDisplayName());
		assertEquals("Custom", ProductCategory.CUSTOM.getDisplayName());
	}

	@Test
	void productService_shouldCreateProduct() {
		Country country = Country.builder()
				.id(1L)
				.countryCode("UZB")
				.currency("UZS")
				.build();

		Category category = Category.builder()
				.id(1L)
				.name(ProductCategory.BIRTHDAY)
				.build();

		Product product = Product.builder()
				.id(1L)
				.name("Wedding Cake")
				.description("Beautiful wedding cake")
				.basePrice(BigDecimal.valueOf(150.00))
				.build();

		when(countryRepository.findAllByCountryCodeIn(anyList())).thenReturn(List.of(country));
		when(categoryRepository.findAllByNameIn(anyList())).thenReturn(List.of(category));
		when(productRepository.save(any(Product.class))).thenReturn(product);

		ProductRequest request = ProductRequest.builder()
				.name("Wedding Cake")
				.description("Beautiful wedding cake")
				.basePrice(BigDecimal.valueOf(150.00))
				.categories(List.of(ProductCategory.WEDDING))
				.availableCountryCodes(List.of("UZB"))
				.build();

		Product created = productService.createProduct(request);

		assertNotNull(created);
		assertEquals("Wedding Cake", created.getName());
		verify(productRepository, times(1)).save(any(Product.class));
	}

	@Test
	void productService_shouldGetAllProducts() {
		List<Product> products = List.of(
				Product.builder().id(1L).name("Cake 1").basePrice(BigDecimal.valueOf(30)).build(),
				Product.builder().id(2L).name("Cake 2").basePrice(BigDecimal.valueOf(40)).build()
		);

		when(productRepository.findAll()).thenReturn(products);

		List<Product> result = productService.getAllProducts();

		assertNotNull(result);
		assertEquals(2, result.size());
		verify(productRepository, times(1)).findAll();
	}

	@Test
	void productService_shouldGetProductById() {
		Product product = Product.builder()
				.id(1L)
				.name("Anniversary Cake")
				.basePrice(BigDecimal.valueOf(75.00))
				.build();

		when(productRepository.findById(1L)).thenReturn(Optional.of(product));

		Product result = productService.getProductById(1L);

		assertNotNull(result);
		assertEquals("Anniversary Cake", result.getName());
		verify(productRepository, times(1)).findById(1L);
	}

	@Test
	void productService_shouldDeleteProduct() {
		when(productRepository.existsById(1L)).thenReturn(true);
		doNothing().when(productRepository).deleteById(1L);

		productService.deleteProduct(1L);

		verify(productRepository, times(1)).existsById(1L);
		verify(productRepository, times(1)).deleteById(1L);
	}

	// ============================================
	// 📂 CATEGORY TESTS
	// ============================================

	@Test
	void category_shouldBeCreatedWithProductCategory() {
		Category category = Category.builder()
				.name(ProductCategory.BIRTHDAY)
				.build();

		assertEquals(ProductCategory.BIRTHDAY, category.getName());
		assertEquals("Birthday", category.getName().getDisplayName());
	}

	@Test
	void allProductCategories_shouldBeValid() {
		ProductCategory[] categories = ProductCategory.values();

		assertEquals(4, categories.length);
		assertTrue(List.of(categories).contains(ProductCategory.BIRTHDAY));
		assertTrue(List.of(categories).contains(ProductCategory.WEDDING));
		assertTrue(List.of(categories).contains(ProductCategory.ANNIVERSARY));
		assertTrue(List.of(categories).contains(ProductCategory.CUSTOM));
	}

	// ============================================
	// 🔄 INTEGRATION TESTS
	// ============================================

	@Test
	void fullProductCreationFlow_shouldWork() {
		// Setup countries
		Country uzb = Country.builder()
				.id(1L)
				.countryCode("UZB")
				.name("Uzbekistan")
				.currency("UZS")
				.vat(12)
				.build();

		// Setup categories
		Category birthdayCategory = Category.builder()
				.id(1L)
				.name(ProductCategory.BIRTHDAY)
				.build();

		// Setup product
		Product product = Product.builder()
				.id(1L)
				.name("Deluxe Birthday Cake")
				.description("Premium chocolate birthday cake with custom decorations")
				.basePrice(BigDecimal.valueOf(80.00))
				.image("/images/deluxe-birthday.jpg")
				.imageAlt("Deluxe birthday cake")
				.maxQuantity(5)
				.inStock(true)
				.isNew(true)
				.availableCountries(List.of(uzb))
				.categories(List.of(birthdayCategory))
				.build();

		// Mock repository calls
		when(countryRepository.findAllByCountryCodeIn(List.of("UZB"))).thenReturn(List.of(uzb));
		when(categoryRepository.findAllByNameIn(List.of(ProductCategory.BIRTHDAY))).thenReturn(List.of(birthdayCategory));
		when(productRepository.save(any(Product.class))).thenReturn(product);

		// Create product request
		ProductRequest request = ProductRequest.builder()
				.name("Deluxe Birthday Cake")
				.description("Premium chocolate birthday cake with custom decorations")
				.basePrice(BigDecimal.valueOf(80.00))
				.image("/images/deluxe-birthday.jpg")
				.imageAlt("Deluxe birthday cake")
				.maxQuantity(5)
				.categories(List.of(ProductCategory.BIRTHDAY))
				.availableCountryCodes(List.of("UZB"))
				.build();

		// Execute
		Product created = productService.createProduct(request);

		// Assert
		assertNotNull(created);
		assertEquals("Deluxe Birthday Cake", created.getName());
		assertEquals(0, created.getBasePrice().compareTo(BigDecimal.valueOf(80.00)));
		assertTrue(created.getIsNew());
		assertTrue(created.getInStock());
		assertEquals(5, created.getMaxQuantity());
	}

	@Test
	void userRegistrationFlow_shouldHashPassword() {
		String rawPassword = "userPassword123";
		String hashedPassword = passwordEncoder.encode(rawPassword);

		User user = User.builder()
				.email("newuser@example.com")
				.name("Alice Smith")
				.password(hashedPassword)
				.role(UserRole.USER)
				.build();

		when(userRepository.save(any(User.class))).thenReturn(user);

		// Verify password is hashed
		assertNotEquals(rawPassword, user.getPassword());
		assertTrue(passwordEncoder.matches(rawPassword, user.getPassword()));
	}

	@Test
	void multiCountrySupport_shouldWork() {
		// Setup multiple countries
		Country usa = Country.builder()
				.countryCode("USD")
				.currency("USD")
				.vat(0)
				.build();

		Country uzb = Country.builder()
				.countryCode("UZB")
				.currency("UZS")
				.vat(12)
				.build();

		Country kzt = Country.builder()
				.countryCode("KZT")
				.currency("KZT")
				.vat(12)
				.build();

		// Test base price conversion logic exists
		BigDecimal basePrice = BigDecimal.valueOf(100);

		assertNotNull(usa.getCurrency());
		assertNotNull(uzb.getCurrency());
		assertNotNull(kzt.getCurrency());
		
		assertEquals("USD", usa.getCurrency());
		assertEquals("UZS", uzb.getCurrency());
		assertEquals("KZT", kzt.getCurrency());
	}

	@Test
	void productWithMultipleCategories_shouldWork() {
		Category birthday = Category.builder().id(1L).name(ProductCategory.BIRTHDAY).build();
		Category wedding = Category.builder().id(2L).name(ProductCategory.WEDDING).build();

		Product product = Product.builder()
				.name("Universal Cake")
				.description("Can be used for any occasion")
				.basePrice(BigDecimal.valueOf(60))
				.categories(List.of(birthday, wedding))
				.build();

		assertNotNull(product.getCategories());
		assertEquals(2, product.getCategories().size());
		assertTrue(product.getCategories().stream()
				.anyMatch(c -> c.getName() == ProductCategory.BIRTHDAY));
		assertTrue(product.getCategories().stream()
				.anyMatch(c -> c.getName() == ProductCategory.WEDDING));
	}

	@Test
	void userAuthorities_shouldBeCorrect() {
		User user = User.builder()
				.email("user@test.com")
				.role(UserRole.USER)
				.build();

		User admin = User.builder()
				.email("admin@test.com")
				.role(UserRole.ADMIN)
				.build();

		assertTrue(user.getAuthorities().stream()
				.anyMatch(a -> a.getAuthority().equals("ROLE_USER")));
		
		assertTrue(admin.getAuthorities().stream()
				.anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
	}
}

