package com.app.exception

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.validation.FieldError
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.time.LocalDateTime

// ── Custom Exceptions ─────────────────────────────────────────────────────────

class ResourceNotFoundException(message: String) : RuntimeException(message)
class ResourceAlreadyExistsException(message: String) : RuntimeException(message)
class InvalidTokenException(message: String) : RuntimeException(message)
class BadRequestException(message: String) : RuntimeException(message)

// ── Error Response ────────────────────────────────────────────────────────────

data class ErrorResponse(
    val timestamp: LocalDateTime = LocalDateTime.now(),
    val status: Int,
    val error: String,
    val message: String,
    val path: String? = null,
    val fieldErrors: Map<String, String>? = null,
)

// ── Global Handler ────────────────────────────────────────────────────────────

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException::class)
    fun handleNotFound(ex: ResourceNotFoundException): ResponseEntity<ErrorResponse> =
        error(HttpStatus.NOT_FOUND, ex.message ?: "Resource not found")

    @ExceptionHandler(ResourceAlreadyExistsException::class)
    fun handleAlreadyExists(ex: ResourceAlreadyExistsException): ResponseEntity<ErrorResponse> =
        error(HttpStatus.CONFLICT, ex.message ?: "Resource already exists")

    @ExceptionHandler(InvalidTokenException::class)
    fun handleInvalidToken(ex: InvalidTokenException): ResponseEntity<ErrorResponse> =
        error(HttpStatus.UNAUTHORIZED, ex.message ?: "Invalid token")

    @ExceptionHandler(BadRequestException::class)
    fun handleBadRequest(ex: BadRequestException): ResponseEntity<ErrorResponse> =
        error(HttpStatus.BAD_REQUEST, ex.message ?: "Bad request")

    @ExceptionHandler(BadCredentialsException::class)
    fun handleBadCredentials(ex: BadCredentialsException): ResponseEntity<ErrorResponse> =
        error(HttpStatus.UNAUTHORIZED, "Invalid email or password")

    @ExceptionHandler(AccessDeniedException::class)
    fun handleAccessDenied(ex: AccessDeniedException): ResponseEntity<ErrorResponse> =
        error(HttpStatus.FORBIDDEN, "Access denied")

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(ex: MethodArgumentNotValidException): ResponseEntity<ErrorResponse> {
        val fieldErrors = ex.bindingResult.allErrors.associate { err ->
            (err as FieldError).field to (err.defaultMessage ?: "Invalid value")
        }
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(
                ErrorResponse(
                    status      = HttpStatus.BAD_REQUEST.value(),
                    error       = "Validation Failed",
                    message     = "Invalid request body",
                    fieldErrors = fieldErrors,
                )
            )
    }

    @ExceptionHandler(Exception::class)
    fun handleGeneral(ex: Exception): ResponseEntity<ErrorResponse> =
        error(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred")

    private fun error(status: HttpStatus, message: String) =
        ResponseEntity.status(status).body(
            ErrorResponse(status = status.value(), error = status.reasonPhrase, message = message)
        )
}