package com.iub.posweb.service

import com.iub.posweb.dto.UsuarioRequest
import com.iub.posweb.exception.ConflictoNegocioException
import com.iub.posweb.exception.RecursoNoEncontradoException
import com.iub.posweb.model.RolUsuario
import com.iub.posweb.model.Usuario
import com.iub.posweb.repository.UsuarioRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

@Service
class UsuarioService(
    private val repository: UsuarioRepository,
    private val passwordEncoder: PasswordEncoder
) {
    fun listar(): List<Usuario> = repository.findAll()

    fun obtenerPorId(id: Long): Usuario =
        repository.findById(id)
            .orElseThrow { RecursoNoEncontradoException("Usuario no encontrado con id: $id") }

    fun crear(request: UsuarioRequest): Usuario {
        if (repository.existsByEmail(request.email)) {
            throw ConflictoNegocioException("El email ${request.email} ya está registrado")
        }
        val usuario = Usuario().apply {
            nombre = request.nombre
            email = request.email
            password = passwordEncoder.encode(request.password)
            rol = request.rol
        }
        return repository.save(usuario)
    }

    fun actualizar(id: Long, request: UsuarioRequest): Usuario {
        val usuario = obtenerPorId(id)
        usuario.apply {
            nombre = request.nombre
            email = request.email
            if (request.password.isNotBlank()) {
                password = passwordEncoder.encode(request.password)
            }
            rol = request.rol
        }
        return repository.save(usuario)
    }

    fun eliminar(id: Long) {
        val usuario = obtenerPorId(id)
        repository.delete(usuario)
    }

    fun toggleActivo(id: Long): Usuario {
        val usuario = obtenerPorId(id)
        usuario.activo = !usuario.activo
        return repository.save(usuario)
    }
}
