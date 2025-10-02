# Expense Splitter Microservices Project Setup Guide

## Prerequisites
1. Java 17 or later
2. Maven 3.6 or later
3. MySQL 8.0 or later
4. Git (optional)

## Database Setup
1. Install MySQL if not already installed
2. Login to MySQL as root:
```bash
mysql -u root -p
```
3. Run the schema.sql file:
```bash
mysql -u root -p < schema.sql
```

## Service Configuration
Each service has its own database configuration in application.properties:

### User Service (Port: 8081)
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/user_db
spring.datasource.username=root
spring.datasource.password=your_password
```

### Group Service (Port: 8083)
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/group_db
spring.datasource.username=root
spring.datasource.password=your_password
```

### Expense Service (Port: 8082)
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/expense_db
spring.datasource.username=root
spring.datasource.password=your_password
```

### API Gateway (Port: 9090)
No database configuration needed.

## Running the Services

1. First, run the services in this order:

```bash
# Open 4 terminal windows, one for each service

# Terminal 1 - User Service
cd user-service
mvn spring-boot:run

# Terminal 2 - Group Service
cd group-service
mvn spring-boot:run

# Terminal 3 - Expense Service
cd expense-service
mvn spring-boot:run

# Terminal 4 - API Gateway
cd api-gateway
mvn spring-boot:run
```

## Testing the Services

### 1. Create a User
```bash
curl -X POST http://localhost:9090/api/users -H "Content-Type: application/json" -d '{
    "name": "Test User",
    "email": "test@example.com",
    "password": "password123"
}'
```

### 2. Create a Group
```bash
curl -X POST http://localhost:9090/api/groups -H "Content-Type: application/json" -d '{
    "name": "Test Group"
}'
```

### 3. Add User to Group
```bash
curl -X POST http://localhost:9090/api/groups/1/members/1
```

### 4. Create an Expense
```bash
curl -X POST http://localhost:9090/api/expenses -H "Content-Type: application/json" -d '{
    "groupId": 1,
    "paidBy": 1,
    "amount": 100.00,
    "description": "Test Expense"
}'
```

## API Endpoints

All requests should go through the API Gateway (http://localhost:9090)

### User Service Endpoints
- GET /api/users - Get all users
- GET /api/users/{id} - Get user by ID
- POST /api/users - Create new user
- PUT /api/users/{id} - Update user
- DELETE /api/users/{id} - Delete user

### Group Service Endpoints
- GET /api/groups - Get all groups
- GET /api/groups/{id} - Get group by ID
- POST /api/groups - Create new group
- PUT /api/groups/{id} - Update group
- DELETE /api/groups/{id} - Delete group
- POST /api/groups/{groupId}/members/{userId} - Add user to group
- DELETE /api/groups/{groupId}/members/{userId} - Remove user from group
- GET /api/groups/{groupId}/members - Get group members

### Expense Service Endpoints
- GET /api/expenses - Get all expenses
- GET /api/expenses/{id} - Get expense by ID
- POST /api/expenses - Create new expense
- PUT /api/expenses/{id} - Update expense
- DELETE /api/expenses/{id} - Delete expense
- GET /api/expenses/group/{groupId} - Get expenses by group
- GET /api/expenses/user/{userId} - Get expenses by user

## Troubleshooting

1. Database Connection Issues:
   - Verify MySQL is running
   - Check username/password in application.properties
   - Ensure databases are created

2. Service Connection Issues:
   - Verify all services are running
   - Check ports are not in use
   - Verify API Gateway routes

3. Common Errors:
   - Port already in use: Change port in application.properties
   - Database access denied: Check MySQL user permissions
   - Service unavailable: Ensure service is running