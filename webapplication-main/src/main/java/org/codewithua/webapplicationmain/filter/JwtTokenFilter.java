package org.codewithua.webapplicationmain.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor; // 👈 RequiredArgsConstructor'ga o'tamiz
import org.codewithua.webapplicationmain.service.JwtService;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService; // 👈 UserDetailsService
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component; // 👈 Component qilishimiz kerak
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Date;

@Component // Spring bu filter'ni Bean sifatida tanishi kerak
@RequiredArgsConstructor
public class JwtTokenFilter extends OncePerRequestFilter{

    // 💡 AuthenticationUserService o'rniga UserDetailsService dan foydalanamiz
    private final UserDetailsService userDetailsService;
    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String authorization = request.getHeader("Authorization");
        String requestURI = request.getRequestURI();

        System.out.println("🔍 JWT Filter - URI: " + requestURI + ", Has Auth Header: " + (authorization != null));

        // Skip JWT validation for public endpoints
        if (isPublicEndpoint(requestURI)) {
            System.out.println("✅ Public endpoint, skipping JWT validation");
            filterChain.doFilter(request, response);
            return;
        }

        if (authorization == null || !authorization.startsWith("Bearer ") || SecurityContextHolder.getContext().getAuthentication() != null) {
            System.out.println("❌ No valid auth header or already authenticated");
            filterChain.doFilter(request, response);
            return;
        }

        String token = authorization.replace("Bearer ", "");
        System.out.println("🔑 Extracted token: " + token.substring(0, Math.min(30, token.length())) + "...");

        try {
            // 1. Токенни тасдиқлаш ва Claims'ни олиш
            Jws<Claims> claimsJws = jwtService.extractJwtToken(token);
            String userEmail = claimsJws.getBody().getSubject(); // Email (Username)
            System.out.println("👤 Token subject (email): " + userEmail);

            if (userEmail != null) {
                // 2. UserDetailsService орқали UserDetails'ни юклаш
                UserDetails userDetails = userDetailsService.loadUserByUsername(userEmail);
                System.out.println("✅ User loaded from DB: " + userDetails.getUsername());

                // 3. Агар токен ҳақиқий бўлса, Context'ни ўрнатамиз
                if (isTokenValid(claimsJws, userDetails)) {
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            userDetails, // 👈 Principal UserDetails (User Entity)
                            null,
                            userDetails.getAuthorities()
                    );
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // Context'ни ўрнатиш
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    System.out.println("✅ Authentication set in SecurityContext");
                } else {
                    System.out.println("❌ Token validation failed");
                }
            }
        } catch (Exception e) {
            // Токен нотўғри ёки муддати ўтган бўлса, Context ўрнатилмайди
            System.out.println("❌ JWT Validation Error: " + e.getClass().getName() + " - " + e.getMessage());
            e.printStackTrace();
        }

        filterChain.doFilter(request, response);
    }

    private boolean isPublicEndpoint(String uri) {
        return uri.startsWith("/api/auth/") ||
               uri.startsWith("/api/countries") ||
               uri.startsWith("/api/delivery-zones") ||
               uri.startsWith("/api/pickup-locations") ||
               uri.startsWith("/api/categories") ||
               uri.startsWith("/swagger-ui/") ||
               uri.startsWith("/v3/api-docs");
    }

    // 💡 JwtService'даги isTokenValid логикасини Filter'га қўшиш ёки JwtService'дан чақириш керак
    private boolean isTokenValid(Jws<Claims> claimsJws, UserDetails userDetails) {
        // Ҳозирча фақат муддатини текширамиз, чунки extractJwtToken муддати ўтган бўлса Exception ташлайди
        return claimsJws.getBody().getExpiration().after(new Date()) &&
                claimsJws.getBody().getSubject().equals(userDetails.getUsername());
    }
}