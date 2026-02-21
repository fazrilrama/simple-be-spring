package com.app.service

import com.app.dto.*
import com.app.entity.Role
import com.app.exception.ResourceAlreadyExistsException
import com.app.exception.ResourceNotFoundException
import com.app.repository.UserRepository
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class UserService(
    private val userRepository: UserRepository,
) {

    fun getAll(
        page: Int,
        size: Int,
        sortBy: String,
        direction: String,
        search: String?,
        role: Role?,
        isActive: Boolean?,
    ): PageResponse<UserResponse> {
        val sort     = Sort.by(Sort.Direction.fromString(direction), sortBy)
        val pageable = PageRequest.of(page, size, sort)
        val result   = userRepository.findAllWithFilters(search, role, isActive, pageable)

        return PageResponse(
            content       = result.content.map { it.toResponse() },
            page          = result.number,
            size          = result.size,
            totalElements = result.totalElements,
            totalPages    = result.totalPages,
            isLast        = result.isLast,
        )
    }

    fun getById(id: Long): UserResponse =
        userRepository.findById(id)
            .orElseThrow { ResourceNotFoundException("User with id '$id' not found") }
            .toResponse()

    fun getProfile(email: String): UserResponse =
        userRepository.findByEmail(email)
            ?.toResponse()
            ?: throw ResourceNotFoundException("User not found")

    @Transactional
    fun update(id: Long, request: UpdateUserRequest): UserResponse {
        val user = userRepository.findById(id)
            .orElseThrow { ResourceNotFoundException("User with id '$id' not found") }

        request.email?.let { newEmail ->
            if (newEmail != user.email && userRepository.existsByEmail(newEmail)) {
                throw ResourceAlreadyExistsException("Email '$newEmail' is already taken")
            }
            user.email = newEmail
        }

        request.name?.let     { user.name     = it }
        request.role?.let     { user.role     = it }
        request.isActive?.let { user.isActive = it }

        return userRepository.save(user).toResponse()
    }

    @Transactional
    fun delete(id: Long) {
        if (!userRepository.existsById(id)) {
            throw ResourceNotFoundException("User with id '$id' not found")
        }
        userRepository.deleteById(id)
    }

    @Transactional
    fun deactivate(id: Long): UserResponse {
        val user = userRepository.findById(id)
            .orElseThrow { ResourceNotFoundException("User with id '$id' not found") }
        user.isActive = false
        return userRepository.save(user).toResponse()
    }
}