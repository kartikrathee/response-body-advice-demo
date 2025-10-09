# LLM Task Prompt: Spring Boot ResponseBodyAdvice Implementation

## Task

Create a complete Spring Boot project that implements a ResponseBodyAdvice to automatically wrap all REST controller responses in a consistent JSON structure.

## Requirements

1. **ResponseBodyAdvice Implementation**: Create a `@ControllerAdvice` class that implements `ResponseBodyAdvice<Object>` to automatically wrap all controller responses
2. **Consistent Response Format**: All responses should follow this structure:
   ```json
   {
     "status": "success",
     "data": { ...actual_response_data... },
     "message": "optional message",
     "timestamp": "2024-01-01T12:00:00"
   }
   ```
3. **Sample Controllers**: Include REST controllers with various response types (objects, collections, primitives, strings)
4. **Comprehensive Tests**: Create extensive test suite covering all response scenarios
5. **Project Structure**: Use Maven with Spring Boot 3.2.0+ and Java 21

## Expected Output Structure

```
project/
├── pom.xml
├── src/main/java/com/example/Application.java (single file containing all classes)
├── src/test/java/com/example/ApplicationTest.java
├── README.md
└── validation scripts (optional)
```

## Key Implementation Points

- Handle different response types (objects, collections, primitives, null values)
- Prevent double-wrapping of already wrapped responses
- Include proper error handling
- Add timestamp to all responses
- Ensure JSON serialization works correctly
- Create sample endpoints demonstrating the functionality

## Success Criteria

- All controller responses are automatically wrapped in the consistent format
- Tests pass and demonstrate the wrapping functionality
- Project builds and runs successfully
- No ClassCastException or serialization issues
- Clean, production-ready code with proper documentation

Generate a complete, working Spring Boot project that fulfills these requirements.
