package com.example;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Main Spring Boot Application containing all components for ResponseBodyAdvice demonstration.
 * This single file includes:
 * - ApiResponse wrapper class
 * - ResponseWrapperAdvice implementation
 * - Sample controllers and data models
 * - Main application class
 */
@SpringBootApplication
public class Application {
    
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    /**
     * Generic API response wrapper that provides consistent structure for all API responses.
     * 
     * @param <T> The type of data being wrapped
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ApiResponse<T> {
        private String status;
        @JsonInclude(JsonInclude.Include.ALWAYS)
        private T data;
        private String message;
        private LocalDateTime timestamp;

        public ApiResponse() {
            this.timestamp = LocalDateTime.now();
        }

        public ApiResponse(String status, T data) {
            this();
            this.status = status;
            this.data = data;
        }

        public ApiResponse(String status, T data, String message) {
            this(status, data);
            this.message = message;
        }

        // Static factory methods for common responses
        public static <T> ApiResponse<T> success(T data) {
            return new ApiResponse<>("success", data);
        }

        public static <T> ApiResponse<T> success(T data, String message) {
            return new ApiResponse<>("success", data, message);
        }

        public static <T> ApiResponse<T> error(String message) {
            return new ApiResponse<>("error", null, message);
        }

        // Getters and setters
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public T getData() { return data; }
        public void setData(T data) { this.data = data; }

        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }

        public LocalDateTime getTimestamp() { return timestamp; }
        public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            ApiResponse<?> that = (ApiResponse<?>) o;
            return Objects.equals(status, that.status) &&
                   Objects.equals(data, that.data) &&
                   Objects.equals(message, that.message);
        }

        @Override
        public int hashCode() {
            return Objects.hash(status, data, message);
        }

        @Override
        public String toString() {
            return "ApiResponse{" +
                   "status='" + status + '\'' +
                   ", data=" + data +
                   ", message='" + message + '\'' +
                   ", timestamp=" + timestamp +
                   '}';
        }
    }

    /**
     * ResponseBodyAdvice implementation that automatically wraps all controller responses
     * in a consistent ApiResponse format.
     */
    @ControllerAdvice
    public static class ResponseWrapperAdvice implements ResponseBodyAdvice<Object> {

        /**
         * Determines whether this advice should be applied to the given controller method.
         * 
         * @param returnType the return type of the controller method
         * @param converterType the selected converter type
         * @return true if the advice should be applied
         */
        @Override
        public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
            // Apply to all controller methods except those already returning ApiResponse
            Class<?> parameterType = returnType.getParameterType();
            boolean isNotApiResponse = !ApiResponse.class.isAssignableFrom(parameterType);
            
            // Only apply if we're not using StringHttpMessageConverter to avoid ClassCastException
            if (converterType != null && org.springframework.http.converter.StringHttpMessageConverter.class.isAssignableFrom(converterType)) {
                return false;
            }
            
            return isNotApiResponse;
        }

