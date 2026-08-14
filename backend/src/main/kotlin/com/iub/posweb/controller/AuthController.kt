package com.iub.posweb.controller

import com.iub.posweb.dto.LoginRequest
import com.iub.posweb.dto.LoginResponse
import com.iub.posweb.dto.RegisterRequest
import com.iub.posweb.exception.ConflictoNegocioException
import com.iub.posweb.model.RolUsuario
import com.iub.posweb.util.JwtUtil
import com.iub.posweb.model.Usuario
import com.iub.posweb.repository.UsuarioRepository
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val usuarioRepository: UsuarioRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtUtil: JwtUtil
) {
    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequest): ResponseEntity<LoginResponse> {
        val usuario = usuarioRepository.findByEmail(request.email)
            .orElseThrow { ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas") }

        if (!usuario.activo) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "El usuario está inactivo. Contacta al administrador.")
        }

        if (!passwordEncoder.matches(request.password, usuario.password)) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas")
        }

        val token = jwtUtil.generateToken(usuario.id!!, usuario.email, usuario.rol.name)
        return ResponseEntity.ok(
            LoginResponse(
                token = token,
                usuarioId = usuario.id,
                nombre = usuario.nombre,
                email = usuario.email,
                rol = usuario.rol.name
            )
        )
    }

    @PostMapping("/register")
    fun register(@Valid @RequestBody request: RegisterRequest): ResponseEntity<LoginResponse> {
        if (usuarioRepository.existsByEmail(request.email)) {
            throw ConflictoNegocioException("El email ${request.email} ya está registrado")
        }

        val usuario = Usuario().apply {
            nombre = request.nombre
            email = request.email
            password = passwordEncoder.encode(request.password)
            rol = RolUsuario.MESERO
        }
        val saved = usuarioRepository.save(usuario)

        val token = jwtUtil.generateToken(saved.id!!, saved.email, saved.rol.name)
        return ResponseEntity.status(HttpStatus.CREATED).body(
            LoginResponse(
                token = token,
                usuarioId = saved.id,
                nombre = saved.nombre,
                email = saved.email,
                rol = saved.rol.name
            )
        )
    }
}
