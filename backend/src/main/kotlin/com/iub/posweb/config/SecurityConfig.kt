package com.iub.posweb.config

import com.iub.posweb.util.JwtAuthFilter
import jakarta.servlet.http.HttpServletResponse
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
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.CorsConfigurationSource
import org.springframework.web.cors.UrlBasedCorsConfigurationSource
import java.time.LocalDateTime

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
                    // Preflight CORS: deben pasar siempre para que el frontend pueda autenticarse
                    .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                    // Documentación Swagger/OpenAPI (solo lectura de documentación; NO expone datos)
                    .requestMatchers("/swagger-ui/**", "/swagger-ui.html").permitAll()
                    .requestMatchers("/v3/api-docs/**", "/v3/api-docs").permitAll()

                    // Rutas públicas
                    .requestMatchers("/api/auth/login").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/productos/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/categorias/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/mesas/**").permitAll()

                    // Solo ADMIN: gestión de catálogo, usuarios, proveedores, inventario y reportes
                    .requestMatchers("/api/auth/register").hasRole("ADMIN")
                    .requestMatchers("/api/usuarios/**").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.POST, "/api/productos/**").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.PUT, "/api/productos/**").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.DELETE, "/api/productos/**").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.PATCH, "/api/productos/**").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.POST, "/api/categorias/**").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.PUT, "/api/categorias/**").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.DELETE, "/api/categorias/**").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.POST, "/api/mesas/**").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.PUT, "/api/mesas/**").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.DELETE, "/api/mesas/**").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.DELETE, "/api/clientes/**").hasRole("ADMIN")
                    .requestMatchers("/api/proveedores/**").hasRole("ADMIN")
                    .requestMatchers("/api/compras/**").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.POST, "/api/inventario/**").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.PUT, "/api/inventario/**").hasRole("ADMIN")
                    .requestMatchers("/api/reportes/**").hasRole("ADMIN")

                    // Personal operativo (CAJERO / MESERO): ventas, mesas y consultas
                    .requestMatchers(HttpMethod.PATCH, "/api/mesas/**").hasAnyRole("ADMIN", "CAJERO", "MESERO")
                    .requestMatchers("/api/clientes/**").hasAnyRole("ADMIN", "CAJERO", "MESERO")
                    .requestMatchers("/api/pedidos/**").hasAnyRole("ADMIN", "CAJERO", "MESERO")
                    .requestMatchers("/api/cocina/**").hasAnyRole("ADMIN", "CAJERO", "MESERO")

                    // Facturación: la emite cajero o administrador, no el mesero.
                    // La anulación (cambio de estado) es exclusiva del administrador.
                    .requestMatchers(HttpMethod.PATCH, "/api/facturas/{id}/estado").hasRole("ADMIN")
                    .requestMatchers("/api/facturas/**").hasAnyRole("ADMIN", "CAJERO")

                    // Inventario: solo administrador y cajero pueden consultarlo
                    .requestMatchers(HttpMethod.GET, "/api/inventario/**").hasAnyRole("ADMIN", "CAJERO")

                    .anyRequest().authenticated()
            }
            .exceptionHandling {
                it
                    .authenticationEntryPoint { _, response, _ ->
                        response.status = HttpServletResponse.SC_UNAUTHORIZED
                        response.contentType = "application/json;charset=UTF-8"
                        response.writer.write("""{"mensaje":"No autenticado. Token requerido","timestamp":"${LocalDateTime.now()}"}""")
                    }
                    .accessDeniedHandler { _, response, _ ->
                        response.status = HttpServletResponse.SC_FORBIDDEN
                        response.contentType = "application/json;charset=UTF-8"
                        response.writer.write("""{"mensaje":"Acceso denegado. No tienes permisos para esta operación","timestamp":"${LocalDateTime.now()}"}""")
                    }
            }
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter::class.java)
        return http.build()
    }

    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()
    @Bean
    fun corsConfigurationSource(): CorsConfigurationSource {
        val configuration = CorsConfiguration()

        configuration.allowedOrigins = listOf("http://localhost:5173")

        configuration.allowedMethods = listOf(
            "GET",
            "POST",
            "PUT",
            "DELETE",
            "PATCH",
            "OPTIONS"
        )

        configuration.allowedHeaders = listOf("*")

        val source = UrlBasedCorsConfigurationSource()
        source.registerCorsConfiguration("/**", configuration)

        return source
    }
}
