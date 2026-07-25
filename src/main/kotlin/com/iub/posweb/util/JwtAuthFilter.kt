package com.iub.posweb.util

import com.iub.posweb.repository.UsuarioRepository
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtAuthFilter(
    private val jwtUtil: JwtUtil,
    private val usuarioRepository: UsuarioRepository
) : OncePerRequestFilter() {

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val authHeader = request.getHeader("Authorization")

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            val token = authHeader.substring(7)
            if (jwtUtil.isTokenValid(token)) {
                val email = jwtUtil.extractEmail(token)
                val usuarioId = jwtUtil.extractUsuarioId(token)
                val rol = jwtUtil.extractRol(token)
                val usuario = usuarioRepository.findById(usuarioId)

                if (usuario.isPresent && usuario.get().activo && usuario.get().email == email) {
                    val authorities = listOf(SimpleGrantedAuthority("ROLE_$rol"))
                    val auth = UsernamePasswordAuthenticationToken(
                        usuario.get(), null, authorities
                    )
                    SecurityContextHolder.getContext().authentication = auth
                }
            }
        }

        filterChain.doFilter(request, response)
    }
}
