# API Response & Behavior Changes

This document lists all HTTP status code, payload, authentication, and behavior changes introduced in the Clean Architecture rewrite compared to the legacy codebase, so mobile clients can update their models and error handling accordingly.

> **Note:** The standard response wrapper (`status`, `message`, and entity keys such as `user`, `wallets`, `categories`, `transactions`, `transfers`, `budget`, `summary`, `data`) is unchanged.

---

## 1. Authentication & Authorization Changes

### Single-Device Session Enforcement (`401 Unauthorized`)
* **Endpoints:** All protected routes (`Authorization: Bearer <token>`)
* **Previous behavior:** `User.findOne({ where: { token } })` was not awaited in the auth middleware, so stale tokens from previous logins were still accepted.
* **New behavior:** Token lookup is awaited. If the user logs in on another device, requests using the older token are rejected with:
  ```json
  {
    "status": 401,
    "message": "Your account has logged in from another device."
  }
  ```

### Change Password Route Now Protected (`401` / `403`)
* **Endpoint:** `PUT /api/user/change-password/:id`
* **Previous behavior:** Public (no `Authorization` header required).
* **New behavior:** Requires a valid `Authorization: Bearer <token>` header (`401` if missing/invalid) and verifies that the authenticated user's `id` matches `:id` (`403` if mismatched).

### Self-Only Access on User `:id` Routes (`403 Forbidden`)
* **Endpoints:**
  * `GET /api/users/:id`
  * `GET /api/users/:id/statistics`
  * `PUT /api/users/:id`
  * `DELETE /api/users/:id`
  * `PUT /api/user/change-password/:id`
* **New behavior:** Returns `403 Forbidden` if `:id` does not match the authenticated user's ID:
  ```json
  {
    "status": 403,
    "message": "You are not authorized to access this user."
  }
  ```

### Ownership Derived from Token on Create
* **Endpoints:** `POST /api/wallets`, `POST /api/categories`, `POST /api/transactions`
* **Previous behavior:** Trusted `userId` from `req.body`.
* **New behavior:** Always uses the authenticated user's `id` from the Bearer token (`req.body.userId` is ignored).

### Resource Ownership Checks (`404 Not Found`)
* **Endpoints:** `GET/PUT/DELETE` on `/api/wallets/:id`, `/api/categories/:id`, `/api/transactions/:id`
* **New behavior:** Returns `404 Not Found` if the requested resource does not belong to the authenticated user.

---

## 2. User Payload & Endpoint Changes

### Sensitive Fields Removed from User Responses
* **Endpoints:** `POST /api/register`, `GET /api/users/:id`, `PUT /api/users/:id`, `POST /api/login`
* **Previous behavior:** Returned the raw Sequelize `User` model, which included the bcrypt `password` hash and `token` on register/show/update.
* **New behavior:**
  * `POST /api/register`, `GET /api/users/:id`, `PUT /api/users/:id` return `user` without `password` or `token`:
    ```json
    {
      "id": "uuid",
      "name": "Sendiko",
      "email": "user@example.com",
      "createdAt": "2026-09-28T02:40:00.000Z",
      "updatedAt": "2026-09-28T02:40:00.000Z"
    }
    ```
  * `POST /api/login` returns the same fields plus `token` (still no `password`).

### `POST /api/login` Supports `email` or `name`
* **Previous behavior:** Only accepted `{ name, password }`.
* **New behavior:** Accepts either `{ email, password }` or `{ name, password }`.

### `DELETE /api/users/:id` Now Returns a Response
* **Previous behavior:** No HTTP response was sent (request hung until timeout).
* **New behavior:** Returns `200 OK`:
  ```json
  {
    "status": 200,
    "message": "User deleted successfully."
  }
  ```

---

## 3. Error Status Code Changes

| Scenario | Legacy Status | New Status | Response Body |
| :--- | :--- | :--- | :--- |
| Duplicate email on `POST /register` or `PUT /users/:id` | `400` | **`409`** | `{ "status": 409, "message": "Email is already registered." }` |
| Missing/invalid fields on `POST`/`PUT` (e.g., invalid `walletType`, `transactionType`, `categoryIcon`, `amount <= 0`, missing `name`) | `500` (ORM/runtime error) | **`400`** | `{ "status": 400, "message": "<validation message>" }` |
| Accessing another user's `/users/:id*` route | Allowed (`200`) | **`403`** | `{ "status": 403, "message": "You are not authorized to access this user." }` |
| Invalid `range=custom` dates on `GET /analysis/spending` | Silent invalid query / `500` | **`400`** | `{ "status": 400, "message": "Invalid custom date range." }` or `"startDate cannot be after endDate."` |

---

## 4. Endpoint Bug Fixes Affecting Data

### `GET /api/categories/:id`
* **Previous behavior:** Queried `where: { userId: req.params.id }`, returning a random category belonging to that `userId`.
* **New behavior:** Queries by the category `id` (scoped to the authenticated user). Ensure mobile clients pass the **category ID**, not the user ID.

### `PUT /api/transactions/:id` & `DELETE /api/transactions/:id`
* **Previous behavior:**
  * `PUT` re-applied the full transaction amount instead of computing the delta between old and new state.
  * `DELETE` always subtracted `amount` from `wallet.balance` even for expenses.
* **New behavior:**
  * `PUT` atomically reverts the old transaction's effect on the old wallet and applies the new transaction's effect on the new wallet.
  * `DELETE` atomically reverses the transaction (adds back `expense`, deducts `income`).

### `Wallet.balance` Precision
* **Previous behavior:** Stored as SQL `FLOAT`.
* **New behavior:** Stored as `DECIMAL(15, 2)` and rounded to 2 decimal places during balance calculations (still serialized as a JSON `number`).

---

## 5. Mobile Client Checklist

- [ ] Handle `409 Conflict` for duplicate email during registration/profile update.
- [ ] Handle `401` (`"Your account has logged in from another device."`) by redirecting to login / clearing stored token.
- [ ] Handle `403 Forbidden` on user-scoped endpoints.
- [ ] Send `Authorization: Bearer <token>` on `PUT /api/user/change-password/:id`.
- [ ] Remove any dependency on `user.password` (or `user.token` outside `POST /login`) in user response models.
- [ ] Ensure `GET /api/categories/:id` passes the **category ID** (not `userId`).
