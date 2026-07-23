package com.iub.posweb.pedido

import com.iub.posweb.producto.Producto
import jakarta.persistence.*
import java.math.BigDecimal

@Entity
@Table(name = "detalle_pedido")
class DetallePedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pedido_id", nullable = false)
    var pedido: Pedido? = null

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "producto_id", nullable = false)
    var producto: Producto? = null

    @Column(nullable = false)
    var cantidad: Int = 1

    @Column(nullable = false, precision = 10, scale = 2)
    var precioUnitario: BigDecimal = BigDecimal.ZERO

    @Column(nullable = false, precision = 10, scale = 2)
    var subtotal: BigDecimal = BigDecimal.ZERO
}
