package com.app.security

import io.jsonwebtoken.Claims
import io.jsonwebtoken.ExpiredJwtException
import io.jsonwebtoken.JwtException
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import com.app.exception.InvalidTokenException
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Service
import java.util.Date
import javax.crypto.SecretKey

@Service
class JwtService(
    @Value("\${app.jwt.secret}") private val secret: String,
    @Value("\${app.jwt.access-token-expiration}") private val accessTokenExpiration: Long,
    @Value("\${app.jwt.refresh-token-expiration}") private val refreshTokenExpiration: Long,
) {

    private val signingKey: SecretKey by lazy {
        Keys.hmacShaKeyFor(secret.toByteArray())
    }

    fun generateAccessToken(userDetails: UserDetails): String =
        buildToken(userDetails, accessTokenExpiration, TokenType.ACCESS)

    fun generateRefreshToken(userDetails: UserDetails): String =
        buildToken(userDetails, refreshTokenExpiration, TokenType.REFRESH)

    fun extractEmail(token: String): String =
        extractClaim(token) { it.subject }

    fun isTokenValid(token: String, userDetails: UserDetails): Boolean {
        val email = extractEmail(token)
        return email == userDetails.username && !isTokenExpired(token)
    }

    fun isRefreshToken(token: String): Boolean =
        extractClaim(token) { it[CLAIM_TOKEN_TYPE] } == TokenType.REFRESH.name

    fun validateToken(token: String) {
        try {
            parseClaims(token)
        } catch (ex: ExpiredJwtException) {
            throw InvalidTokenException("Token has expired")
        } catch (ex: JwtException) {
            throw InvalidTokenException("Invalid token")
        }
    }

    private fun buildToken(
        userDetails: UserDetails,
        expiration: Long,
        type: TokenType,
    ): String {
        val now = System.currentTimeMillis()
        return Jwts.builder()
            .subject(userDetails.username)
            .claim(CLAIM_TOKEN_TYPE, type.name)
            .claim(CLAIM_ROLES, userDetails.authorities.map { it.authority })
            .issuedAt(Date(now))
            .expiration(Date(now + expiration))
            .signWith(signingKey)
            .compact()
    }

    private fun isTokenExpired(token: String): Boolean =
        extractClaim(token) { it.expiration }.before(Date())

    private fun <T> extractClaim(token: String, resolver: (Claims) -> T): T =
        resolver(parseClaims(token))

    private fun parseClaims(token: String): Claims =
        Jwts.parser()
            .verifyWith(signingKey)
            .build()
            .parseSignedClaims(token)
            .payload

    companion object {
        private const val CLAIM_TOKEN_TYPE = "token_type"
        private const val CLAIM_ROLES      = "roles"
    }
}

enum class TokenType { ACCESS, REFRESH }