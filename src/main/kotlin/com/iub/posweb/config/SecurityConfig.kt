package com.iub.posweb.config

import com.iub.posweb.util.JwtAuthFilter
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
class SecurityConfig(
    private val jwtAuthFilter: JwtAuthFilter
) {
    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .csrf { it.disable() }
            .cors { }
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .authorizeHttpRequests {
                it
                    .requestMatchers("/api/auth/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/productos/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/categorias/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/mesas/**").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/productos/**").hasAnyRole("ADMIN", "CAJERO")
                    .requestMatchers(HttpMethod.PUT, "/api/productos/**").hasAnyRole("ADMIN", "CAJERO")
                    .requestMatchers(HttpMethod.DELETE, "/api/productos/**").hasAnyRole("ADMIN", "CAJERO")
                    .requestMatchers(HttpMethod.PATCH, "/api/productos/**").hasAnyRole("ADMIN", "CAJERO")
                    .requestMatchers(HttpMethod.POST, "/api/categorias/**").hasAnyRole("ADMIN", "CAJERO")
                    .requestMatchers(HttpMethod.PUT, "/api/categorias/**").hasAnyRole("ADMIN", "CAJERO")
                    .requestMatchers(HttpMethod.DELETE, "/api/categorias/**").hasAnyRole("ADMIN", "CAJERO")
                    .requestMatchers(HttpMethod.POST, "/api/mesas/**").hasAnyRole("ADMIN", "CAJERO")
                    .requestMatchers(HttpMethod.PUT, "/api/mesas/**").hasAnyRole("ADMIN", "CAJERO")
                    .requestMatchers(HttpMethod.DELETE, "/api/mesas/**").hasAnyRole("ADMIN", "CAJERO")
                    .requestMatchers(HttpMethod.PATCH, "/api/mesas/**").hasAnyRole("ADMIN", "CAJERO")
                    .requestMatchers("/api/usuarios/**").hasRole("ADMIN")
                    .requestMatchers("/api/inventario/**").hasAnyRole("ADMIN", "CAJERO")
                    .requestMatchers("/api/reportes/**").hasAnyRole("ADMIN", "CAJERO")
                    .anyRequest().authenticated()
            }
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter::class.java)
        return http.build()
    }

    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()
}
