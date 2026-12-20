# Analysis API — Dashboard Integration Guide

This document describes the backend API endpoints used by the **Analysis** feature (`/analysis`) in FinTrack Dashboard, including request parameters, validation rules, response schemas, and integration notes.

---

## 1. Authentication

All endpoints below are mounted under `/api` and require a valid JWT Bearer token:

```http
Authorization: Bearer <jwt_token>
Content-Type: application/json
```

---

## 2. Endpoints

### 2.1 Get Spending Analysis

Computes spending totals, category-vs-budget breakdowns, and a rolling 6-month spending history with month-over-month (MoM) change percentage.

- **Endpoint:** `GET /api/analysis/spending`
- **Auth:** Required

#### Query Parameters

| Parameter   | Type     | Required | Description |
| ----------- | -------- | -------- | ----------- |
| `range`     | `string` | No       | `"week"`, `"month"` (default), or `"custom"`. Unrecognized values fall back to `"month"`. |
| `startDate` | `string` | Conditional | Start date string (e.g. `YYYY-MM-DD`). Required alongside `endDate` when `range=custom`. |
| `endDate`   | `string` | Conditional | End date string (e.g. `YYYY-MM-DD`). Required alongside `startDate` when `range=custom`. |

#### Range Resolution & Behavior

- **`week`**: Monday `00:00:00.000` through Sunday `23:59:59.999` of the current week.
- **`month`** (default): 1st day `00:00:00.000` through last day `23:59:59.999` of the current month.
- **`custom`**: Uses `startDate` (`00:00:00.000`) through `endDate` (`23:59:59.999`).
  - If either `startDate` or `endDate` is omitted when `range=custom`, it falls back to `"month"`.
  - Throws `400 Bad Request` (`ValidationError`) if either date is invalid or `startDate > endDate`.
- **Included transactions**: Only `type === "expense"` transactions with `isTransfer === false` are counted in `totalSpending`, `categories`, and `history`.
- **Categories**: Includes all user categories (even those with `0` spending in the period), sorted descending by `amount`.

#### Response (`200 OK`)

```json
{
  "status": 200,
  "message": "Spending analysis fetched successfully.",
  "data": {
    "totalSpending": 800,
    "range": {
      "type": "month",
      "startDate": "2026-12-01T00:00:00.000Z",
      "endDate": "2026-12-31T23:59:59.999Z"
    },
    "categories": [
      {
        "id": "cat-1",
        "name": "Food",
        "color": "#10B981",
        "icon": "restaurant",
        "amount": 600,
        "budget": 1000,
        "percentageOfTotal": 75,
        "percentageOfBudget": 60
      },
      {
        "id": "cat-2",
        "name": "Transport",
        "color": "#3B82F6",
        "icon": "directions_car",
        "amount": 200,
        "budget": 500,
        "percentageOfTotal": 25,
        "percentageOfBudget": 40
      }
    ],
    "history": {
      "momChangePercentage": -20,
      "months": [
        { "month": "JUL", "amount": 0 },
        { "month": "AUG", "amount": 0 },
        { "month": "SEP", "amount": 0 },
        { "month": "OCT", "amount": 0 },
        { "month": "NOV", "amount": 1000 },
        { "month": "DEC", "amount": 800 }
      ]
    }
  }
}
```

#### Field Notes

- `categories[].percentageOfTotal`: `0` when `totalSpending === 0`, otherwise rounded to 1 decimal place.
- `categories[].percentageOfBudget`: `0` when `budget <= 0`, otherwise rounded to 1 decimal place.
- `history.months`: Always contains the 6-month rolling window ending in the current month, with 3-letter uppercase month names (`"JAN"` – `"DEC"`).
- `history.momChangePercentage`: Compares the current month (`months[5]`) against the previous month (`months[4]`). Returns `100` if the previous month was `0` and the current month is `> 0`, or `0` if both are `0`.

---

### 2.2 List Transactions (Cashflow, Wallet Breakdown & Top Expenses)

Fetches transactions in a date range so the client can compute income vs. expense cashflow buckets, wallet breakdowns, transfer toggles, and top expenses.

- **Endpoint:** `GET /api/transactions`
- **Auth:** Required

#### Query Parameters

| Parameter   | Type                 | Required | Description |
| ----------- | -------------------- | -------- | ----------- |
| `startDate` | `string`             | No       | Valid date string, normalized to `00:00:00.000`. |
| `endDate`   | `string`             | No       | Valid date string, normalized to `23:59:59.999`. |
| `type`      | `string \| string[]` | No       | Filter by `"income"` and/or `"expense"` (comma-separated or repeated query param). |

Throws `400 Bad Request` (`ValidationError`) if `startDate` or `endDate` is invalid, or if `startDate > endDate`.

#### Response (`200 OK`)

```json
{
  "status": 200,
  "message": "Transactions sent successfully.",
  "transactions": [
    {
      "id": "tx-1",
      "merchant": "Groceries",
      "description": null,
      "amount": 600,
      "type": "expense",
      "isTransfer": false,
      "transferId": null,
      "categoryId": "cat-1",
      "walletId": "wallet-1",
      "userId": "user-1",
      "createdAt": "2026-12-05T10:00:00.000Z",
      "updatedAt": "2026-12-05T10:00:00.000Z",
      "deletedAt": null,
      "wallet": {
        "id": "wallet-1",
        "name": "Main Card",
        "purpose": "Daily spending",
        "type": "card",
        "balance": 5000,
        "walletNumber": "1234",
        "userId": "user-1",
        "createdAt": "2026-12-01T00:00:00.000Z",
        "updatedAt": "2026-12-01T00:00:00.000Z"
      },
      "category": {
        "id": "cat-1",
        "name": "Food",
        "budget": 1000,
        "color": "#10B981",
        "icon": "restaurant",
        "userId": "user-1",
        "createdAt": "2026-12-01T00:00:00.000Z",
        "updatedAt": "2026-12-01T00:00:00.000Z"
      }
    }
  ]
}
```

---

### 2.3 List Wallets

Fetches all wallets for the authenticated user (used to enrich wallet metadata such as `type` and `name`).

- **Endpoint:** `GET /api/wallets`
- **Auth:** Required

#### Response (`200 OK`)

```json
{
  "status": 200,
  "message": "Wallets sent successfully.",
  "wallets": [
    {
      "id": "wallet-1",
      "name": "Main Card",
      "purpose": "Daily spending",
      "type": "card",
      "balance": 5000,
      "walletNumber": "1234",
      "userId": "user-1",
      "createdAt": "2026-12-01T00:00:00.000Z",
      "updatedAt": "2026-12-01T00:00:00.000Z"
    }
  ]
}
```

Wallet `type` values: `"card"`, `"e-money"`, `"cash"`.

---

## 3. Parallel Fetching Pattern for `/analysis`

The dashboard fetches all three endpoints concurrently using `Promise.allSettled`:

1. `GET /api/analysis/spending?range=<preset>[&startDate=...&endDate=...]`
2. `GET /api/transactions?startDate=<start>&endDate=<end>`
3. `GET /api/wallets`

### Integration Notes

- **Response wrapper keys differ**:
  - `GET /api/analysis/spending` returns `{ status, message, data }`
  - `GET /api/transactions` returns `{ status, message, transactions }`
  - `GET /api/wallets` returns `{ status, message, wallets }`
- **Transfer filtering**: `GET /api/analysis/spending` excludes `isTransfer: true` on the server, while `GET /api/transactions` returns both transfer and non-transfer rows so the UI can support toggling transfer inclusion client-side.