        /**
         * Wraps the response body in an ApiResponse structure before it's written to the HTTP response.
         * 
         * @param body the response body to be wrapped
         * @param returnType the return type of the controller method
         * @param selectedContentType the selected content type
         * @param selectedConverterType the selected converter type
         * @param request the current HTTP request
         * @param response the current HTTP response
         * @return the wrapped response body
         */
        @Override
        public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
                                    Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                    ServerHttpRequest request, ServerHttpResponse response) {
            
            // Avoid double-wrapping if the response is already an ApiResponse
            if (body instanceof ApiResponse) {
                return body;
            }

            // Always set content type to JSON since we're returning a JSON structure
            response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

            // Handle different response scenarios
            if (body == null) {
                return ApiResponse.success(null, "No content");
            }

            // Wrap all responses including strings
            return ApiResponse.success(body);
        }
    }

    /**
     * Sample User model for demonstration purposes.
     */
    public static class User {
        private Long id;
        private String name;
        private String email;
        private int age;

        public User() {}

        public User(Long id, String name, String email, int age) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.age = age;
        }

        // Getters and setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            User user = (User) o;
            return age == user.age &&
                   Objects.equals(id, user.id) &&
                   Objects.equals(name, user.name) &&
                   Objects.equals(email, user.email);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id, name, email, age);
        }

        @Override
        public String toString() {
            return "User{" +
                   "id=" + id +
                   ", name='" + name + '\'' +
                   ", email='" + email + '\'' +
                   ", age=" + age +
                   '}';
        }
    }

    /**
     * Sample Product model for demonstration purposes.
     */
    public static class Product {
        private Long id;
        private String name;
        private double price;
        private String category;

        public Product() {}

        public Product(Long id, String name, double price, String category) {
            this.id = id;
            this.name = name;
            this.price = price;
            this.category = category;
        }

        // Getters and setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public double getPrice() { return price; }
        public void setPrice(double price) { this.price = price; }

        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            Product product = (Product) o;
            return Double.compare(product.price, price) == 0 &&
                   Objects.equals(id, product.id) &&
                   Objects.equals(name, product.name) &&
                   Objects.equals(category, product.category);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id, name, price, category);
        }

        @Override
        public String toString() {
            return "Product{" +
                   "id=" + id +
                   ", name='" + name + '\'' +
                   ", price=" + price +
                   ", category='" + category + '\'' +
                   '}';
        }
    }

    /**
     * Sample REST controller demonstrating various response types that will be automatically wrapped.
     */
    @RestController
    @RequestMapping("/api")
    public static class SampleController {

        // Sample data
        private static final List<User> USERS = Arrays.asList(
            new User(1L, "John Doe", "john@example.com", 30),
            new User(2L, "Jane Smith", "jane@example.com", 25),
            new User(3L, "Bob Johnson", "bob@example.com", 35)
        );

        private static final List<Product> PRODUCTS = Arrays.asList(
            new Product(1L, "Laptop", 999.99, "Electronics"),
            new Product(2L, "Coffee Mug", 15.99, "Kitchen"),
            new Product(3L, "Book", 29.99, "Education")
        );

        /**
         * Returns a single user object - will be wrapped in ApiResponse.
         */
        @GetMapping("/users/{id}")
        public User getUser(@PathVariable Long id) {
            return USERS.stream()
                    .filter(user -> user.getId().equals(id))
                    .findFirst()
                    .orElse(null);
        }

        /**
         * Returns a list of users - will be wrapped in ApiResponse.
         */
        @GetMapping("/users")
        public List<User> getAllUsers() {
            return USERS;
        }

        /**
         * Returns a single product object - will be wrapped in ApiResponse.
         */
        @GetMapping("/products/{id}")
        public Product getProduct(@PathVariable Long id) {
            return PRODUCTS.stream()
                    .filter(product -> product.getId().equals(id))
                    .findFirst()
                    .orElse(null);
        }

        /**
         * Returns a list of products - will be wrapped in ApiResponse.
         */
        @GetMapping("/products")
        public List<Product> getAllProducts() {
            return PRODUCTS;
        }

        /**
         * Returns a simple string - will be wrapped in ApiResponse.
         */
        @GetMapping(value = "/status", produces = MediaType.APPLICATION_JSON_VALUE)
        public ApiResponse<String> getStatus() {
            return ApiResponse.success("Application is running successfully");
        }

        /**
         * Returns a primitive integer - will be wrapped in ApiResponse.
         */
        @GetMapping(value = "/count/users", produces = MediaType.APPLICATION_JSON_VALUE)
        public int getUserCount() {
            return USERS.size();
        }

        /**
         * Returns a primitive double - will be wrapped in ApiResponse.
         */
        @GetMapping(value = "/products/average-price", produces = MediaType.APPLICATION_JSON_VALUE)
        public double getAveragePrice() {
            return PRODUCTS.stream()
                    .mapToDouble(Product::getPrice)
                    .average()
                    .orElse(0.0);
        }

        /**
         * Returns null - will be wrapped in ApiResponse with appropriate message.
         */
        @GetMapping(value = "/users/{id}/avatar", produces = MediaType.APPLICATION_JSON_VALUE)
        public ApiResponse<String> getUserAvatar(@PathVariable Long id) {
            // Simulating a case where avatar might not exist
            return ApiResponse.success(null, "No content");
        }

        /**
         * Example of a method that already returns ApiResponse - should not be double-wrapped.
         */
        @GetMapping("/users/{id}/profile")
        public ApiResponse<User> getUserProfile(@PathVariable Long id) {
            User user = USERS.stream()
                    .filter(u -> u.getId().equals(id))
                    .findFirst()
                    .orElse(null);
            
            if (user != null) {
                return ApiResponse.success(user, "User profile retrieved successfully");
            } else {
                return ApiResponse.error("User not found");
            }
        }

        /**
         * POST endpoint for creating a user - demonstrates wrapping of created objects.
         */
        @PostMapping("/users")
        public User createUser(@RequestBody User user) {
            // In a real application, you would save to database
            user.setId((long) (USERS.size() + 1));
            return user;
        }
    }
}
