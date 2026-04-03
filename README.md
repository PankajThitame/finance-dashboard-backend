# Finance Dashboard Backend System

A clean and well-structured backend system designed to demonstrate backend architecture, role-based access control, and financial data processing. This project provides RESTful APIs to manage users, roles, financial records (Income/Expense), and dashboard analytics.

---

## 🚀 Key Features

### 1. User & Role Management

* Register, login, and manage users
* Assign roles: VIEWER, ANALYST, ADMIN

### 2. Authentication & Security (JWT + Refresh Tokens)

* Stateless authentication using **JWT Access Tokens**
* **Refresh Token Rotation** for secure session persistence
* Secure API access using Spring Security
* Role-based authorization enforced at API level

### 3. Role-Based Access Control (RBAC)

* **VIEWER**: Can view only their own financial records
* **ANALYST**: Can view their own records and access dashboard analytics
* **ADMIN**: Full access to all users and all financial records

### 4. Data Ownership & Privacy

* Non-admin users can access only their own data
* Admin has access to all records

### 5. Financial Record Management

* Full CRUD operations for transactions
* Soft delete to preserve historical data
* Filtering by type, category, date range
* Keyword-based search

### 6. Dashboard Analytics

Real-time aggregated insights:

* Total income and expenses
* Net balance
* Category-wise breakdown
* Monthly trends
* Recent transactions

(All values are dynamically calculated using database queries)

### 7. API Protection & Performance

* **Rate Limiting**: Built-in protection using Bucket4j (50 requests/min per IP)
* **Data Seeding**: Automatic population of 250 realistic transactions on startup

### 8. API Documentation

* Swagger UI for testing and exploring APIs

---

## 🧠 Design Decisions & Assumptions

* Role-based access control is enforced using Spring Security.
* Data ownership ensures users can only access their own records.
* Soft delete is used instead of hard delete to maintain data integrity.
* Aggregation queries are used for dashboard insights.
* JWT-based authentication is used to keep the system stateless and simple.

---

## 🔐 Authentication Flow

1. User logs in using email and password
2. Server generates a **JWT Access Token** and a **Refresh Token**
3. Client sends Access Token in Authorization header
4. Client can use Refresh Token to get a new Access Token without re-logging
5. Access is granted based on user role

---

## 🛠 Tech Stack

* Java 21
* Spring Boot 3.2.4
* Spring Security
* Spring Data JPA (Hibernate)
* MySQL
* jjwt
* Bucket4j (Rate Limiting)
* Springdoc OpenAPI (Swagger)
* Maven
* Lombok

---

## ⚙️ Setup Instructions

### Prerequisites

* Java 21
* Maven
* MySQL

---

### Database Configuration

Update `application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/zorvyn_assignment?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=root
```

---

### Build and Run

```bash
mvn clean install
mvn spring-boot:run
```

Server runs at:

```
http://localhost:8080
```

---

## 📖 API Documentation

* Swagger UI:
  http://localhost:8080/swagger-ui/index.html

---

## 📌 Key Endpoints

| Category  | Endpoint                   | Description                       |
| --------- | -------------------------- | --------------------------------- |
| Auth      | POST /api/auth/login       | Login and receive Access + Refresh|
| Auth      | POST /api/auth/refresh     | Generate new token using Refresh  |
| Records   | GET /api/records           | List records with filters         |
| Dashboard | GET /api/dashboard/summary | Get analytics                     |
| Users     | GET /api/users             | Admin only                        |

---

## ✅ Testing

Comprehensive unit tests implemented using JUnit and Mockito covering:

* Authentication & Refresh Token logic
* Role-based access
* Record operations
* Dashboard calculations
* Security & Validation (@WebMvcTest)

Run tests:

```bash
mvn test
```

---

## 🔮 Future Improvements

* More comprehensive test coverage
* Docker-based deployment
* Integration with ELK stack for monitoring

---

## 🎯 Conclusion

This project focuses on building a clean, maintainable backend system with proper access control, data handling, and API design. It demonstrates practical backend concepts such as authentication, role-based authorization, filtering, and aggregation.
