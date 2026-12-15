package com.otel.yonetim.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    private String normalizeRole(String raw) {
        String s = raw.trim().toUpperCase(Locale.ROOT)
                .replace("İ", "I")
                .replace("I", "I")
                .replace("Ş", "S")
                .replace("Ğ", "G")
                .replace("Ü", "U")
                .replace("Ö", "O")
                .replace("Ç", "C");
        return s.startsWith("ROLE_") ? s : "ROLE_" + s;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7).trim();
            try {
                Claims claims = jwtService.claimsCoz(token);
                String eposta = claims.getSubject();
                Object rolObj = claims.get("rol");
                if (eposta != null && rolObj != null && !rolObj.toString().trim().isEmpty()) {
                    String yetki = normalizeRole(rolObj.toString());
                    UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(eposta, null, List.of(new SimpleGrantedAuthority(yetki)));
                    auth.setDetails(request);
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            } catch (Exception ex) {
                SecurityContextHolder.clearContext();
            }
        }
        filterChain.doFilter(request, response);
    }
}
