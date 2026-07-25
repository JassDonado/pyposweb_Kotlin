package com.iub.posweb.repository

import com.iub.posweb.model.MovimientoInventario
import org.springframework.data.jpa.repository.JpaRepository

interface MovimientoInventarioRepository : JpaRepository<MovimientoInventario, Long>
