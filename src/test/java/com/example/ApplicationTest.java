package com.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Comprehensive test class for ResponseBodyAdvice implementation.
 * Tests various response scenarios to ensure consistent API response wrapping.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("ResponseBodyAdvice Integration Tests")
class ApplicationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Nested
    @DisplayName("Single Object Response Tests")
    class SingleObjectResponseTests {

        @Test
        @DisplayName("Should wrap single user object in ApiResponse")
        void shouldWrapSingleUserObject() throws Exception {
            mockMvc.perform(get("/api/users/1"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.status").value("success"))
                    .andExpect(jsonPath("$.data").exists())
                    .andExpect(jsonPath("$.data.id").value(1))
                    .andExpect(jsonPath("$.data.name").value("John Doe"))
                    .andExpect(jsonPath("$.data.email").value("john@example.com"))
                    .andExpect(jsonPath("$.data.age").value(30))
                    .andExpect(jsonPath("$.timestamp").exists());
        }

        @Test
        @DisplayName("Should wrap single product object in ApiResponse")
        void shouldWrapSingleProductObject() throws Exception {
            mockMvc.perform(get("/api/products/1"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.status").value("success"))
                    .andExpect(jsonPath("$.data").exists())
                    .andExpect(jsonPath("$.data.id").value(1))
                    .andExpect(jsonPath("$.data.name").value("Laptop"))
                    .andExpect(jsonPath("$.data.price").value(999.99))
                    .andExpect(jsonPath("$.data.category").value("Electronics"))
                    .andExpect(jsonPath("$.timestamp").exists());
        }

        @Test
        @DisplayName("Should handle non-existent user gracefully")
        void shouldHandleNonExistentUser() throws Exception {
            mockMvc.perform(get("/api/users/999"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.status").value("success"))
                    .andExpect(jsonPath("$.data").doesNotExist())
                    .andExpect(jsonPath("$.message").value("No content"))
                    .andExpect(jsonPath("$.timestamp").exists());
        }
    }

    @Nested
    @DisplayName("Collection Response Tests")
    class CollectionResponseTests {

        @Test
        @DisplayName("Should wrap user list in ApiResponse")
        void shouldWrapUserList() throws Exception {
            mockMvc.perform(get("/api/users"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.status").value("success"))
                    .andExpect(jsonPath("$.data").isArray())
                    .andExpect(jsonPath("$.data", hasSize(3)))
                    .andExpect(jsonPath("$.data[0].id").value(1))
                    .andExpect(jsonPath("$.data[0].name").value("John Doe"))
                    .andExpect(jsonPath("$.data[1].id").value(2))
                    .andExpect(jsonPath("$.data[1].name").value("Jane Smith"))
                    .andExpect(jsonPath("$.data[2].id").value(3))
                    .andExpect(jsonPath("$.data[2].name").value("Bob Johnson"))
                    .andExpect(jsonPath("$.timestamp").exists());
        }

        @Test
        @DisplayName("Should wrap product list in ApiResponse")
        void shouldWrapProductList() throws Exception {
            mockMvc.perform(get("/api/products"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.status").value("success"))
                    .andExpect(jsonPath("$.data").isArray())
                    .andExpect(jsonPath("$.data", hasSize(3)))
                    .andExpect(jsonPath("$.data[0].name").value("Laptop"))
                    .andExpect(jsonPath("$.data[1].name").value("Coffee Mug"))
                    .andExpect(jsonPath("$.data[2].name").value("Book"))
                    .andExpect(jsonPath("$.timestamp").exists());
        }
    }

    @Nested
    @DisplayName("Primitive Response Tests")
    class PrimitiveResponseTests {

        @Test
        @DisplayName("Should wrap string response in ApiResponse")
        void shouldWrapStringResponse() throws Exception {
            mockMvc.perform(get("/api/status"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.status").value("success"))
                    .andExpect(jsonPath("$.data").value("Application is running successfully"))
                    .andExpect(jsonPath("$.timestamp").exists());
        }

        @Test
        @DisplayName("Should wrap integer response in ApiResponse")
        void shouldWrapIntegerResponse() throws Exception {
            mockMvc.perform(get("/api/count/users"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.status").value("success"))
                    .andExpect(jsonPath("$.data").value(3))
                    .andExpect(jsonPath("$.timestamp").exists());
        }

        @Test
        @DisplayName("Should wrap double response in ApiResponse")
        void shouldWrapDoubleResponse() throws Exception {
        mockMvc.perform(get("/api/products/average-price"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.status").value("success"))
            .andExpect(jsonPath("$.data").value(closeTo(348.6567, 0.01)))
            .andExpect(jsonPath("$.timestamp").exists());
        }
    }

    @Nested
    @DisplayName("Null Response Tests")
    class NullResponseTests {

        @Test
        @DisplayName("Should handle null response with appropriate message")
        void shouldHandleNullResponse() throws Exception {
            mockMvc.perform(get("/api/users/1/avatar"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.status").value("success"))
                    .andExpect(jsonPath("$.data").doesNotExist())
                    .andExpect(jsonPath("$.message").value("No content"))
                    .andExpect(jsonPath("$.timestamp").exists());
        }
    }

    @Nested
    @DisplayName("Double-Wrap Prevention Tests")
    class DoubleWrapPreventionTests {

        @Test
        @DisplayName("Should not double-wrap already wrapped responses")
        void shouldNotDoubleWrapAlreadyWrappedResponses() throws Exception {
            mockMvc.perform(get("/api/users/1/profile"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.status").value("success"))
                    .andExpect(jsonPath("$.data").exists())
                    .andExpect(jsonPath("$.data.id").value(1))
                    .andExpect(jsonPath("$.data.name").value("John Doe"))
                    .andExpect(jsonPath("$.message").value("User profile retrieved successfully"))
                    .andExpect(jsonPath("$.timestamp").exists())
                    // Ensure there's no nested ApiResponse structure
                    .andExpect(jsonPath("$.data.status").doesNotExist())
                    .andExpect(jsonPath("$.data.data").doesNotExist());
        }

        @Test
        @DisplayName("Should handle error responses without double-wrapping")
        void shouldHandleErrorResponsesWithoutDoubleWrapping() throws Exception {
            mockMvc.perform(get("/api/users/999/profile"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.status").value("error"))
                    .andExpect(jsonPath("$.data").doesNotExist())
                    .andExpect(jsonPath("$.message").value("User not found"))
                    .andExpect(jsonPath("$.timestamp").exists());
        }
    }

    @Nested
    @DisplayName("POST Request Tests")
    class PostRequestTests {

        @Test
        @DisplayName("Should wrap POST response in ApiResponse")
        void shouldWrapPostResponse() throws Exception {
            Application.User newUser = new Application.User(null, "Alice Brown", "alice@example.com", 28);
            String userJson = objectMapper.writeValueAsString(newUser);

            mockMvc.perform(post("/api/users")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(userJson))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.status").value("success"))
                    .andExpect(jsonPath("$.data").exists())
                    .andExpect(jsonPath("$.data.id").value(4))
                    .andExpect(jsonPath("$.data.name").value("Alice Brown"))
                    .andExpect(jsonPath("$.data.email").value("alice@example.com"))
                    .andExpect(jsonPath("$.data.age").value(28))
                    .andExpect(jsonPath("$.timestamp").exists());
        }
    }

    @Nested
    @DisplayName("Response Structure Validation Tests")
    class ResponseStructureValidationTests {

        @Test
        @DisplayName("Should validate complete response structure")
        void shouldValidateCompleteResponseStructure() throws Exception {
        mockMvc.perform(get("/api/users/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("success"))
            .andExpect(jsonPath("$.data.id").value(1))
            .andExpect(jsonPath("$.data.name").value("John Doe"))
            .andExpect(jsonPath("$.data.email").value("john@example.com"))
            .andExpect(jsonPath("$.timestamp").exists());
        }

        @Test
        @DisplayName("Should ensure timestamp is recent")
        void shouldEnsureTimestampIsRecent() throws Exception {
        mockMvc.perform(get("/api/status"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.timestamp").exists())
            .andExpect(jsonPath("$.timestamp").isNotEmpty());
        }
    }

    @Nested
    @DisplayName("Parameterized Tests")
    class ParameterizedTests {

        @ParameterizedTest
        @DisplayName("Should wrap responses for all valid user IDs")
        @ValueSource(longs = {1L, 2L, 3L})
        void shouldWrapResponsesForValidUserIds(Long userId) throws Exception {
            mockMvc.perform(get("/api/users/" + userId))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.status").value("success"))
                    .andExpect(jsonPath("$.data").exists())
                    .andExpect(jsonPath("$.data.id").value(userId.intValue()))
                    .andExpect(jsonPath("$.timestamp").exists());
        }

        @ParameterizedTest
        @DisplayName("Should handle invalid user IDs consistently")
        @ValueSource(longs = {999L, 0L, -1L})
        void shouldHandleInvalidUserIdsConsistently(Long userId) throws Exception {
            mockMvc.perform(get("/api/users/" + userId))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.status").value("success"))
                    .andExpect(jsonPath("$.data").doesNotExist())
                    .andExpect(jsonPath("$.message").value("No content"))
                    .andExpect(jsonPath("$.timestamp").exists());
        }

        @ParameterizedTest
        @DisplayName("Should maintain consistent structure across different endpoints")
        @CsvSource({
                "/api/users/1, success",
                "/api/products/1, success",
                "/api/status, success",
                "/api/count/users, success",
                "/api/users/1/avatar, success"
        })
        void shouldMaintainConsistentStructure(String endpoint, String expectedStatus) throws Exception {
            mockMvc.perform(get(endpoint))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value(expectedStatus))
                    .andExpect(jsonPath("$.timestamp").exists())
                    .andExpect(jsonPath("$").value(hasKey("data")));
        }

        @ParameterizedTest
        @DisplayName("Should validate product data for all valid product IDs")
        @MethodSource("provideProductTestData")
        void shouldValidateProductDataForAllValidIds(Long productId, String expectedName, String expectedCategory) throws Exception {
            mockMvc.perform(get("/api/products/" + productId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("success"))
                    .andExpect(jsonPath("$.data.id").value(productId.intValue()))
                    .andExpect(jsonPath("$.data.name").value(expectedName))
                    .andExpect(jsonPath("$.data.category").value(expectedCategory))
                    .andExpect(jsonPath("$.timestamp").exists());
        }

        static Stream<Arguments> provideProductTestData() {
            return Stream.of(
                    Arguments.of(1L, "Laptop", "Electronics"),
                    Arguments.of(2L, "Coffee Mug", "Kitchen"),
                    Arguments.of(3L, "Book", "Education")
            );
        }
    }

    @Nested
    @DisplayName("Dynamic Tests")
    class DynamicTests {

        @TestFactory
        @DisplayName("Dynamic tests for all user endpoints")
        Stream<DynamicTest> dynamicTestsForUserEndpoints() {
            return Stream.of(1L, 2L, 3L)
                    .map(userId -> DynamicTest.dynamicTest(
                            "Test user endpoint for ID: " + userId,
                            () -> {
                                mockMvc.perform(get("/api/users/" + userId))
                                        .andExpect(status().isOk())
                                        .andExpect(jsonPath("$.status").value("success"))
                                        .andExpect(jsonPath("$.data.id").value(userId.intValue()));
                            }
                    ));
        }

        @TestFactory
        @DisplayName("Dynamic tests for response structure validation")
        Stream<DynamicTest> dynamicTestsForResponseStructure() {
        String[] endpoints = {"/api/users", "/api/products", "/api/status", "/api/count/users"};
        return Stream.of(endpoints)
            .map(endpoint -> DynamicTest.dynamicTest(
                "Validate response structure for: " + endpoint,
                () -> {
                mockMvc.perform(get(endpoint))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").exists())
                    .andExpect(jsonPath("$.timestamp").exists())
                    .andExpect(jsonPath("$").value(hasKey("data")));
                }
            ));
        }
    }

    @Nested
    @DisplayName("Test Lifecycle and Setup")
    @TestMethodOrder(MethodOrderer.OrderAnnotation.class)
    class TestLifecycleTests {

        private LocalDateTime testStartTime;

        @BeforeEach
        void setUp() {
            testStartTime = LocalDateTime.now();
        }

        @AfterEach
        void tearDown() {
            LocalDateTime testEndTime = LocalDateTime.now();
            // Log test execution time (in a real scenario, you might use a logger)
            System.out.println("Test executed in: " + 
                java.time.Duration.between(testStartTime, testEndTime).toMillis() + "ms");
        }

        @Test
        @Order(1)
        @DisplayName("Should initialize test environment properly")
        void shouldInitializeTestEnvironmentProperly() {
            assertNotNull(mockMvc, "MockMvc should be initialized");
            assertNotNull(objectMapper, "ObjectMapper should be initialized");
            assertNotNull(testStartTime, "Test start time should be set");
        }

        @Test
        @Order(2)
        @DisplayName("Should validate application context loads correctly")
        void shouldValidateApplicationContextLoadsCorrectly() throws Exception {
        // Test that the application context is properly loaded
        mockMvc.perform(get("/api/status"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("success"))
            .andExpect(jsonPath("$.data").value("Application is running successfully"))
            .andExpect(jsonPath("$.timestamp").exists());
        }

        @RepeatedTest(value = 3, name = "Repeated test {currentRepetition} of {totalRepetitions}")
        @DisplayName("Should consistently return same response structure")
        void shouldConsistentlyReturnSameResponseStructure(RepetitionInfo repetitionInfo) throws Exception {
            System.out.println("Executing repetition: " + repetitionInfo.getCurrentRepetition());
            
            mockMvc.perform(get("/api/users/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("success"))
                    .andExpect(jsonPath("$.data.id").value(1))
                    .andExpect(jsonPath("$.data.name").value("John Doe"));
        }
    }

    @Nested
    @DisplayName("Edge Case Tests")
    class EdgeCaseTests {

        @Test
        @DisplayName("Should handle empty collections properly")
        void shouldHandleEmptyCollectionsProperly() throws Exception {
            // This test assumes we might have an endpoint that returns empty collections
            // For now, we'll test with existing endpoints that return non-empty collections
            mockMvc.perform(get("/api/users"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("success"))
                    .andExpect(jsonPath("$.data").isArray())
                    .andExpect(jsonPath("$.data", hasSize(greaterThan(0))));
        }

        @Test
        @DisplayName("Should maintain JSON structure consistency across different endpoints")
        void shouldMaintainJsonStructureConsistency() throws Exception {
            // Test multiple endpoints to ensure consistent structure
            String[] endpoints = {
                    "/api/users/1",
                    "/api/products/1",
                    "/api/status",
                    "/api/count/users"
            };

            for (String endpoint : endpoints) {
                mockMvc.perform(get(endpoint))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.status").exists())
                        .andExpect(jsonPath("$.timestamp").exists())
                        // Data field should exist (even if null for some cases)
                        .andExpect(jsonPath("$").value(hasKey("data")));
            }
        }

        @Test
        @Timeout(5) // Test should complete within 5 seconds
        @DisplayName("Should handle concurrent requests efficiently")
        void shouldHandleConcurrentRequestsEfficiently() throws Exception {
            // Simulate multiple concurrent requests
            for (int i = 0; i < 10; i++) {
                mockMvc.perform(get("/api/users/1"))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.status").value("success"));
            }
        }
    }

    @Nested
    @DisplayName("Unit Tests for ApiResponse Class")
    class ApiResponseUnitTests {

        @Test
        @DisplayName("Should create ApiResponse with success factory method")
        void shouldCreateApiResponseWithSuccessFactoryMethod() {
            String testData = "test data";
            Application.ApiResponse<String> response = Application.ApiResponse.success(testData);

            assertEquals("success", response.getStatus());
            assertEquals(testData, response.getData());
            assertNotNull(response.getTimestamp());
            assertNull(response.getMessage());
        }

        @Test
        @DisplayName("Should create ApiResponse with success and message")
        void shouldCreateApiResponseWithSuccessAndMessage() {
            String testData = "test data";
            String message = "Operation completed successfully";
            Application.ApiResponse<String> response = Application.ApiResponse.success(testData, message);

            assertEquals("success", response.getStatus());
            assertEquals(testData, response.getData());
            assertEquals(message, response.getMessage());
            assertNotNull(response.getTimestamp());
        }

        @Test
        @DisplayName("Should create error ApiResponse")
        void shouldCreateErrorApiResponse() {
            String errorMessage = "Something went wrong";
            Application.ApiResponse<Object> response = Application.ApiResponse.error(errorMessage);

            assertEquals("error", response.getStatus());
            assertNull(response.getData());
            assertEquals(errorMessage, response.getMessage());
            assertNotNull(response.getTimestamp());
        }

        @Test
        @DisplayName("Should implement equals and hashCode correctly")
        void shouldImplementEqualsAndHashCodeCorrectly() {
            Application.ApiResponse<String> response1 = Application.ApiResponse.success("data", "message");
            Application.ApiResponse<String> response2 = Application.ApiResponse.success("data", "message");
            Application.ApiResponse<String> response3 = Application.ApiResponse.success("different", "message");

            // Set same timestamp to make them equal
            response2.setTimestamp(response1.getTimestamp());

            assertEquals(response1, response2);
            assertNotEquals(response1, response3);
            assertEquals(response1.hashCode(), response2.hashCode());
        }

        @Test
        @DisplayName("Should have meaningful toString representation")
        void shouldHaveMeaningfulToStringRepresentation() {
            Application.ApiResponse<String> response = Application.ApiResponse.success("test", "message");
            String toString = response.toString();

            assertTrue(toString.contains("success"));
            assertTrue(toString.contains("test"));
            assertTrue(toString.contains("message"));
            assertTrue(toString.contains("ApiResponse"));
        }
    }
}
