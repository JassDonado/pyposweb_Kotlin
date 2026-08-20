package com.iub.posweb.controller

import com.iub.posweb.dto.ProductoRequest
import com.iub.posweb.dto.ProductoResponse
import com.iub.posweb.service.ProductoService
import com.iub.posweb.repository.InventarioRepository
import com.iub.posweb.model.Producto
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/productos")
class ProductoController(
    private val service: ProductoService,
    private val inventarioRepository: InventarioRepository
) {
    @GetMapping
    fun listar(@RequestParam(required = false) activos: Boolean?): ResponseEntity<List<ProductoResponse>> {
        val productos = if (activos == true) service.listarActivos() else service.listar()
        return ResponseEntity.ok(productos.map { toResponse(it) })
    }

    @GetMapping("/proveedor/{proveedorId}")
    fun listarPorProveedor(@PathVariable proveedorId: Long): ResponseEntity<List<ProductoResponse>> {
        val productos = inventarioRepository.productosPorProveedor(proveedorId)
        return ResponseEntity.ok(productos.map { toResponse(it) })
    }

    @GetMapping("/{id}")
    fun obtener(@PathVariable id: Long): ResponseEntity<ProductoResponse> {
        val producto = service.obtenerPorId(id)
        return ResponseEntity.ok(toResponse(producto))
    }

    @GetMapping("/categoria/{categoriaId}")
    fun listarPorCategoria(@PathVariable categoriaId: Long): ResponseEntity<List<ProductoResponse>> {
        val productos = service.listarPorCategoria(categoriaId)
        return ResponseEntity.ok(productos.map { toResponse(it) })
    }

    @PostMapping
    fun crear(@Valid @RequestBody request: ProductoRequest): ResponseEntity<ProductoResponse> {
        val producto = service.crear(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(producto))
    }

    @PutMapping("/{id}")
    fun actualizar(@PathVariable id: Long, @Valid @RequestBody request: ProductoRequest): ResponseEntity<ProductoResponse> {
        val producto = service.actualizar(id, request)
        return ResponseEntity.ok(toResponse(producto))
    }

    @DeleteMapping("/{id}")
    fun eliminar(@PathVariable id: Long): ResponseEntity<Void> {
        service.eliminar(id)
        return ResponseEntity.noContent().build()
    }

    @PatchMapping("/{id}/estado")
    fun toggleActivo(@PathVariable id: Long): ResponseEntity<ProductoResponse> {
        val producto = service.toggleActivo(id)
        return ResponseEntity.ok(toResponse(producto))
    }

    @PatchMapping("/{id}/stock")
    fun actualizarStock(@PathVariable id: Long, @RequestBody stock: Int): ResponseEntity<ProductoResponse> {
        val producto = service.actualizarStock(id, stock)
        return ResponseEntity.ok(toResponse(producto))
    }

    private fun toResponse(p: Producto) = ProductoResponse(
        id = p.id,
        nombre = p.nombre,
        descripcion = p.descripcion,
        precio = p.precio,
        stock = p.stock,
        categoriaId = p.categoria?.id,
        categoriaNombre = p.categoria?.nombre,
        activo = p.activo
    )
}
