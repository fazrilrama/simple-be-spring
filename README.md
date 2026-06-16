# Spring Auth API

REST API for authentication and user management built with Kotlin and Spring Boot.

## Tech Stack

- **Kotlin** + **Spring Boot 3.4**
- **Spring Security** + **JWT** (Access & Refresh Token)
- **Spring Data JPA** + **PostgreSQL**
- **Bean Validation**

## Setup

**1. Clone and configure environment**

```bash
cp .env.example .env
```

Fill in your `.env`:

```env
DATABASE_URL=jdbc:postgresql://<host>:5432/postgres
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=<your-password>
JWT_SECRET=<min-32-char-secret>
```

**2. Run**

```bash
./gradlew bootRun
```

## API Endpoints

### Auth

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/api/auth/register` | ❌ | Register new user |
| POST | `/api/auth/login` | ❌ | Login |
| POST | `/api/auth/refresh` | ❌ | Refresh access token |
| PATCH | `/api/auth/change-password` | ✅ | Change password |

### Users

| Method | Endpoint | Role | Description |
|--------|----------|------|-------------|
| GET | `/api/users` | ADMIN | Get all users (paginated + filterable) |
| GET | `/api/users/{id}` | ADMIN | Get user by ID |
| PUT | `/api/users/{id}` | ADMIN | Update user |
| DELETE | `/api/users/{id}` | ADMIN | Delete user |
| PATCH | `/api/users/{id}/deactivate` | ADMIN | Deactivate user |
| GET | `/api/users/me` | USER | Get own profile |
| PUT | `/api/users/me` | USER | Update own profile |

### Query Parameters for `GET /api/users`

| Param | Type | Default | Description |
|-------|------|---------|-------------|
| `page` | int | 0 | Page number |
| `size` | int | 10 | Page size |
| `sortBy` | string | `id` | Sort field |
| `direction` | string | `ASC` | `ASC` or `DESC` |
| `search` | string | - | Search by name or email |
| `role` | string | - | Filter by `USER` or `ADMIN` |
| `isActive` | boolean | - | Filter by active status |

## Authentication

Include the access token in the `Authorization` header:

```
Authorization: Bearer <access_token>
```

Token expires in **15 minutes**. Use the refresh token (valid **7 days**) to get a new access token via `POST /api/auth/refresh`.
