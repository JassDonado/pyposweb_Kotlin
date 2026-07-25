package com.iub.posweb.service

import com.iub.posweb.dto.PedidoRequest
import com.iub.posweb.dto.DetallePedidoRequest
import com.iub.posweb.model.OrdenCocina
import com.iub.posweb.model.OrdenCocinaEstado
import com.iub.posweb.model.Pedido
import com.iub.posweb.model.DetallePedido
import com.iub.posweb.model.PedidoEstado
import com.iub.posweb.repository.OrdenCocinaRepository
import com.iub.posweb.repository.ClienteRepository
import com.iub.posweb.repository.DetallePedidoRepository
import com.iub.posweb.repository.MesaRepository
import com.iub.posweb.repository.PedidoRepository
import com.iub.posweb.repository.ProductoRepository
import com.iub.posweb.repository.UsuarioRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

@Service
class PedidoService(
    private val repository: PedidoRepository,
    private val detalleRepository: DetallePedidoRepository,
    private val usuarioRepository: UsuarioRepository,
    private val clienteRepository: ClienteRepository,
    private val mesaRepository: MesaRepository,
    private val productoRepository: ProductoRepository,
    private val ordenCocinaRepository: OrdenCocinaRepository
) {
    fun listar(): List<Pedido> = repository.findAll()

    fun listarPorEstado(estado: PedidoEstado): List<Pedido> = repository.findByEstado(estado)

    fun obtenerPorId(id: Long): Pedido =
        repository.findById(id).orElseThrow { RuntimeException("Pedido no encontrado con id: $id") }

    @Transactional
    fun crear(request: PedidoRequest): Pedido {
        val usuario = usuarioRepository.findById(request.usuarioId)
            .orElseThrow { RuntimeException("Usuario no encontrado") }
        val mesa = request.mesaId?.let {
            mesaRepository.findById(it).orElseThrow { RuntimeException("Mesa no encontrada") }
        }
        val cliente = request.clienteId?.let {
            clienteRepository.findById(it).orElseThrow { RuntimeException("Cliente no encontrado") }
        }

        val pedido = Pedido().apply {
            this.usuario = usuario
            this.mesa = mesa
            this.cliente = cliente
            this.nota = request.nota
        }

        var total = BigDecimal.ZERO
        val detalles = request.items.map { item ->
            val producto = productoRepository.findById(item.productoId)
                .orElseThrow { RuntimeException("Producto no encontrado con id: ${item.productoId}") }

            if (producto.stock < item.cantidad) {
                throw RuntimeException("Stock insuficiente para '${producto.nombre}': disponible ${producto.stock}, solicitado ${item.cantidad}")
            }

            producto.stock -= item.cantidad
            productoRepository.save(producto)

            val precioUnitario = producto.precio
            val subtotal = precioUnitario.multiply(BigDecimal.valueOf(item.cantidad.toLong()))
            total = total.add(subtotal)
            DetallePedido().apply {
                this.producto = producto
                this.cantidad = item.cantidad
                this.precioUnitario = precioUnitario
                this.subtotal = subtotal
                this.pedido = pedido
            }
        }
        pedido.detalles.addAll(detalles)
        pedido.total = total

        val saved = repository.save(pedido)

        val ordenCocina = OrdenCocina().apply {
            this.pedido = saved
            this.estado = OrdenCocinaEstado.PENDIENTE
        }
        ordenCocinaRepository.save(ordenCocina)

        return saved
    }

    @Transactional
    fun agregarDetalle(pedidoId: Long, request: DetallePedidoRequest): Pedido {
        val pedido = obtenerPorId(pedidoId)
        if (pedido.estado != PedidoEstado.PENDIENTE) {
            throw RuntimeException("Solo se pueden agregar items a pedidos en estado PENDIENTE")
        }
        val producto = productoRepository.findById(request.productoId)
            .orElseThrow { RuntimeException("Producto no encontrado") }

        if (producto.stock < request.cantidad) {
            throw RuntimeException("Stock insuficiente para '${producto.nombre}': disponible ${producto.stock}, solicitado ${request.cantidad}")
        }

        producto.stock -= request.cantidad
        productoRepository.save(producto)

        val precioUnitario = producto.precio
        val subtotal = precioUnitario.multiply(BigDecimal.valueOf(request.cantidad.toLong()))

        val detalle = DetallePedido().apply {
            this.pedido = pedido
            this.producto = producto
            this.cantidad = request.cantidad
            this.precioUnitario = precioUnitario
            this.subtotal = subtotal
        }
        pedido.detalles.add(detalle)
        pedido.total = pedido.total.add(subtotal)
        return repository.save(pedido)
    }

    @Transactional
    fun eliminarDetalle(pedidoId: Long, detalleId: Long): Pedido {
        val pedido = obtenerPorId(pedidoId)
        if (pedido.estado != PedidoEstado.PENDIENTE) {
            throw RuntimeException("Solo se pueden eliminar items de pedidos en estado PENDIENTE")
        }
        val detalle = detalleRepository.findById(detalleId)
            .orElseThrow { RuntimeException("Detalle no encontrado") }

        pedido.total = pedido.total.subtract(detalle.subtotal)
        val removed = pedido.detalles.removeIf { it.id == detalleId }

        if (removed) {
            val producto = detalle.producto
            if (producto != null) {
                producto.stock += detalle.cantidad
                productoRepository.save(producto)
            }
            detalleRepository.delete(detalle)
        }
        return repository.save(pedido)
    }

    @Transactional
    fun cambiarEstado(id: Long, estado: PedidoEstado): Pedido {
        val pedido = obtenerPorId(id)
        val estadoAnterior = pedido.estado
        pedido.estado = estado

        if (estado == PedidoEstado.CANCELADO && estadoAnterior != PedidoEstado.CANCELADO) {
            devolverStock(pedido)
        }

        if (estado == PedidoEstado.EN_PREPARACION) {
            val orden = ordenCocinaRepository.findByPedidoId(id)
            orden?.estado = OrdenCocinaEstado.EN_PREPARACION
            orden?.let { ordenCocinaRepository.save(it) }
        }

        if (estado == PedidoEstado.LISTO) {
            val orden = ordenCocinaRepository.findByPedidoId(id)
            orden?.estado = OrdenCocinaEstado.LISTO
            orden?.let { ordenCocinaRepository.save(it) }
        }

        return repository.save(pedido)
    }

    @Transactional
    fun eliminar(id: Long) {
        val pedido = obtenerPorId(id)
        devolverStock(pedido)
        ordenCocinaRepository.findByPedidoId(id)?.let { ordenCocinaRepository.delete(it) }
        repository.delete(pedido)
    }

    private fun devolverStock(pedido: Pedido) {
        pedido.detalles.forEach { detalle ->
            val producto = detalle.producto
            if (producto != null) {
                producto.stock += detalle.cantidad
                productoRepository.save(producto)
            }
        }
    }
}
