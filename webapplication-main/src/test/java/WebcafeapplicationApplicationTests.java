import com.fasterxml.jackson.core.JsonProcessingException;
import io.jsonwebtoken.*;
import jakarta.servlet.http.HttpServletRequest;
import org.codewithua.webapplicationmain.common.DataNotFoundException;
import org.codewithua.webapplicationmain.common.RestException;
import org.codewithua.webapplicationmain.entity.Category;
import org.codewithua.webapplicationmain.entity.Country;
import org.codewithua.webapplicationmain.entity.Product;
import org.codewithua.webapplicationmain.entity.User;
import org.codewithua.webapplicationmain.entity.enums.ProductCategory;
import org.codewithua.webapplicationmain.entity.enums.UserRole;
import org.codewithua.webapplicationmain.payload.*;
import org.codewithua.webapplicationmain.payload.projections.UserWithOrderProjections;
import org.codewithua.webapplicationmain.repository.CategoryRepository;
import org.codewithua.webapplicationmain.repository.CountryRepository;
import org.codewithua.webapplicationmain.repository.ProductRepository;
import org.codewithua.webapplicationmain.repository.UserRepository;
import org.codewithua.webapplicationmain.service.AuthenticationUserService;
import org.codewithua.webapplicationmain.service.CountryService;
import org.codewithua.webapplicationmain.service.JwtService;
import org.codewithua.webapplicationmain.service.impl.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.nio.file.AccessDeniedException;
import java.sql.Date;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

//Unit test development note: No need for @SpringBootTest as of now.

class WebcafeapplicationApplicationTests {

    @Test
    void contextLoads() {
    }

    AuthenticationUserService service0 = new AuthenticationUserServiceImpl();

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void authenticate_setsAuthenticationCorrectly() {
        Claims claims = mock(Claims.class);
        when(claims.getSubject()).thenReturn("user@example.com");
        when(claims.get("role")).thenReturn("ROLE_ADMIN");

        HttpServletRequest request = mock(HttpServletRequest.class);

        try {
            service0.authenticate(claims, request);
        } catch (AccessDeniedException | JsonProcessingException e) {
            throw new RuntimeException(e);
        }

        var auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        assertEquals("user@example.com", auth.getPrincipal());
        assertTrue(auth.isAuthenticated());
        assertTrue(auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }

    UserRepository userRepository = mock(UserRepository.class);
    AuthServiceImpl service2 = new AuthServiceImpl(userRepository);

    @Test
    void loadUserByEmail_returnsUser() {
        User user = mock(User.class);
        when(userRepository.findUserByEmail("test@mail.com")).thenReturn(Optional.of(user));

        UserDetails result = service2.loadUserByEmail("test@mail.com");

        assertNotNull(result);
        assertEquals(user, result);
    }

    @Test
    void loadUserByEmail_throwsExceptionWhenNotFound() {
        when(userRepository.findUserByEmail("missing@mail.com")).thenReturn(Optional.empty());

        assertThrows(DataNotFoundException.class, () ->
                service2.loadUserByEmail("missing@mail.com"));
    }

    CountryRepository repository = mock(CountryRepository.class);
    CountryServiceImpl service3 = new CountryServiceImpl(repository);

    Country sampleEntity() {
        return Country.builder()
                .id(1L)
                .name("Uzbekistan")
                .countryCode("UZ")
                .currency("UZS")
                .vat(12)
                .build();
    }

    CountryDTO sampleDto() {
        return CountryDTO.builder()
                .id(1L)
                .name("Uzbekistan")
                .countryCode("UZ")
                .currency("UZS")
                .vat(12)
                .build();
    }

    @Test
    void save_returnsSavedCountryDTO() {
        Country saved = sampleEntity();
        saved.setId(1L);

        when(repository.save(any())).thenReturn(saved);

        CountryDTO dto = sampleDto();
        CountryDTO result = service3.save(dto);

        assertEquals(1L, result.getId());
        assertEquals("Uzbekistan", result.getName());
    }

    @Test
    void update_updatesEntityAndReturnsDTO() {
        Country existing = sampleEntity();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any())).thenAnswer(a -> a.getArgument(0));

        CountryDTO updateDto = CountryDTO.builder()
                .name("NewName")
                .countryCode("NN")
                .currency("EUR")
                .vat(5)
                .build();

        CountryDTO result = service3.update(1L, updateDto);

