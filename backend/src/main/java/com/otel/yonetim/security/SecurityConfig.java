package com.otel.yonetim.security;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.fasterxml.jackson.databind.ObjectMapper;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
      config.setAllowedOrigins(List.of(
        "http://localhost:5500",
        "http://127.0.0.1:5500"
));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
       source.registerCorsConfiguration("/api/**", config);
        return source;
    }

    @Bean
   public SecurityFilterChain filterChain(
        HttpSecurity http,
        ObjectMapper objectMapper) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .exceptionHandling(exception -> exception

    .authenticationEntryPoint((request, response, ex) -> {

        response.setStatus(401);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("WWW-Authenticate", "Bearer");

        objectMapper.writeValue(
                response.getWriter(),
                Map.of(
                        "zaman", LocalDateTime.now(),
                        "status", 401,
                        "hata", "Lütfen giriş yapınız."
                )
        );
    })

    .accessDeniedHandler((request, response, ex) -> {

        response.setStatus(403);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        objectMapper.writeValue(
                response.getWriter(),
                Map.of(
                        "zaman", LocalDateTime.now(),
                        "status", 403,
                        "hata", "Bu işlem için yetkiniz bulunmamaktadır."
                )
        );
    })
)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/error").permitAll()
                        .requestMatchers(
        "/", "/index.html", "/login.html", "/register.html",
        "/css/**", "/js/**", "/assets/**", "/misafir/**",
        "/personel/**", "/yonetim/**", "/favicon.ico"
).permitAll()
                        .requestMatchers("/api/raporlar/**").hasAuthority("ROLE_YONETICI")
                        .requestMatchers(HttpMethod.POST, "/api/rezervasyonlar/*/checkin").hasAnyAuthority("ROLE_RESEPSIYON", "ROLE_YONETICI")


                        .requestMatchers(HttpMethod.GET, "/api/konaklamalar/*/tutar").hasAnyAuthority("ROLE_RESEPSIYON", "ROLE_YONETICI")

                        .requestMatchers(HttpMethod.POST, "/api/konaklamalar/*/checkout").hasAnyAuthority("ROLE_RESEPSIYON", "ROLE_YONETICI")
                        .requestMatchers("/api/view/**").hasAnyAuthority("ROLE_RESEPSIYON", "ROLE_YONETICI")
                        .requestMatchers(HttpMethod.GET, "/api/rezervasyonlar/benim").hasAuthority("ROLE_MISAFIR")
                        .requestMatchers(HttpMethod.GET, "/api/rezervasyonlar").hasAnyAuthority("ROLE_RESEPSIYON", "ROLE_YONETICI")
                        .requestMatchers(HttpMethod.POST, "/api/rezervasyonlar").hasAnyAuthority("ROLE_MISAFIR", "ROLE_RESEPSIYON", "ROLE_YONETICI")
                         .requestMatchers(
        HttpMethod.GET,
        "/api/odalar/**"
)
.hasAnyAuthority(
        "ROLE_MISAFIR",
        "ROLE_RESEPSIYON",
        "ROLE_YONETICI"
)

.requestMatchers("/api/odalar/**")
.hasAuthority("ROLE_YONETICI")
                        .requestMatchers(
        HttpMethod.PUT,
        "/api/rezervasyonlar/*/iptal"
)
.hasAnyAuthority(
        "ROLE_MISAFIR",
        "ROLE_RESEPSIYON",
        "ROLE_YONETICI"
)
.requestMatchers(
        HttpMethod.PUT,
        "/api/rezervasyonlar/*/onayla"
)
.hasAnyAuthority(
        "ROLE_RESEPSIYON",
        "ROLE_YONETICI"
)
.requestMatchers(
        HttpMethod.GET,
        "/api/ek-hizmetler/**"
)
.hasAnyAuthority(
        "ROLE_RESEPSIYON",
        "ROLE_YONETICI"
)

.requestMatchers("/api/ek-hizmetler/**")
.hasAuthority("ROLE_YONETICI")

.requestMatchers("/api/konaklamalar/*/hizmetler")
.hasAnyAuthority(
        "ROLE_RESEPSIYON",
        "ROLE_YONETICI"
)
.requestMatchers(
        HttpMethod.GET,
        "/api/konaklamalar/aktif"
)
.hasAnyAuthority(
        "ROLE_RESEPSIYON",
        "ROLE_YONETICI"
)

.requestMatchers(
        HttpMethod.GET,
        "/api/konaklamalar/gecmisim"
)
.hasAuthority("ROLE_MISAFIR")
.requestMatchers(
        HttpMethod.GET,
        "/api/oda-tipleri/**"
)
.hasAnyAuthority(
        "ROLE_MISAFIR",
        "ROLE_RESEPSIYON",
        "ROLE_YONETICI"
)

.requestMatchers("/api/oda-tipleri/**")
.hasAuthority("ROLE_YONETICI")
.requestMatchers(
        HttpMethod.GET,
        "/api/sezon-fiyatlari/**"
)
.hasAnyAuthority(
        "ROLE_MISAFIR",
        "ROLE_RESEPSIYON",
        "ROLE_YONETICI"
)

.requestMatchers("/api/sezon-fiyatlari/**")
.hasAuthority("ROLE_YONETICI")
.requestMatchers("/api/personeller/**")
.hasAuthority("ROLE_YONETICI")
.requestMatchers("/api/temizlik/**")
.hasAnyAuthority(
        "ROLE_RESEPSIYON",
        "ROLE_YONETICI"
)
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
