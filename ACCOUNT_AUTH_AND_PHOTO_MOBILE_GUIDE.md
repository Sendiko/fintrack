# Profile Photo & Firebase Auth — Mobile Integration Guide

This guide documents the new **Profile Photo Upload** and **Firebase Social Authentication (Google & Facebook)** endpoints, updated `User` response fields, and recommended mobile app flows.

---

## 1. Updated `User` Object

All user endpoints (`POST /api/register`, `POST /api/login`, `GET /api/users/:id`, `PUT /api/users/:id`, `POST /api/users/:id/photo`, `DELETE /api/users/:id/photo`, `POST /api/auth/firebase`, `POST /api/auth/firebase/link`, `DELETE /api/auth/firebase/link`) now include these fields on `user`:

```json
{
  "id": "uuid",
  "name": "Sendiko",
  "email": "sendiko@example.com",
  "profilePhotoUrl": "/uploads/avatars/550e8400-e29b-41d4-a716-446655440000.png",
  "hasPassword": true,
  "firebaseLinked": true,
  "linkedProviders": ["password", "google.com"],
  "createdAt": "2026-12-20T08:00:00.000Z",
  "updatedAt": "2026-12-20T08:15:00.000Z"
}
```

| Field | Type | Description |
| --- | --- | --- |
| `profilePhotoUrl` | `string \| null` | Relative path for uploaded photos (e.g. `/uploads/avatars/<uuid>.png`) **or** a full `https://...` URL from Google/Facebook on initial social signup. Prepend your API base URL when the value starts with `/`. |
| `hasPassword` | `boolean` | Whether the account has a password set. `false` for accounts created via Google/Facebook that haven't set a password yet. |
| `firebaseLinked` | `boolean` | Whether a Firebase Google/Facebook identity is currently linked to this account. |
| `linkedProviders` | `string[]` | List of enabled login methods (e.g. `["password"]`, `["google.com"]`, `["password", "facebook.com"]`). |

> **Displaying `profilePhotoUrl`:**
> ```ts
> const imageUri = user.profilePhotoUrl
>   ? user.profilePhotoUrl.startsWith("http")
>     ? user.profilePhotoUrl
>     : `${API_BASE_URL}${user.profilePhotoUrl}`
>   : null;
> ```

---

## 2. Profile Photo Upload & Removal

### 2.1 Upload or Replace Profile Photo

- **Endpoint:** `POST /api/users/:id/photo`
- **Auth:** Required (`Authorization: Bearer <jwt_token>`)
- **Content-Type:** `multipart/form-data`
- **Authorization Rule:** `:id` must match the authenticated user's ID (otherwise `403 Forbidden`).

#### Form Field
| Field | Required | Type | Validation |
| --- | --- | --- | --- |
| `photo` | Yes | File | **JPEG**, **PNG**, or **WebP** only. Max size **5 MB** (configurable server-side via `MAX_PROFILE_PHOTO_SIZE_BYTES`). Both MIME type and actual file bytes (magic header) are validated. |

#### Example (`curl`)
```bash
curl -X POST "https://your-api.example.com/api/users/<user_id>/photo" \
  -H "Authorization: Bearer <jwt_token>" \
  -F "photo=@avatar.png;type=image/png"
```

#### Response (`200 OK`)
```json
{
  "status": 200,
  "message": "Profile photo uploaded successfully.",
  "user": {
    "id": "uuid",
    "name": "Sendiko",
    "email": "sendiko@example.com",
    "profilePhotoUrl": "/uploads/avatars/550e8400-e29b-41d4-a716-446655440000.png",
    "hasPassword": true,
    "firebaseLinked": false,
    "linkedProviders": ["password"],
    "createdAt": "2026-12-20T08:00:00.000Z",
    "updatedAt": "2026-12-20T08:15:00.000Z"
  }
}
```

#### Notes
- Uploading a new photo automatically replaces and deletes the previous uploaded file.
- Do **not** manually set the `Content-Type` header in `fetch`/Axios/OkHttp when sending `FormData`—let your HTTP client generate the multipart boundary automatically.

