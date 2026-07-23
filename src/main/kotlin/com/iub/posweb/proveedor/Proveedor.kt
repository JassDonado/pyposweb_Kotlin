package com.iub.posweb.proveedor

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "proveedores")
class Proveedor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null

    @Column(nullable = false, length = 150)
    var nombre: String = ""

    @Column(length = 100)
    var contacto: String? = null

    @Column(length = 20)
    var telefono: String? = null

    @Column(length = 100)
    var email: String? = null

    var direccion: String? = null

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
