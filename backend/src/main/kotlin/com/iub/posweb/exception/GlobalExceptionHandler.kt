package com.iub.posweb.exception

import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDateTime

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(RecursoNoEncontradoException::class)
    fun handleNotFound(ex: RecursoNoEncontradoException): ResponseEntity<ErrorResponse> =
        error(ex.message ?: "Recurso no encontrado", HttpStatus.NOT_FOUND)

    @ExceptionHandler(ConflictoNegocioException::class)
    fun handleConflicto(ex: ConflictoNegocioException): ResponseEntity<ErrorResponse> =
        error(ex.message ?: "Conflicto de negocio", HttpStatus.CONFLICT)

    @ExceptionHandler(ResponseStatusException::class)
    fun handleResponseStatus(ex: ResponseStatusException): ResponseEntity<ErrorResponse> =
        error(ex.reason ?: "Error en la solicitud", ex.statusCode)

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidationException(ex: MethodArgumentNotValidException): ResponseEntity<ErrorResponse> {
        val mensajes = ex.bindingResult.fieldErrors.map { "${it.field}: ${it.defaultMessage}" }
        return error(mensajes.joinToString(", "), HttpStatus.BAD_REQUEST)
    }

    @ExceptionHandler(DataIntegrityViolationException::class)
    fun handleDataIntegrity(ex: DataIntegrityViolationException): ResponseEntity<ErrorResponse> =
        error("No se puede completar la operación: ya existe un registro con esos datos o hay datos relacionados", HttpStatus.CONFLICT)

    @ExceptionHandler(RuntimeException::class)
    fun handleRuntimeException(ex: RuntimeException): ResponseEntity<ErrorResponse> =
        error(ex.message ?: "Error interno", HttpStatus.BAD_REQUEST)

    @ExceptionHandler(Exception::class)
    fun handleException(ex: Exception): ResponseEntity<ErrorResponse> =
        error("Error interno del servidor", HttpStatus.INTERNAL_SERVER_ERROR)

    private fun error(mensaje: String, status: HttpStatusCode): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(status).body(ErrorResponse(mensaje, LocalDateTime.now()))
}

data class ErrorResponse(
    val mensaje: String,
    val timestamp: LocalDateTime
)
