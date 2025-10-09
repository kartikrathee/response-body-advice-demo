# Spring Boot ResponseBodyAdvice Implementation

## Overview

This project demonstrates how to implement a `ResponseBodyAdvice` in Spring Boot to automatically wrap all successful REST controller responses in a consistent JSON structure. This ensures uniform API response formatting across the entire application.

## Problem Statement

Without a consistent response wrapper, different endpoints might return varying response formats:

- Some return raw objects: `{ "id": 1, "name": "John" }`
- Others return arrays: `[{ "id": 1 }, { "id": 2 }]`
- Primitives: `"success"`

This inconsistency makes it difficult for frontend applications to handle responses uniformly.

## Solution

Implement a `ResponseBodyAdvice<Object>` that automatically wraps all successful responses in a standard format:

```json
{
  "status": "success",
  "data": {
    // Original response data here
  }
}
```

## Technology Stack

- **Java**: 21
- **Spring Boot**: 3.2.x
- **Maven**: Build tool
- **JUnit 5**: Testing framework

## Project Structure

```
src/
├── main/java/
│   └── com/example/
│       └── Application.java          # Single file containing all components
├── test/java/
│   └── com/example/
│       └── ApplicationTest.java      # Single test file
├── pom.xml                          # Maven configuration
└── README.md                        # This documentation
```

## Key Components

### 1. ApiResponse<T>

Generic wrapper class that standardizes all API responses:

```java
public class ApiResponse<T> {
    private String status;
    private T data;
    // constructors, getters, setters
}
```

### 2. ResponseWrapperAdvice

Implementation of `ResponseBodyAdvice<Object>` that:

- Intercepts all controller responses
- Wraps them in `ApiResponse` format
- Handles different data types (objects, collections, primitives)
- Avoids double-wrapping already wrapped responses

### 3. Sample Controllers

Demonstration controllers showing various response types:

- User management endpoints
- Product endpoints
- Different return types (objects, lists, primitives)

## Features Implemented

### ✅ Automatic Response Wrapping

All controller responses are automatically wrapped without requiring changes to existing controller code.

### ✅ Type Safety

Generic implementation supports any response type while maintaining type safety.

### ✅ Double-Wrap Prevention

Smart detection prevents wrapping responses that are already in the correct format.

### ✅ Multiple Data Types Support

- Single objects
- Collections/Arrays
- Primitive types
- Null responses

### ✅ Spring Boot Integration

Seamless integration with Spring Boot's auto-configuration and component scanning.

## Usage Examples

### Before (Raw Controller Response)

```java
@GetMapping("/user/{id}")
public User getUser(@PathVariable Long id) {
    return userService.findById(id);
}
// Returns: { "id": 1, "name": "John", "email": "john@example.com" }
```

### After (With ResponseBodyAdvice)

```java
@GetMapping("/user/{id}")
public User getUser(@PathVariable Long id) {
    return userService.findById(id);  // No changes needed!
}
// Returns: { "status": "success", "data": { "id": 1, "name": "John", "email": "john@example.com" } }
```

## Testing Strategy

### Unit Tests

- Test response wrapping for different data types
- Verify double-wrap prevention
- Test edge cases (null responses, empty collections)

### Integration Tests

- Full Spring Boot context testing
- HTTP request/response validation
- JSON serialization verification

## Running the Application

### Prerequisites

- Java 21 or higher
- Maven 3.6+

### Build and Run

```bash
# Build the project
mvn clean compile

# Run tests
mvn test

# Run the application
mvn spring-boot:run
```

### Test Endpoints

Once running, test these endpoints:

- `GET /api/users/1` - Single user object
- `GET /api/users` - List of users
- `GET /api/products/1` - Single product
- `GET /api/status` - String response

## Configuration

### Maven Dependencies

Key dependencies in `pom.xml`:

- `spring-boot-starter-web` - Web MVC support
- `spring-boot-starter-test` - Testing framework
- `jackson-databind` - JSON serialization

### Spring Configuration

The `ResponseWrapperAdvice` is automatically detected and registered through:

- `@ControllerAdvice` annotation
- Spring Boot's component scanning

## Best Practices Demonstrated

1. **Single Responsibility**: Each class has a focused purpose
2. **Generic Programming**: Type-safe implementation using generics
3. **Spring Integration**: Proper use of Spring annotations and lifecycle
4. **Testing**: Comprehensive test coverage
5. **Documentation**: Clear code documentation and examples

## Potential Enhancements

1. **Error Response Handling**: Extend to handle error responses consistently
2. **Pagination Support**: Add pagination metadata to wrapped responses
3. **Custom Status Messages**: Allow custom status messages based on operation type
4. **Conditional Wrapping**: Configuration to enable/disable wrapping per endpoint
5. **Response Metadata**: Add timestamp, request ID, or other metadata

## Learning Outcomes

This implementation demonstrates:

- Spring MVC internals and request/response lifecycle
- ResponseBodyAdvice interface and its use cases
- Generic programming in Java
- Spring Boot auto-configuration
- API design consistency patterns
- Testing strategies for Spring Boot applications

## Conclusion

The ResponseBodyAdvice pattern provides a clean, non-intrusive way to standardize API responses across a Spring Boot application. This implementation ensures consistency while maintaining flexibility and type safety.
