package com.iub.posweb.controller

import com.iub.posweb.dto.CategoriaRequest
import com.iub.posweb.dto.CategoriaResponse
import com.iub.posweb.service.CategoriaService
import com.iub.posweb.model.Categoria
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/categorias")
class CategoriaController(
    private val service: CategoriaService
) {
    @GetMapping
    fun listar(): ResponseEntity<List<CategoriaResponse>> {
        val categorias = service.listar().map { toResponse(it) }
        return ResponseEntity.ok(categorias)
    }

    @GetMapping("/{id}")
    fun obtener(@PathVariable id: Long): ResponseEntity<CategoriaResponse> {
        val categoria = service.obtenerPorId(id)
        return ResponseEntity.ok(toResponse(categoria))
    }

    @PostMapping
    fun crear(@Valid @RequestBody request: CategoriaRequest): ResponseEntity<CategoriaResponse> {
        val categoria = service.crear(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(categoria))
    }

    @PutMapping("/{id}")
    fun actualizar(@PathVariable id: Long, @Valid @RequestBody request: CategoriaRequest): ResponseEntity<CategoriaResponse> {
        val categoria = service.actualizar(id, request)
        return ResponseEntity.ok(toResponse(categoria))
    }

    @DeleteMapping("/{id}")
    fun eliminar(@PathVariable id: Long): ResponseEntity<Void> {
        service.eliminar(id)
        return ResponseEntity.noContent().build()
    }

    private fun toResponse(c: Categoria) = CategoriaResponse(
        id = c.id,
        nombre = c.nombre,
        descripcion = c.descripcion
    )
}
