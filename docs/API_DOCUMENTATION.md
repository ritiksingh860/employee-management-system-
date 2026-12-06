# EMS API Documentation

All protected endpoints require `Authorization: Bearer <JWT>`.

## Authentication

### POST `/api/auth/login`

```json
{"username":"admin","password":"StrongPassword123!"}
```

Response:

```json
{
  "accessToken": "<jwt>",
  "username": "admin",
  "role": "ROLE_ADMIN",
  "expiresInMs": 900000
}
```

## Admin

- `GET /api/admin/dashboard`
- `GET /api/admin/employees`
- `GET /api/admin/employees/search?search=&department=&page=0&size=20&sort=id,desc`
- `GET /api/admin/employees/{id}`
- `POST /api/admin/employees`
- `PUT /api/admin/employees/{id}`
- `DELETE /api/admin/employees/{id}`
- `POST /api/admin/employees/{id}/reset-password`
- `PATCH /api/admin/employees/{id}/status`

Employee create/update bodies:

```json
{
  "firstName": "Rahul",
  "lastName": "Sharma",
  "email": "rahul@example.com",
  "phone": "9876543210",
  "department": "IT",
  "designation": "Software Developer",
  "salary": 35000,
  "joiningDate": "2026-01-01",
  "status": "ACTIVE"
}
```

## Viewer

- `GET /api/viewer/profile`
- `PUT /api/viewer/change-password`

Change-password body:

```json
{
  "currentPassword": "OldPassword123!",
  "newPassword": "NewPassword123!"
}
```

## Error Format

```json
{
  "timestamp": "<ISO timestamp>",
  "status": 401,
  "error": "Unauthorized",
  "message": "Invalid username or password"
}
```
