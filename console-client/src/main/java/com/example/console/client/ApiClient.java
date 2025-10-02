package com.example.console.client;

import com.example.console.model.Expense;
import com.example.console.model.Group;
import com.example.console.model.User;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class ApiClient {
    private final String baseUrl;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    // Constructor with configurable base URL
    public ApiClient(String baseUrl) {
        this.baseUrl = baseUrl != null ? baseUrl : "http://localhost:8080";
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.objectMapper = new ObjectMapper();
    }

    // Default constructor for backward compatibility
    public ApiClient() {
        this("http://localhost:8080");
    }

    // User Operations
    public ApiResponse<User> createUser(User user) {
        return executeRequest(() -> {
            String json = objectMapper.writeValueAsString(user);
            HttpRequest request = buildPostRequest("/users", json);
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return parseResponse(response, new TypeReference<User>() {}, "user");
        });
    }

    public ApiResponse<List<User>> getAllUsers() {
        return executeRequest(() -> {
            HttpRequest request = buildGetRequest("/users");
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return parseListResponse(response, "users", new TypeReference<List<User>>() {});
        });
    }

    public ApiResponse<User> getUserById(int userId) {
        return executeRequest(() -> {
            HttpRequest request = buildGetRequest("/users/" + userId);
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return parseResponse(response, new TypeReference<User>() {}, "user");
        });
    }

    public ApiResponse<User> updateUser(int userId, User user) {
        return executeRequest(() -> {
            String json = objectMapper.writeValueAsString(user);
            HttpRequest request = buildPutRequest("/users/" + userId, json);
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return parseResponse(response, new TypeReference<User>() {}, "user");
        });
    }

    public ApiResponse<Void> deleteUser(int userId) {
        return executeRequest(() -> {
            HttpRequest request = buildDeleteRequest("/users/" + userId);
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return parseVoidResponse(response);
        });
    }

    // Group Operations
    public ApiResponse<Group> createGroup(Group group) {
        return executeRequest(() -> {
            String json = objectMapper.writeValueAsString(group);
            HttpRequest request = buildPostRequest("/groups", json);
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return parseResponse(response, new TypeReference<Group>() {}, "group");
        });
    }

    public ApiResponse<List<Group>> getAllGroupsWithMembers() {
        return executeRequest(() -> {
            HttpRequest request = buildGetRequest("/groups/with-members");
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return parseListResponse(response, "groups", new TypeReference<List<Group>>() {});
        });
    }

    public ApiResponse<Group> getGroupById(int groupId) {
        return executeRequest(() -> {
            HttpRequest request = buildGetRequest("/groups/" + groupId);
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return parseResponse(response, new TypeReference<Group>() {}, "group");
        });
    }

    public ApiResponse<Void> addUserToGroup(int groupId, int userId) {
        return executeRequest(() -> {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/groups/" + groupId + "/members/" + userId))
                    .timeout(Duration.ofSeconds(30))
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return parseVoidResponse(response);
        });
    }

    public ApiResponse<Void> removeUserFromGroup(int groupId, int userId) {
        return executeRequest(() -> {
            HttpRequest request = buildDeleteRequest("/groups/" + groupId + "/members/" + userId);
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return parseVoidResponse(response);
        });
    }

    public ApiResponse<Void> deleteGroup(int groupId) {
        return executeRequest(() -> {
            HttpRequest request = buildDeleteRequest("/groups/" + groupId);
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return parseVoidResponse(response);
        });
    }

    // Expense Operations
    public ApiResponse<Expense> createExpense(Expense expense) {
        return executeRequest(() -> {
            String json = objectMapper.writeValueAsString(expense);
            HttpRequest request = buildPostRequest("/expenses", json);
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return parseResponse(response, new TypeReference<Expense>() {}, "expense");
        });
    }

    public ApiResponse<List<Expense>> getExpensesByGroup(int groupId) {
        return executeRequest(() -> {
            HttpRequest request = buildGetRequest("/expenses/group/" + groupId);
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return parseListResponse(response, "expenses", new TypeReference<List<Expense>>() {});
        });
    }

    public ApiResponse<Expense> getExpenseById(int expenseId) {
        return executeRequest(() -> {
            HttpRequest request = buildGetRequest("/expenses/" + expenseId);
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return parseResponse(response, new TypeReference<Expense>() {}, "expense");
        });
    }

    public ApiResponse<Expense> updateExpense(int expenseId, Expense expense) {
        return executeRequest(() -> {
            String json = objectMapper.writeValueAsString(expense);
            HttpRequest request = buildPutRequest("/expenses/" + expenseId, json);
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return parseResponse(response, new TypeReference<Expense>() {}, "expense");
        });
    }

    public ApiResponse<Void> deleteExpense(int expenseId) {
        return executeRequest(() -> {
            HttpRequest request = buildDeleteRequest("/expenses/" + expenseId);
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return parseVoidResponse(response);
        });
    }

    public ApiResponse<Map<String, Object>> calculateBalances(int groupId) {
        return executeRequest(() -> {
            HttpRequest request = buildGetRequest("/expenses/group/" + groupId + "/balances");
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            
            JsonNode responseNode = objectMapper.readTree(response.body());
            boolean success = responseNode.get("success").asBoolean();
            String message = responseNode.get("message").asText();
            
            if (success) {
                Map<String, Object> data = objectMapper.convertValue(responseNode, new TypeReference<Map<String, Object>>() {});
                return new ApiResponse<>(true, message, data);
            } else {
                return new ApiResponse<>(false, message, null);
            }
        });
    }

    // Async versions for better performance
    public CompletableFuture<ApiResponse<List<User>>> getAllUsersAsync() {
        return CompletableFuture.supplyAsync(this::getAllUsers);
    }

    public CompletableFuture<ApiResponse<List<Group>>> getAllGroupsWithMembersAsync() {
        return CompletableFuture.supplyAsync(this::getAllGroupsWithMembers);
    }

    // Helper methods for building requests
    private HttpRequest buildGetRequest(String endpoint) {
        return HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + endpoint))
                .timeout(Duration.ofSeconds(30))
                .GET()
                .build();
    }

    private HttpRequest buildPostRequest(String endpoint, String json) {
        return HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + endpoint))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(30))
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
    }

    private HttpRequest buildPutRequest(String endpoint, String json) {
        return HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + endpoint))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(30))
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();
    }

    private HttpRequest buildDeleteRequest(String endpoint) {
        return HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + endpoint))
                .timeout(Duration.ofSeconds(30))
                .DELETE()
                .build();
    }

    // Enhanced error handling with specific exception types
    private <T> ApiResponse<T> executeRequest(RequestExecutor<T> executor) {
        try {
            return executor.execute();
        } catch (IOException e) {
            return new ApiResponse<>(false, "Network error: " + e.getMessage(), null);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new ApiResponse<>(false, "Request interrupted: " + e.getMessage(), null);
        } catch (Exception e) {
            return new ApiResponse<>(false, "Unexpected error: " + e.getMessage(), null);
        }
    }

    // Functional interface for request execution
    @FunctionalInterface
    private interface RequestExecutor<T> {
        ApiResponse<T> execute() throws Exception;
    }

    // Enhanced response parsing methods
    private <T> ApiResponse<T> parseResponse(HttpResponse<String> response, TypeReference<T> typeRef, String expectedDataField) throws IOException {
        JsonNode responseNode = objectMapper.readTree(response.body());
        boolean success = responseNode.get("success").asBoolean();
        String message = responseNode.get("message").asText();
        
        if (success && responseNode.has(expectedDataField)) {
            T data = objectMapper.convertValue(responseNode.get(expectedDataField), typeRef);
            return new ApiResponse<>(true, message, data);
        }
        
        return new ApiResponse<>(false, message, null);
    }

    private <T> ApiResponse<T> parseListResponse(HttpResponse<String> response, String dataField, TypeReference<T> typeRef) throws IOException {
        JsonNode responseNode = objectMapper.readTree(response.body());
        boolean success = responseNode.get("success").asBoolean();
        String message = responseNode.get("message").asText();
        
        if (success && responseNode.has(dataField)) {
            T data = objectMapper.convertValue(responseNode.get(dataField), typeRef);
            return new ApiResponse<>(true, message, data);
        }
        
        return new ApiResponse<>(false, message, null);
    }

    private ApiResponse<Void> parseVoidResponse(HttpResponse<String> response) throws IOException {
        JsonNode responseNode = objectMapper.readTree(response.body());
        boolean success = responseNode.get("success").asBoolean();
        String message = responseNode.get("message").asText();
        
        return new ApiResponse<>(success, message, null);
    }

    // Configuration methods
    public String getBaseUrl() {
        return baseUrl;
    }

    // Response wrapper class with additional utility methods
    public static class ApiResponse<T> {
        private final boolean success;
        private final String message;
        private final T data;

        public ApiResponse(boolean success, String message, T data) {
            this.success = success;
            this.message = message;
            this.data = data;
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public T getData() { return data; }

        // Utility methods
        public T getDataOrThrow() {
            if (!success) {
                throw new RuntimeException("API call failed: " + message);
            }
            return data;
        }

        public T getDataOrDefault(T defaultValue) {
            return success ? data : defaultValue;
        }

        @Override
        public String toString() {
            return String.format("ApiResponse{success=%s, message='%s', data=%s}", 
                    success, message, data);
        }
    }
}