#### Common Errors
| Status | Cause |
| --- | --- |
| `400` | Missing `photo` field, wrong `Content-Type`, empty file, file > 5 MB, unsupported format, or spoofed file content. |
| `401` | Missing/invalid JWT or logged in on another device. |
| `403` | `:id` does not match the authenticated user. |
| `404` | User not found. |

---

### 2.2 Delete Profile Photo

- **Endpoint:** `DELETE /api/users/:id/photo`
- **Auth:** Required (`Authorization: Bearer <jwt_token>`)
- **Authorization Rule:** `:id` must match the authenticated user's ID (otherwise `403 Forbidden`).

#### Response (`200 OK`)
```json
{
  "status": 200,
  "message": "Profile photo deleted successfully.",
  "user": {
    "id": "uuid",
    "name": "Sendiko",
    "email": "sendiko@example.com",
    "profilePhotoUrl": null,
    "hasPassword": true,
    "firebaseLinked": false,
    "linkedProviders": ["password"],
    "createdAt": "2026-12-20T08:00:00.000Z",
    "updatedAt": "2026-12-20T08:20:00.000Z"
  }
}
```

---

## 3. Firebase Social Auth (Google & Facebook)

### 3.1 How It Works
1. The mobile app signs the user in with **Google** or **Facebook** using the **Firebase Authentication SDK**.
2. Call `firebaseUser.getIdToken()` to obtain a fresh Firebase ID token.
3. Send that `idToken` to this API.
4. The API verifies the `idToken` via Firebase Admin SDK and issues/rotates the app's normal JWT (`user.token`), preserving the **single-device session** behavior.
5. After receiving the app JWT, register the FCM device token as usual (see [PUSH_NOTIFICATIONS_MOBILE_GUIDE.md](../../WebProjects/fintrack-api/PUSH_NOTIFICATIONS_MOBILE_GUIDE.md)).

> **Important:** The API currently allows **Google (`google.com`)** and **Facebook (`facebook.com`)** providers only.

---

### 3.2 Login / Auto-Register with Google or Facebook

- **Endpoint:** `POST /api/auth/firebase`
- **Auth:** Not required

#### Request Body
```json
{
  "idToken": "<firebase_id_token>"
}
```

#### Response — New Social User (`201 Created`)
```json
{
  "status": 201,
  "message": "User registered and logged in successfully.",
  "isNewUser": true,
  "user": {
    "id": "uuid",
    "name": "Sendiko",
    "email": "sendiko@example.com",
    "profilePhotoUrl": "https://lh3.googleusercontent.com/...",
    "hasPassword": false,
    "firebaseLinked": true,
    "linkedProviders": ["google.com"],
    "createdAt": "2026-12-20T08:00:00.000Z",
    "updatedAt": "2026-12-20T08:00:00.000Z",
    "token": "<app_jwt_token>"
  }
}
```

#### Response — Returning User (`200 OK`)
Same payload shape with `"status": 200`, `"message": "User logged in successfully."`, and `"isNewUser": false`.

#### Email Already Registered Manually (`409 Conflict`)
If the email from Google/Facebook already belongs to an existing manual (password) account that isn't linked yet:

```json
{
  "status": 409,
  "message": "An account with this email already exists. Please sign in with your password and link your Google or Facebook account."
}
```

**Recommended UX on `409`:**
1. Show a dialog/toast explaining the email already has a password account.
2. Keep the Firebase `idToken` temporarily (or prompt social sign-in again after login).
3. Direct the user to sign in with email & password (`POST /api/login`).
4. Once logged in, call `POST /api/auth/firebase/link` with the `idToken`.

---

### 3.3 Link Google or Facebook to an Existing Account

- **Endpoint:** `POST /api/auth/firebase/link`
- **Auth:** Required (`Authorization: Bearer <jwt_token>`)

#### Request Body
```json
{
  "idToken": "<firebase_id_token>"
}
```

#### Response (`200 OK`)
```json
{
  "status": 200,
  "message": "Account linked successfully.",
  "user": {
    "id": "uuid",
    "name": "Sendiko",
    "email": "sendiko@example.com",
    "profilePhotoUrl": "https://lh3.googleusercontent.com/...",
    "hasPassword": true,
    "firebaseLinked": true,
    "linkedProviders": ["password", "google.com"],
    "createdAt": "2026-12-20T08:00:00.000Z",
    "updatedAt": "2026-12-20T08:25:00.000Z"
  }
}
```

