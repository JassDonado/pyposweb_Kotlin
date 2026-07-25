package com.iub.posweb.repository

import com.iub.posweb.model.Proveedor
import org.springframework.data.jpa.repository.JpaRepository

interface ProveedorRepository : JpaRepository<Proveedor, Long>
