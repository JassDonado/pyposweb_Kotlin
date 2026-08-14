package com.iub.posweb.controller

import com.iub.posweb.dto.UsuarioRequest
import com.iub.posweb.dto.UsuarioResponse
import com.iub.posweb.exception.ConflictoNegocioException
import com.iub.posweb.service.UsuarioService
import com.iub.posweb.model.Usuario
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/usuarios")
class UsuarioController(
    private val service: UsuarioService
) {
    @GetMapping
    fun listar(): ResponseEntity<List<UsuarioResponse>> {
        val usuarios = service.listar().map { toResponse(it) }
        return ResponseEntity.ok(usuarios)
    }

    @GetMapping("/{id}")
    fun obtener(@PathVariable id: Long): ResponseEntity<UsuarioResponse> {
        val usuario = service.obtenerPorId(id)
        return ResponseEntity.ok(toResponse(usuario))
    }

    @PostMapping
    fun crear(@Valid @RequestBody request: UsuarioRequest): ResponseEntity<UsuarioResponse> {
        val usuario = service.crear(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(usuario))
    }

    @PutMapping("/{id}")
    fun actualizar(
        @PathVariable id: Long,
        @Valid @RequestBody request: UsuarioRequest,
        authentication: Authentication
    ): ResponseEntity<UsuarioResponse> {
        val actual = authentication.principal as Usuario
        if (id == actual.id && request.rol != actual.rol) {
            throw ConflictoNegocioException("No puedes cambiar tu propio rol de usuario")
        }
        val usuario = service.actualizar(id, request)
        return ResponseEntity.ok(toResponse(usuario))
    }

    @DeleteMapping("/{id}")
    fun eliminar(@PathVariable id: Long, authentication: Authentication): ResponseEntity<Void> {
        val actual = authentication.principal as Usuario
        if (id == actual.id) {
            throw ConflictoNegocioException("No puedes eliminar tu propio usuario")
        }
        service.eliminar(id)
        return ResponseEntity.noContent().build()
    }

    @PatchMapping("/{id}/estado")
    fun toggleActivo(@PathVariable id: Long, authentication: Authentication): ResponseEntity<UsuarioResponse> {
        val actual = authentication.principal as Usuario
        if (id == actual.id) {
            throw ConflictoNegocioException("No puedes desactivar tu propio usuario")
        }
        val usuario = service.toggleActivo(id)
        return ResponseEntity.ok(toResponse(usuario))
    }

    private fun toResponse(u: Usuario) = UsuarioResponse(
        id = u.id,
        nombre = u.nombre,
        email = u.email,
        rol = u.rol.name,
        activo = u.activo
    )
}
