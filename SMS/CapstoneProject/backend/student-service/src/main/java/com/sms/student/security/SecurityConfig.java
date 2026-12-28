package com.sms.student.security;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.*;
import org.springframework.web.filter.OncePerRequestFilter;
@Configuration
@org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
public class SecurityConfig {
    @Bean
    BCryptPasswordEncoder encoder() {
        return new BCryptPasswordEncoder();
    }
    @Bean
    SecurityFilterChain chain(HttpSecurity h, @Value("${jwt.secret}") String k) throws Exception {
        var f = new OncePerRequestFilter() {
            protected void doFilterInternal(HttpServletRequest q, HttpServletResponse r, FilterChain c) throws ServletException, IOException {
                var t = q.getHeader("Authorization");
                if (t != null && t.startsWith("Bearer ")) {
                    try {
                        var p = Jwts.parser().verifyWith(Keys.hmacShaKeyFor(k.getBytes())).build().parseSignedClaims(t.substring(7)).getPayload();
                        var a = List.of(new SimpleGrantedAuthority("ROLE_" + p.get("role")));
                        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(p.getSubject(), null, a));
                    } catch (JwtException e) {
                        SecurityContextHolder.clearContext();
                    }
                }
                c.doFilter(q, r);
            }
        };
        var c = new CorsConfiguration().applyPermitDefaultValues();
        c.setAllowedOrigins(List.of("http://localhost:5173"));
        c.setAllowedMethods(List.of("GET", "POST", "OPTIONS", "PUT", "DELETE"));
        var src = new UrlBasedCorsConfigurationSource();
        src.registerCorsConfiguration("/**", c);
        return h.csrf(x -> x.disable()).cors(x -> x.configurationSource(src))
            .authorizeHttpRequests(x -> x.requestMatchers(HttpMethod.POST,"/api/students").permitAll().requestMatchers("/error").permitAll().anyRequest().authenticated())
            .addFilterBefore(f, UsernamePasswordAuthenticationFilter.class).build();
    }
}
