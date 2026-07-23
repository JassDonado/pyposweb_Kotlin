package com.iub.posweb.inventario

import com.iub.posweb.producto.Producto
import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "inventario")
class Inventario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "producto_id", nullable = false, unique = true)
    var producto: Producto? = null

    @Column(nullable = false, precision = 10, scale = 2)
    var cantidad: BigDecimal = BigDecimal.ZERO

    @Column(nullable = false, precision = 10, scale = 2)
    var cantidadMinima: BigDecimal = BigDecimal.TEN

    @Column(name = "created_at", updatable = false)
    var createdAt: LocalDateTime? = null

    @Column(name = "updated_at")
    var updatedAt: LocalDateTime? = null

    @PrePersist
    fun prePersist() {
        createdAt = LocalDateTime.now()
        updatedAt = LocalDateTime.now()
    }

    @PreUpdate
    fun preUpdate() {
        updatedAt = LocalDateTime.now()
    }
}
