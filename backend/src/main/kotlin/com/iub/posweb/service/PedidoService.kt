package com.iub.posweb.service

import com.iub.posweb.dto.PedidoRequest
import com.iub.posweb.dto.DetallePedidoRequest
import com.iub.posweb.exception.ConflictoNegocioException
import com.iub.posweb.exception.RecursoNoEncontradoException
import com.iub.posweb.model.OrdenCocina
import com.iub.posweb.model.OrdenCocinaEstado
import com.iub.posweb.model.Cliente
import com.iub.posweb.model.Pedido
import com.iub.posweb.model.DetallePedido
import com.iub.posweb.model.PedidoEstado
import com.iub.posweb.model.MesaEstado
import com.iub.posweb.repository.OrdenCocinaRepository
import com.iub.posweb.repository.ClienteRepository
import com.iub.posweb.repository.DetallePedidoRepository
import com.iub.posweb.repository.FacturaRepository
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
    private val ordenCocinaRepository: OrdenCocinaRepository,
    private val facturaRepository: FacturaRepository
) {
    fun listar(): List<Pedido> = repository.findAll()

    fun listarPorEstado(estado: PedidoEstado): List<Pedido> = repository.findByEstado(estado)

    fun obtenerPorId(id: Long): Pedido =
        repository.findById(id)
            .orElseThrow { RecursoNoEncontradoException("Pedido no encontrado con id: $id") }

    fun facturaIdDePedido(pedidoId: Long): Long? =
        facturaRepository.findByPedidoId(pedidoId)?.id

    @Transactional
    fun crear(request: PedidoRequest): Pedido {
        val usuario = usuarioRepository.findById(request.usuarioId)
            .orElseThrow { RecursoNoEncontradoException("Usuario no encontrado") }
        val mesa = request.mesaId?.let {
            val encontrada = mesaRepository.findById(it)
                .orElseThrow { RecursoNoEncontradoException("Mesa no encontrada") }
            if (encontrada.estado == MesaEstado.OCUPADA) {
                throw ConflictoNegocioException("La mesa ${encontrada.numero} está ocupada por otro pedido")
            }
            encontrada
        }
        val cliente = when {
            request.clienteId != null -> clienteRepository.findById(request.clienteId)
                .orElseThrow { RecursoNoEncontradoException("Cliente no encontrado") }
            !request.clienteNombre.isNullOrBlank() -> {
                val nombre = request.clienteNombre.trim()
                clienteRepository.findByNombreIgnoreCase(nombre)
                    ?: clienteRepository.save(Cliente().apply { this.nombre = nombre })
            }
            else -> null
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
                .orElseThrow { RecursoNoEncontradoException("Producto no encontrado con id: ${item.productoId}") }

            if (producto.stock < item.cantidad) {
                throw ConflictoNegocioException(
                    "Stock insuficiente para '${producto.nombre}': disponible ${producto.stock}, solicitado ${item.cantidad}"
                )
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

        mesa?.let {
            it.estado = MesaEstado.OCUPADA
            mesaRepository.save(it)
        }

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
            throw ConflictoNegocioException("Solo se pueden agregar items a pedidos en estado PENDIENTE")
        }
        val producto = productoRepository.findById(request.productoId)
            .orElseThrow { RecursoNoEncontradoException("Producto no encontrado") }

        if (producto.stock < request.cantidad) {
            throw ConflictoNegocioException(
                "Stock insuficiente para '${producto.nombre}': disponible ${producto.stock}, solicitado ${request.cantidad}"
            )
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
            throw ConflictoNegocioException("Solo se pueden eliminar items de pedidos en estado PENDIENTE")
        }
        val detalle = detalleRepository.findById(detalleId)
            .orElseThrow { RecursoNoEncontradoException("Detalle no encontrado") }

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

        // Flujo válido: PENDIENTE → EN_PREPARACION → LISTO → FACTURADO (vía factura).
        // La cancelación solo se permite en PENDIENTE o EN_PREPARACION; el estado
        // FACTURADO se asigna únicamente al emitir la factura.
        val transiciones = mapOf(
            PedidoEstado.PENDIENTE to setOf(PedidoEstado.EN_PREPARACION, PedidoEstado.CANCELADO),
            PedidoEstado.EN_PREPARACION to setOf(PedidoEstado.LISTO, PedidoEstado.CANCELADO),
            PedidoEstado.LISTO to emptySet(),
            PedidoEstado.FACTURADO to emptySet(),
            PedidoEstado.CANCELADO to emptySet()
        )

        if (estado != estadoAnterior && estado !in transiciones.getValue(estadoAnterior)) {
            throw ConflictoNegocioException(
                "Transición no permitida de ${estadoAnterior} a $estado. " +
                    "Flujo válido: PENDIENTE → EN_PREPARACION → LISTO → FACTURADO, y cancelación solo desde PENDIENTE o EN_PREPARACION."
            )
        }

        pedido.estado = estado

        if (estado == PedidoEstado.CANCELADO && estadoAnterior != PedidoEstado.CANCELADO) {
            devolverStock(pedido)
            liberarMesa(pedido)
            val orden = ordenCocinaRepository.findByPedidoId(id)
            if (orden != null) {
                orden.estado = OrdenCocinaEstado.CANCELADO
                ordenCocinaRepository.save(orden)
            }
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
        liberarMesa(pedido)
        ordenCocinaRepository.findByPedidoId(id)?.let { ordenCocinaRepository.delete(it) }
        repository.delete(pedido)
    }

    private fun liberarMesa(pedido: Pedido) {
        val mesa = pedido.mesa ?: return
        mesa.estado = MesaEstado.DISPONIBLE
        mesaRepository.save(mesa)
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
