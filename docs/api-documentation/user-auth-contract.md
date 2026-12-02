# User & Authentication Module Contract

This document defines the shared public contract for the **User & Authentication** modules (`com.devtrack.user.api`) and the agreed MVC/AJAX routes for cross-team integration.

---

## 1. Public Java Interfaces & DTOs (`com.devtrack.user.api`)

Other modules (Team 2 and Team 3) must depend **only** on `com.devtrack.user.api`—never on `entity`, `repository`, or `service` internals.

| Type | Kind | Purpose |
|---|---|---|
| `UserDto` | Record | Read-only user projection (`id`, `fullName`, `email`, `role`, `active`) |
| `UserService` | Interface | `findById(Long)`, `findAll()`, `search(String query)` |
| `AuthService` | Interface | `register(RegisterRequestDto)`, `login(LoginRequestDto)`, `logout(String token)` |
| `CurrentUserProvider` | Interface | `getCurrentUser()`, `getCurrentUserId()`, `isAuthenticated()` |
| `LoginRequestDto` | Record | Validated login payload (`email`, `password`) |
| `RegisterRequestDto` | Record | Validated registration payload (`fullName`, `email`, `password`) |
| `AuthResponseDto` | Record | Auth result (`accessToken`, `tokenType`, `user`) |

---

## 2. AJAX User Search Endpoint

Used by issue assignee pickers, project member selectors, and team member forms.

- **Endpoint:** `GET /api/v1/users/search?q=<query>`
- **Query Parameter:** `q` (optional, defaults to `""`; case-insensitive substring match against `fullName` or `email`, max 10 active users)
- **Response (`200 OK`):**
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "fullName": "Asha Rao",
      "email": "asha@devtrack.test",
      "role": "ADMIN",
      "active": true
    }
  ],
  "error": null,
  "timestamp": "2026-12-01T08:30:00Z"
}
```

---

## 3. Agreed MVC Page Routes (with T1-M2)

| Method & Route | Purpose | Target JSP View |
|---|---|---|
| `GET /login` | Render login page | `WEB-INF/views/auth/login.jsp` |
| `POST /login` | Submit login credentials | Redirect `/` or `auth/login` on error |
| `GET /register` | Render registration page | `WEB-INF/views/auth/register.jsp` |
| `POST /register` | Submit registration form | Redirect `/login` or `auth/register` on error |
| `POST /logout` | End user session | Redirect `/login?logout` |
| `GET /users` | User directory / management list | `WEB-INF/views/user/list.jsp` |
| `GET /users/{id}` | View user details | `WEB-INF/views/user/detail.jsp` |
| `GET /users/profile` | View/edit logged-in user's profile | `WEB-INF/views/user/profile.jsp` |

---

## 4. Cross-Team Approval Checklist

- [ ] **T1-M2** — Login, register, and user page routes confirmed
- [ ] **Team 2 Lead** — `UserDto`, `CurrentUserProvider`, and `GET /api/v1/users/search?q=` contract approved
- [ ] **Team 3 Lead** — `UserService`, `CurrentUserProvider`, and `GET /api/v1/users/search?q=` contract approved

