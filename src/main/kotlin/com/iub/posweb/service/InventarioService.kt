package com.iub.posweb.service

import com.iub.posweb.dto.InventarioRequest
import com.iub.posweb.dto.MovimientoInventarioRequest
import com.iub.posweb.model.Inventario
import com.iub.posweb.model.MovimientoInventario
import com.iub.posweb.model.TipoMovimiento
import com.iub.posweb.repository.InventarioRepository
import com.iub.posweb.repository.MovimientoInventarioRepository
import com.iub.posweb.repository.ProductoRepository
import com.iub.posweb.repository.UsuarioRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

@Service
class InventarioService(
    private val repository: InventarioRepository,
    private val movimientoRepository: MovimientoInventarioRepository,
    private val productoRepository: ProductoRepository,
    private val usuarioRepository: UsuarioRepository
) {
    fun listar(): List<Inventario> = repository.findAll()

    fun obtenerPorId(id: Long): Inventario =
        repository.findById(id).orElseThrow { RuntimeException("Inventario no encontrado con id: $id") }

    fun obtenerPorProductoId(productoId: Long): Inventario? =
        repository.findByProductoId(productoId)

    fun listarBajoStock(): List<Inventario> =
        repository.findByCantidadLessThanEqual(BigDecimal.ZERO)

    @Transactional
    fun crear(request: InventarioRequest): Inventario {
        val producto = productoRepository.findById(request.productoId)
            .orElseThrow { RuntimeException("Producto no encontrado") }
        val existente = repository.findByProductoId(request.productoId)
        if (existente != null) {
            throw RuntimeException("El producto ya tiene registro de inventario")
        }
        val inventario = Inventario().apply {
            this.producto = producto
            this.cantidad = request.cantidad
            this.cantidadMinima = request.cantidadMinima
        }
        return repository.save(inventario)
    }

    @Transactional
    fun actualizarStock(id: Long, cantidad: BigDecimal): Inventario {
        val inventario = obtenerPorId(id)
        inventario.cantidad = cantidad
        return repository.save(inventario)
    }

    @Transactional
    fun registrarMovimiento(request: MovimientoInventarioRequest): MovimientoInventario {
        val inventario = obtenerPorId(request.inventarioId)
        val usuario = request.usuarioId?.let {
            usuarioRepository.findById(it).orElseThrow { RuntimeException("Usuario no encontrado") }
        }

        val movimiento = MovimientoInventario().apply {
            this.inventario = inventario
            this.tipo = request.tipo
            this.cantidad = request.cantidad
            this.motivo = request.motivo
            this.usuario = usuario
        }

        when (request.tipo) {
            TipoMovimiento.ENTRADA -> inventario.cantidad = inventario.cantidad.add(request.cantidad)
            TipoMovimiento.SALIDA -> inventario.cantidad = inventario.cantidad.subtract(request.cantidad)
            TipoMovimiento.AJUSTE -> inventario.cantidad = request.cantidad
        }
        repository.save(inventario)

        return movimientoRepository.save(movimiento)
    }
}
