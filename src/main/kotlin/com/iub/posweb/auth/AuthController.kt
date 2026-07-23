package com.iub.posweb.auth

import com.iub.posweb.security.JwtUtil
import com.iub.posweb.usuario.UsuarioRepository
import org.springframework.http.ResponseEntity
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val usuarioRepository: UsuarioRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtUtil: JwtUtil
) {
    @PostMapping("/login")
    fun login(@RequestBody request: LoginRequest): ResponseEntity<LoginResponse> {
        val usuario = usuarioRepository.findByEmail(request.email)
            .orElseThrow { RuntimeException("Credenciales inválidas") }

        if (!usuario.activo) {
            throw RuntimeException("Usuario inactivo")
        }

        if (!passwordEncoder.matches(request.password, usuario.password)) {
            throw RuntimeException("Credenciales inválidas")
        }

        val token = jwtUtil.generateToken(usuario.id!!, usuario.email, usuario.rol)
        return ResponseEntity.ok(
            LoginResponse(
                token = token,
                usuarioId = usuario.id,
                nombre = usuario.nombre,
                email = usuario.email,
                rol = usuario.rol
            )
        )
    }
}