#### Notes
- If the user already has a custom `profilePhotoUrl`, it is preserved. If `profilePhotoUrl` is `null`, the Google/Facebook profile picture is used.
- Once linked, the user can sign in using **either** `POST /api/login` (email/password) **or** `POST /api/auth/firebase`.

#### Common Errors
| Status | Cause |
| --- | --- |
| `400` | Missing `idToken` or unsupported provider. |
| `401` | Invalid/expired `idToken`, or missing/invalid app JWT. |
| `409` | Account is already linked to a different Firebase identity, **or** that Google/Facebook account is already linked to another user. |

---

### 3.4 Unlink Social Login

- **Endpoint:** `DELETE /api/auth/firebase/link`
- **Auth:** Required (`Authorization: Bearer <jwt_token>`)

#### Response (`200 OK`)
```json
{
  "status": 200,
  "message": "Social login unlinked successfully.",
  "user": {
    "id": "uuid",
    "name": "Sendiko",
    "email": "sendiko@example.com",
    "profilePhotoUrl": "https://lh3.googleusercontent.com/...",
    "hasPassword": true,
    "firebaseLinked": false,
    "linkedProviders": ["password"],
    "createdAt": "2026-12-20T08:00:00.000Z",
    "updatedAt": "2026-12-20T08:30:00.000Z"
  }
}
```

#### Safety Check (`400 Bad Request`)
If a user signed up with Google/Facebook and has **not** set a password yet (`hasPassword: false`), the API blocks unlinking to prevent account lockout:

```json
{
  "status": 400,
  "message": "Cannot unlink social login without setting a password first."
}
```

**Recommended UI:** In Account Settings, only enable the **Unlink** button when `user.firebaseLinked && user.hasPassword`. If `!user.hasPassword`, prompt them to set a password first via `PUT /api/user/change-password/:id`.

---

### 3.5 Manual Login on a Social-Only Account

If a user registered via Google/Facebook (`hasPassword: false`) tries to sign in with `POST /api/login`:

```json
{
  "status": 401,
  "message": "This account uses social login. Please sign in with Google or Facebook."
}
```

Show this message directly and offer the Google/Facebook sign-in buttons.

---

## 4. Recommended Account Settings Screen Logic

- **Profile Photo**
  - Show `imageUri` (resolving relative `/uploads/...` against `API_BASE_URL`).
  - **Change Photo:** pick image (JPEG/PNG/WebP, ideally resized/compressed under 5 MB on device), upload with `POST /api/users/:id/photo`.
  - **Remove Photo:** call `DELETE /api/users/:id/photo` (show only when `user.profilePhotoUrl !== null`).
- **Connected Accounts**
  - If `!user.firebaseLinked`: show **Link Google Account** / **Link Facebook Account** buttons → Firebase sign-in → `POST /api/auth/firebase/link`.
  - If `user.firebaseLinked`: show linked badge(s) from `user.linkedProviders`. Show **Unlink** button if `user.hasPassword === true`; otherwise show a hint to set a password first.
- **On Logout**
  - Unregister FCM device token (`DELETE /api/notifications/devices`), sign out of Firebase Auth SDK (`signOut()`), and clear the stored app JWT.

---

## 5. Firebase Setup Checklist

1. **Firebase Console → Build → Authentication → Sign-in method**
   - Enable **Google**.
   - Enable **Facebook** (add Meta App ID & Secret, and register Firebase's OAuth redirect URI in the Meta Developer Console).
2. **Android:** Add your debug and release **SHA-1 / SHA-256** fingerprints in Firebase Project Settings so Google Sign-In works.
3. **iOS:** Add the `REVERSED_CLIENT_ID` URL scheme (from `GoogleService-Info.plist`) and Facebook URL schemes/keys to `Info.plist`.
4. **Backend:** Uses the existing `FIREBASE_SERVICE_ACCOUNT_*` / `FIREBASE_PROJECT_ID` / `FIREBASE_CLIENT_EMAIL` / `FIREBASE_PRIVATE_KEY` environment variables—no extra Firebase Auth env vars required.
