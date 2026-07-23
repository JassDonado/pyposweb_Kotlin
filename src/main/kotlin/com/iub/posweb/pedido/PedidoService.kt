package com.iub.posweb.pedido

import com.iub.posweb.cocina.OrdenCocina
import com.iub.posweb.cocina.OrdenCocinaRepository
import com.iub.posweb.cliente.ClienteRepository
import com.iub.posweb.mesa.MesaRepository
import com.iub.posweb.producto.ProductoRepository
import com.iub.posweb.usuario.UsuarioRepository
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

    fun listarPorEstado(estado: String): List<Pedido> = repository.findByEstado(estado)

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
            this.estado = "PENDIENTE"
        }
        ordenCocinaRepository.save(ordenCocina)

        return saved
    }

    @Transactional
    fun agregarDetalle(pedidoId: Long, request: DetallePedidoRequest): Pedido {
        val pedido = obtenerPorId(pedidoId)
        val producto = productoRepository.findById(request.productoId)
            .orElseThrow { RuntimeException("Producto no encontrado") }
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
        val detalle = detalleRepository.findById(detalleId)
            .orElseThrow { RuntimeException("Detalle no encontrado") }
        pedido.total = pedido.total.subtract(detalle.subtotal)
        val removed = pedido.detalles.removeIf { it.id == detalleId }
        if (removed) {
            detalleRepository.delete(detalle)
        }
        return repository.save(pedido)
    }

    @Transactional
    fun cambiarEstado(id: Long, estado: String): Pedido {
        val pedido = obtenerPorId(id)
        pedido.estado = estado.uppercase()

        if (estado.uppercase() == "EN_PREPARACION") {
            val orden = ordenCocinaRepository.findByPedidoId(id)
            orden?.estado = "EN_PREPARACION"
            orden?.let { ordenCocinaRepository.save(it) }
        }

        return repository.save(pedido)
    }

    @Transactional
    fun eliminar(id: Long) {
        val pedido = obtenerPorId(id)
        ordenCocinaRepository.findByPedidoId(id)?.let { ordenCocinaRepository.delete(it) }
        repository.delete(pedido)
    }
}
