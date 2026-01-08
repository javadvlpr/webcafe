package org.codewithua.webapplicationmain.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.Arrays;
import java.util.List;

@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        
        // Разрешаем запросы с frontend
        config.setAllowedOrigins(List.of(
            "http://localhost:3000",
            "http://localhost:3001"
        ));
        
        // Разрешаем все методы
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        
        // Разрешаем все заголовки
        config.setAllowedHeaders(Arrays.asList("*"));
        
        // Разрешаем отправку credentials (cookies, authorization headers)
        config.setAllowCredentials(true);
        
        // Разрешаем frontend читать эти заголовки из ответа
        config.setExposedHeaders(Arrays.asList(
            "Authorization",
            "Content-Type",
            "X-Country-Code"
        ));
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        
        return new CorsFilter(source);
    }
}
