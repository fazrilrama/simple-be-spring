package com.app.controller

import com.app.dto.*
import com.app.entity.Role
import com.app.service.UserService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/users")
class UserController(
    private val userService: UserService,
) {

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    fun getAll(
        @RequestParam(defaultValue = "0")   page: Int,
        @RequestParam(defaultValue = "10")  size: Int,
        @RequestParam(defaultValue = "id")  sortBy: String,
        @RequestParam(defaultValue = "ASC") direction: String,
        @RequestParam                       search: String?,
        @RequestParam                       role: Role?,
        @RequestParam                       isActive: Boolean?,
    ): ResponseEntity<PageResponse<UserResponse>> =
        ResponseEntity.ok(userService.getAll(page, size, sortBy, direction, search, role, isActive))

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun getById(
        @PathVariable id: Long,
    ): ResponseEntity<UserResponse> =
        ResponseEntity.ok(userService.getById(id))

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun update(
        @PathVariable id: Long,
        @Valid @RequestBody request: UpdateUserRequest,
    ): ResponseEntity<UserResponse> =
        ResponseEntity.ok(userService.update(id, request))

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun delete(
        @PathVariable id: Long,
    ): ResponseEntity<Map<String, String>> {
        userService.delete(id)
        return ResponseEntity.ok(mapOf("message" to "User deleted successfully"))
    }

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    fun deactivate(
        @PathVariable id: Long,
    ): ResponseEntity<UserResponse> =
        ResponseEntity.ok(userService.deactivate(id))

    @GetMapping("/me")
    fun getProfile(
        @AuthenticationPrincipal userDetails: UserDetails,
    ): ResponseEntity<UserResponse> =
        ResponseEntity.ok(userService.getProfile(userDetails.username))

    @PutMapping("/me")
    fun updateProfile(
        @AuthenticationPrincipal userDetails: UserDetails,
        @Valid @RequestBody request: UpdateUserRequest,
    ): ResponseEntity<UserResponse> {
        val userId = (userDetails as? com.app.entity.User)?.id
            ?: throw com.app.exception.BadRequestException("Invalid user session")
        val safeRequest = request.copy(role = null)
        return ResponseEntity.ok(userService.update(userId, safeRequest))
    }
}