package com.iub.posweb.service

import com.iub.posweb.dto.CompraRequest
import com.iub.posweb.dto.CompraEstadoRequest
import com.iub.posweb.exception.ConflictoNegocioException
import com.iub.posweb.exception.RecursoNoEncontradoException
import com.iub.posweb.model.Compra
import com.iub.posweb.model.CompraEstado
import com.iub.posweb.model.DetalleCompra
import com.iub.posweb.repository.CompraRepository
import com.iub.posweb.repository.InventarioRepository
import com.iub.posweb.repository.ProductoRepository
import com.iub.posweb.repository.ProveedorRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

@Service
class CompraService(
    private val compraRepository: CompraRepository,
    private val proveedorRepository: ProveedorRepository,
    private val productoRepository: ProductoRepository,
    private val inventarioRepository: InventarioRepository
) {
    fun listar(): List<Compra> = compraRepository.findAll()

    fun obtenerPorId(id: Long): Compra =
        compraRepository.findById(id)
            .orElseThrow { RecursoNoEncontradoException("Compra no encontrada con id: $id") }

    fun listarPorProveedor(proveedorId: Long): List<Compra> =
        compraRepository.findByProveedorId(proveedorId)

    fun listarPorEstado(estado: CompraEstado): List<Compra> =
        compraRepository.findByEstado(estado)

    @Transactional
    fun crear(request: CompraRequest): Compra {
        val proveedor = proveedorRepository.findById(request.proveedorId)
            .orElseThrow { RecursoNoEncontradoException("Proveedor no encontrado con id: ${request.proveedorId}") }

        if (request.detalles.isEmpty()) {
            throw ConflictoNegocioException("La compra debe tener al menos un detalle")
        }

        val compra = Compra().apply {
            this.proveedor = proveedor
            this.notas = request.notas
            this.estado = CompraEstado.PENDIENTE
        }

        val detalles = request.detalles.map { detReq ->
            val producto = productoRepository.findById(detReq.productoId)
                .orElseThrow { RecursoNoEncontradoException("Producto no encontrado con id: ${detReq.productoId}") }

            DetalleCompra().apply {
                this.compra = compra
                this.producto = producto
                this.cantidad = detReq.cantidad
                this.precioUnitario = detReq.precioUnitario
                this.subtotal = detReq.precioUnitario.multiply(BigDecimal.valueOf(detReq.cantidad.toLong()))
            }
        }

        compra.detalles.addAll(detalles)
        compra.total = detalles.fold(BigDecimal.ZERO) { acc, d -> acc.add(d.subtotal) }

        return compraRepository.save(compra)
    }

    @Transactional
    fun cambiarEstado(id: Long, request: CompraEstadoRequest): Compra {
        val compra = obtenerPorId(id)
        val nuevoEstado = try {
            CompraEstado.valueOf(request.estado)
        } catch (e: IllegalArgumentException) {
            throw ConflictoNegocioException("Estado inválido: ${request.estado}. Use PENDIENTE, RECIBIDA o CANCELADA")
        }

        val transiciones = mapOf(
            CompraEstado.PENDIENTE to setOf(CompraEstado.RECIBIDA, CompraEstado.CANCELADA),
            CompraEstado.RECIBIDA to emptySet(),
            CompraEstado.CANCELADA to emptySet()
        )

        if (nuevoEstado != compra.estado && nuevoEstado !in transiciones.getValue(compra.estado)) {
            throw ConflictoNegocioException(
                "Transición no permitida de ${compra.estado} a $nuevoEstado en la compra ${id}"
            )
        }

        if (nuevoEstado == CompraEstado.RECIBIDA && compra.estado == CompraEstado.PENDIENTE) {
            compra.detalles.forEach { detalle ->
                val producto = detalle.producto ?: return@forEach
                val cantidad = detalle.cantidad.toLong()

                producto.stock += cantidad.toInt()
                productoRepository.save(producto)

                val inventario = inventarioRepository.findByProductoId(producto.id!!)
                if (inventario != null) {
                    inventario.cantidad = inventario.cantidad.add(BigDecimal.valueOf(cantidad))
                    inventarioRepository.save(inventario)
                }
            }
        }

        compra.estado = nuevoEstado
        return compraRepository.save(compra)
    }

    @Transactional
    fun eliminar(id: Long) {
        val compra = obtenerPorId(id)
        if (compra.estado == CompraEstado.RECIBIDA) {
            throw ConflictoNegocioException("No se puede eliminar una compra ya recibida")
        }
        compraRepository.delete(compra)
    }
}
