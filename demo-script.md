# ResponseBodyAdvice Demo Script

This document provides examples of how to test the ResponseBodyAdvice implementation once the application is running.

## Starting the Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## Testing Different Response Types

### 1. Single Object Response

```bash
curl -X GET http://localhost:8080/api/users/1
```

**Expected Response:**

```json
{
  "status": "success",
  "data": {
    "id": 1,
    "name": "John Doe",
    "email": "john@example.com",
    "age": 30
  },
  "timestamp": "2025-01-22T07:45:00.123456"
}
```

### 2. Collection Response

```bash
curl -X GET http://localhost:8080/api/users
```

**Expected Response:**

```json
{
  "status": "success",
  "data": [
    {
      "id": 1,
      "name": "John Doe",
      "email": "john@example.com",
      "age": 30
    },
    {
      "id": 2,
      "name": "Jane Smith",
      "email": "jane@example.com",
      "age": 25
    },
    {
      "id": 3,
      "name": "Bob Johnson",
      "email": "bob@example.com",
      "age": 35
    }
  ],
  "timestamp": "2025-01-22T07:45:00.123456"
}
```

### 3. String Response

```bash
curl -X GET http://localhost:8080/api/status
```

**Expected Response:**

```json
{
  "status": "success",
  "data": "Application is running successfully",
  "timestamp": "2025-01-22T07:45:00.123456"
}
```

### 4. Primitive Response (Integer)

```bash
curl -X GET http://localhost:8080/api/count/users
```

**Expected Response:**

```json
{
  "status": "success",
  "data": 3,
  "timestamp": "2025-01-22T07:45:00.123456"
}
```

### 5. Primitive Response (Double)

```bash
curl -X GET http://localhost:8080/api/products/average-price
```

**Expected Response:**

```json
{
  "status": "success",
  "data": 348.32333333333335,
  "timestamp": "2025-01-22T07:45:00.123456"
}
```

### 6. Null Response

```bash
curl -X GET http://localhost:8080/api/users/1/avatar
```

**Expected Response:**

```json
{
  "status": "success",
  "message": "No content",
  "timestamp": "2025-01-22T07:45:00.123456"
}
```

### 7. Already Wrapped Response (No Double-Wrapping)

```bash
curl -X GET http://localhost:8080/api/users/1/profile
```

**Expected Response:**

```json
{
  "status": "success",
  "data": {
    "id": 1,
    "name": "John Doe",
    "email": "john@example.com",
    "age": 30
  },
  "message": "User profile retrieved successfully",
  "timestamp": "2025-01-22T07:45:00.123456"
}
```

### 8. Error Response (Already Wrapped)

```bash
curl -X GET http://localhost:8080/api/users/999/profile
```

**Expected Response:**

```json
{
  "status": "error",
  "message": "User not found",
  "timestamp": "2025-01-22T07:45:00.123456"
}
```

### 9. POST Request

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Alice Brown",
    "email": "alice@example.com",
    "age": 28
  }'
```

**Expected Response:**

```json
{
  "status": "success",
  "data": {
    "id": 4,
    "name": "Alice Brown",
    "email": "alice@example.com",
    "age": 28
  },
  "timestamp": "2025-01-22T07:45:00.123456"
}
```

## Key Observations

1. **Consistent Structure**: All responses follow the same `{ "status", "data", "timestamp" }` structure
2. **Automatic Wrapping**: Controllers return raw objects, but responses are automatically wrapped
3. **Type Preservation**: Different data types (objects, arrays, primitives, strings) are all handled correctly
4. **Double-Wrap Prevention**: Endpoints that already return `ApiResponse` are not double-wrapped
5. **Null Handling**: Null responses are handled gracefully with appropriate messages
6. **Timestamp**: Every response includes a timestamp for tracking

## Running Tests

To run the comprehensive test suite:

```bash
mvn test
```

This will execute all the JUnit 5 tests that verify:

- Response wrapping for different data types
- Double-wrap prevention
- JSON structure consistency
- Edge cases and error handling
- Unit tests for the ApiResponse class

## Browser Testing

You can also test the endpoints directly in a browser by visiting:

- http://localhost:8080/api/users
- http://localhost:8080/api/users/1
- http://localhost:8080/api/products
- http://localhost:8080/api/status

The browser will display the JSON responses with the consistent wrapper structure.
