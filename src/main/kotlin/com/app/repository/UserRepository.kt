package com.app.repository

import com.app.entity.Role
import com.app.entity.User
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface UserRepository : JpaRepository<User, Long> {

    fun findByEmail(email: String): User?

    fun existsByEmail(email: String): Boolean

    fun findAllByRole(role: Role, pageable: Pageable): Page<User>

    fun findAllByIsActive(isActive: Boolean, pageable: Pageable): Page<User>

    @Query("""
        SELECT u FROM User u 
        WHERE (:search IS NULL OR LOWER(u.name) LIKE LOWER(CONCAT('%', :search, '%'))
            OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')))
        AND (:role IS NULL OR u.role = :role)
        AND (:isActive IS NULL OR u.isActive = :isActive)
    """)
    fun findAllWithFilters(
        search: String?,
        role: Role?,
        isActive: Boolean?,
        pageable: Pageable,
    ): Page<User>
}