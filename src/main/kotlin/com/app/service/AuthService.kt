package com.app.service

import com.app.dto.*
import com.app.entity.User
import com.app.exception.BadRequestException
import com.app.exception.InvalidTokenException
import com.app.exception.ResourceAlreadyExistsException
import com.app.repository.UserRepository
import com.app.security.JwtService
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class AuthService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtService: JwtService,
    private val authenticationManager: AuthenticationManager,
) {

    fun register(request: RegisterRequest): AuthResponse {
        if (userRepository.existsByEmail(request.email)) {
            throw ResourceAlreadyExistsException("Email '${request.email}' is already registered")
        }

        val user = User(
            name     = request.name,
            email    = request.email,
            password = passwordEncoder.encode(request.password),
        ).let { userRepository.save(it) }

        return buildAuthResponse(user)
    }

    fun login(request: LoginRequest): AuthResponse {
        authenticationManager.authenticate(
            UsernamePasswordAuthenticationToken(request.email, request.password)
        )
        val user = userRepository.findByEmail(request.email)!!
        return buildAuthResponse(user)
    }

    fun refreshToken(request: RefreshTokenRequest): AuthResponse {
        val token = request.refreshToken

        runCatching { jwtService.validateToken(token) }
            .onFailure { throw InvalidTokenException("Invalid or expired refresh token") }

        if (!jwtService.isRefreshToken(token)) {
            throw InvalidTokenException("Provided token is not a refresh token")
        }

        val email = jwtService.extractEmail(token)
        val user  = userRepository.findByEmail(email)
            ?: throw InvalidTokenException("User not found")

        return buildAuthResponse(user)
    }

    fun changePassword(userId: Long, request: ChangePasswordRequest) {
        val user = userRepository.findById(userId)
            .orElseThrow { throw BadRequestException("User not found") }

        if (!passwordEncoder.matches(request.currentPassword, user.password)) {
            throw BadRequestException("Current password is incorrect")
        }

        user.updatePassword(passwordEncoder.encode(request.newPassword))
        userRepository.save(user)
    }

    private fun buildAuthResponse(user: User) = AuthResponse(
        accessToken  = jwtService.generateAccessToken(user),
        refreshToken = jwtService.generateRefreshToken(user),
        user         = user.toResponse(),
    )
}