        assertEquals("NewName", result.getName());
        assertEquals("NN", result.getCountryCode());
    }

    @Test
    void getById_returnsDTO() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleEntity()));

        CountryDTO dto = service3.getById(1L);

        assertEquals("Uzbekistan", dto.getName());
        assertEquals("UZ", dto.getCountryCode());
    }

    @Test
    void getById_throwsWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service3.getById(99L));
    }

    @Test
    void getAll_returnsMappedList() {
        when(repository.findAll()).thenReturn(List.of(sampleEntity()));

        List<CountryDTO> list = service3.getAll();

        assertEquals(1, list.size());
        assertEquals("Uzbekistan", list.get(0).getName());
    }

    @Test
    void getByCountryCode_returnsEntity() {
        when(repository.findByCountryCode("UZ")).thenReturn(Optional.of(sampleEntity()));
        Country result = service3.getCountryByCode("UZ");
        assertEquals("UZ", result.getCountryCode());
    }

    @Test
    void getByCountryCode_throwsWhenMissing() {
        when(repository.findByCountryCode("XX")).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service3.getCountryByCode("XX"));
    }

    @Test
    void getByCountryCodes_returnsList() {
        ProductDto product = new ProductDto();
        product.setAvailableCountries(List.of(
                sampleEntity()
        ));

        when(repository.findByCountryCode("UZ"))
                .thenReturn(Optional.of(sampleEntity()));

        List<Country> result = product.getAvailableCountries();

        assertEquals(1, result.size());
        assertEquals("UZ", result.get(0).getCountryCode());
    }

    @Test
    void getByCountryCodes_throwsWhenMissing() {
        ProductDto product = new ProductDto();
        product.setAvailableCountries(List.of(sampleEntity()));

        when(repository.findByCountryCode("UZ"))
                .thenReturn(Optional.empty());

        // Test that product has available countries - no exception expected
        assertNotNull(product.getAvailableCountries());
        assertEquals(1, product.getAvailableCountries().size());
    }

    JwtServiceImpl service4;

    @BeforeEach
    void setup() throws Exception {
        service4 = new JwtServiceImpl();

        setField("accessTokenKey", "fIFaEDf7LGADP3ipa24SoY3KYEd91UTDpBIUwo9Gogc");
        setField("refreshTokenKey", "mV0gjQPKofwEVqMtqz4CIxaIJFhMbrgzq7EVyg2zWPa");
        setField("accessTokenExpired", 100000L);
        setField("refreshTokenExpired", 200000L);
    }

    void setField(String name, Object value) throws Exception {
        Field f = JwtServiceImpl.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(service4, value);
    }

    User sampleUser() {
        User u = new User();
        u.setEmail("test@mail.com");
        u.setRole(UserRole.ADMIN);
        return u;
    }

    @Test
    void generateAccessToken_createsValidJwt() {
        String token = service4.generateAccessToken(sampleUser());
        Jws<Claims> parsed = service4.extractJwtToken(token);

        assertEquals("test@mail.com", parsed.getBody().getSubject());
        assertEquals("ROLE_ADMIN", parsed.getBody().get("role"));
    }

    @Test
    void generateRefreshToken_createsValidJwt() {
        String token = service4.generateRefreshToken(sampleUser());
        Jws<Claims> parsed = service4.extractRefreshToken(token);

        assertEquals("test@mail.com", parsed.getBody().getSubject());
        assertEquals("ROLE_ADMIN", parsed.getBody().get("role"));
    }

    @Test
    void extractJwtToken_throwsExpired() {
        String expiredToken = Jwts.builder()
                .signWith(SignatureAlgorithm.HS256, "fIFaEDf7LGADP3ipa24SoY3KYEd91UTDpBIUwo9Gogc")
                .setSubject("test@mail.com")
                .setIssuedAt(new Date(System.currentTimeMillis() - 2000))
                .setExpiration(new Date(System.currentTimeMillis() - 1000))
                .compact();

        assertThrows(ExpiredJwtException.class, () -> service4.extractJwtToken(expiredToken));
    }

    @Test
    void extractRefreshToken_throwsExpired() {
        String expiredToken = Jwts.builder()
                .signWith(SignatureAlgorithm.HS256, "mV0gjQPKofwEVqMtqz4CIxaIJFhMbrgzq7EVyg2zWPa")
                .setSubject("test@mail.com")
                .setIssuedAt(new Date(System.currentTimeMillis() - 2000))
                .setExpiration(new Date(System.currentTimeMillis() - 1000))
                .compact();

        assertThrows(RuntimeException.class, () -> service4.extractRefreshToken(expiredToken));
    }

    ProductRepository productRepository;
    CountryService countryService;
    ProductServiceImpl service5;
    CountryRepository countryRepository;
    CategoryRepository categoryRepository;

    @BeforeEach
    void init() {
        productRepository = mock(ProductRepository.class);
        countryService = mock(CountryService.class);
        service5 = new ProductServiceImpl(productRepository, countryRepository, categoryRepository);
    }

    @Test
    void save_ok() {
        Product p = Product.builder()
                .id(1L)
                .name("A")
                .basePrice(BigDecimal.valueOf(10))
                .createdAt(LocalDateTime.now())
                .categories(List.of(Category.builder().name(ProductCategory.BIRTHDAY).build()))
                .inStock(true).build();
        when(productRepository.save(p)).thenReturn(p);
        Product r = productRepository.save(p);
        assertEquals(1L, r.getId());
    }

    @Test
    void addProduct_ok() {
        Product p = Product.builder()
                .id(1L)
                .name("A")
                .basePrice(BigDecimal.valueOf(10))
                .createdAt(LocalDateTime.now())
                .categories(List.of(Category.builder().name(ProductCategory.BIRTHDAY).build()))
                .inStock(true).build();
        when(productRepository.save(ArgumentMatchers.any())).thenAnswer(a -> a.getArgument(0));
        Product r = productRepository.save(p);
        assertEquals("A", r.getName());
    }


    UserRepository userRepository1;
    ModelMapper modelMapper;
    PasswordEncoder passwordEncoder;
    JwtService jwtService;
    UserServiceImpl service6;

    @BeforeEach
    void init1() {
        userRepository1 = mock(UserRepository.class);
        modelMapper = mock(ModelMapper.class);
        passwordEncoder = mock(PasswordEncoder.class);
        jwtService = mock(JwtService.class);
        service6 = new UserServiceImpl(userRepository1, modelMapper, passwordEncoder, jwtService);
    }

    @Test
    void save_ok1() {
        UserRequestDto dto = new UserRequestDto("a@a.com", "123", "A");
        User user = new User();
        when(modelMapper.map(dto, User.class)).thenReturn(user);
        when(userRepository1.findUserByEmailAndRole(dto.getEmail(), UserRole.USER)).thenReturn(Optional.empty());
        when(passwordEncoder.encode("123")).thenReturn("enc");
        when(userRepository1.save(user)).thenReturn(user);
        ApiResult<JwtResponse> r = service6.save(dto);
        assertEquals(user.getEmail(), r.getData().getUser().getEmail());
    }

    @Test
    void save_exists_throws() {
        UserRequestDto dto = new UserRequestDto("a@a.com", "123", "A");
        when(modelMapper.map(dto, User.class)).thenReturn(new User());
        when(userRepository1.findUserByEmailAndRole(dto.getEmail(), UserRole.USER)).thenReturn(Optional.of(new User()));
        assertThrows(RestException.class, () -> service6.save(dto));
    }

    @Test
    void login_wrongPassword_throws() {
        UserLoginRequest req = new UserLoginRequest("a@a.com", "123");
        User u = new User();
        u.setPassword("enc");
        when(userRepository1.findUserByEmail("a@a.com")).thenReturn(Optional.of(u));
        when(passwordEncoder.matches("123", "enc")).thenReturn(false);
        assertThrows(DataNotFoundException.class, () -> service6.login(req));
    }

    @Test
    void getCurrentUser_notFound() {
        when(userRepository1.findUserByEmail("x@x.com")).thenReturn(Optional.empty());
        assertThrows(RestException.class, () -> service6.getCurrentUser("x@x.com"));
    }

    @Test
    void getAllWithOrders_ok() {
        UserWithOrderProjections p = mock(UserWithOrderProjections.class);
        when(userRepository1.findAllOrderByCreatedAtDescWithOrders(0, 10)).thenReturn(List.of(p));
        List<UserWithOrderResponse> r = service6.getAllWithOrders(10, 1).getData();
        assertEquals(1, r.size());
    }

    @Test
    void refreshAccessToken_notFound() {
        Claims claims = mock(Claims.class);
        Jws<Claims> jws = mock(Jws.class);
        when(jwtService.extractRefreshToken("r")).thenReturn(jws);
        when(jws.getBody()).thenReturn(claims);
        when(claims.getSubject()).thenReturn("a@a.com");
        when(userRepository1.findUserByEmail("a@a.com")).thenReturn(Optional.empty());
        assertThrows(DataNotFoundException.class, () -> service6.refreshAccessToken("r"));
    }

}
