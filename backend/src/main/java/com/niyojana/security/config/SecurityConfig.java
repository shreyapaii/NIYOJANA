package com.niyojana.security.config;

import com.niyojana.security.jwt.CustomAccessDeniedHandler;
import com.niyojana.security.jwt.JwtAuthenticationEntryPoint;
import com.niyojana.security.jwt.JwtAuthenticationFilter;
import com.niyojana.security.tenant.TenantContextFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Spring Security 6 Baseline Configuration for NIYOJANA.
 * 
 * Provides:
 * - BCrypt password encoder with configurable cost factor.
 * - Stateless session policy (no HTTP session state created).
 * - JWT Authentication Filter inserted before UsernamePasswordAuthenticationFilter.
 * - Granular public access: login, refresh, logout, and health.
 * - Protected endpoints enforced with JwtAuthenticationEntryPoint (401) and CustomAccessDeniedHandler (403).
 * - Externalized CORS allowed-origins configuration.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final int bcryptCost;
    private final List<String> allowedOrigins;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final TenantContextFilter tenantContextFilter;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final CustomAccessDeniedHandler customAccessDeniedHandler;

    public SecurityConfig(
            @Value("${security.bcrypt.cost:12}") int bcryptCost,
            @Value("${security.cors.allowed-origins:http://localhost:5173,http://127.0.0.1:5173}") String allowedOriginsStr,
            JwtAuthenticationFilter jwtAuthenticationFilter,
            TenantContextFilter tenantContextFilter,
            JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint,
            CustomAccessDeniedHandler customAccessDeniedHandler) {
        this.bcryptCost = Math.max(4, Math.min(31, bcryptCost));
        this.allowedOrigins = Arrays.stream(allowedOriginsStr.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.tenantContextFilter = tenantContextFilter;
        this.jwtAuthenticationEntryPoint = jwtAuthenticationEntryPoint;
        this.customAccessDeniedHandler = customAccessDeniedHandler;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(bcryptCost);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable) // Stateless REST API using Bearer tokens and SameSite cookies
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                        .accessDeniedHandler(customAccessDeniedHandler)
                )
                .authorizeHttpRequests(auth -> auth
                        // 1. Public Authentication and System Endpoints
                        .requestMatchers(
                                "/api/v1/auth/login",
                                "/api/v1/auth/refresh",
                                "/api/v1/auth/logout",
                                "/api/v1/auth/refresh/logout",
                                "/api/v1/health/**",
                                "/error"
                        ).permitAll()

                        // 2. Authenticated Profile & Credential Management
                        .requestMatchers(
                                "/api/v1/auth/me",
                                "/api/v1/auth/change-password"
                        ).authenticated()

                        // 3. Global Platform Administration (Super Admin only)
                        .requestMatchers("/api/v1/global/**").hasRole("SUPER_ADMIN")

                        // 4. Institution Infrastructure Management
                        // Mutation: SUPER_ADMIN only
                        .requestMatchers(HttpMethod.POST, "/api/v1/institutions/**").hasRole("SUPER_ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/institutions/**").hasRole("SUPER_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/institutions/**").hasRole("SUPER_ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/institutions/**").hasRole("SUPER_ADMIN")
                        // Inspection: SUPER_ADMIN and INSTITUTION_ADMIN
                        .requestMatchers(HttpMethod.GET, "/api/v1/institutions/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN")

                        // 5. Education Workspace
                        // Educational infrastructure mutations: SUPER_ADMIN and INSTITUTION_ADMIN
                        .requestMatchers(HttpMethod.POST, "/api/v1/education/classes/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/education/classes/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/education/classes/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/education/rooms/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/education/rooms/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/education/rooms/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/education/subjects/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/education/subjects/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/education/subjects/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/education/teachers/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/education/teachers/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/education/teachers/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/education/timeslots/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/education/timeslots/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/education/timeslots/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/education/constraints/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN", "TEACHER")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/education/constraints/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/education/constraints/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN")

                        // Timetable generation & publishing: SUPER_ADMIN and INSTITUTION_ADMIN
                        .requestMatchers(HttpMethod.POST, "/api/v1/timetables/generate").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/timetables/*/publish").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/timetables/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN", "TEACHER", "STUDENT")

                        // Educational catalog & schedule inspection: SUPER_ADMIN, INSTITUTION_ADMIN, TEACHER, STUDENT
                        .requestMatchers(HttpMethod.GET, "/api/v1/education/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN", "TEACHER", "STUDENT")

                        // 6. Transport Workspace
                        // Fleet & route mutations: SUPER_ADMIN, INSTITUTION_ADMIN, TRANSPORT_COORDINATOR
                        .requestMatchers(HttpMethod.POST, "/api/v1/transport/routes/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN", "TRANSPORT_COORDINATOR")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/transport/routes/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN", "TRANSPORT_COORDINATOR")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/transport/routes/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN", "TRANSPORT_COORDINATOR")
                        .requestMatchers(HttpMethod.POST, "/api/v1/transport/vehicles/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN", "TRANSPORT_COORDINATOR")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/transport/vehicles/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN", "TRANSPORT_COORDINATOR")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/transport/vehicles/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN", "TRANSPORT_COORDINATOR")
                        .requestMatchers(HttpMethod.POST, "/api/v1/transport/drivers/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN", "TRANSPORT_COORDINATOR")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/transport/drivers/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN", "TRANSPORT_COORDINATOR")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/transport/drivers/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN", "TRANSPORT_COORDINATOR")
                        .requestMatchers(HttpMethod.POST, "/api/v1/transport/schedules/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN", "TRANSPORT_COORDINATOR")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/transport/schedules/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN", "TRANSPORT_COORDINATOR")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/transport/schedules/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN", "TRANSPORT_COORDINATOR")
                        // Fleet & route inspection:
                        // Transport schedules: SUPER_ADMIN, INSTITUTION_ADMIN, TRANSPORT_COORDINATOR, DRIVER, STUDENT
                        .requestMatchers(HttpMethod.GET, "/api/v1/transport/schedules/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN", "TRANSPORT_COORDINATOR", "DRIVER", "STUDENT")
                        // Routes inspection: SUPER_ADMIN, INSTITUTION_ADMIN, TRANSPORT_COORDINATOR, DRIVER
                        .requestMatchers(HttpMethod.GET, "/api/v1/transport/routes/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN", "TRANSPORT_COORDINATOR", "DRIVER")
                        // Vehicles inspection: SUPER_ADMIN, INSTITUTION_ADMIN, TRANSPORT_COORDINATOR
                        .requestMatchers(HttpMethod.GET, "/api/v1/transport/vehicles/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN", "TRANSPORT_COORDINATOR")
                        // Drivers inspection: SUPER_ADMIN, INSTITUTION_ADMIN, TRANSPORT_COORDINATOR, DRIVER
                        .requestMatchers(HttpMethod.GET, "/api/v1/transport/drivers/**").hasAnyRole("SUPER_ADMIN", "INSTITUTION_ADMIN", "TRANSPORT_COORDINATOR", "DRIVER")

                        // 7. Personal Workspace (Strictly isolated by userId ownership across all 6 authenticated roles)
                        .requestMatchers("/api/v1/personal/events/**").authenticated()

                        // 8. Default Zero-Trust Fallback
                        .anyRequest().denyAll()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterAfter(tenantContextFilter, JwtAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(allowedOrigins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
