package com.iub.posweb.model

import jakarta.persistence.*
import java.math.BigDecimal

@Entity
@Table(name = "detalles_compra")
class DetalleCompra {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "compra_id", nullable = false)
    var compra: Compra? = null

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "producto_id", nullable = false)
    var producto: Producto? = null

    @Column(nullable = false)
    var cantidad: Int = 0

    @Column(name = "precio_unitario", nullable = false, precision = 10, scale = 2)
    var precioUnitario: BigDecimal = BigDecimal.ZERO

    @Column(nullable = false, precision = 10, scale = 2)
    var subtotal: BigDecimal = BigDecimal.ZERO
}
