# E-Commerce Backend

A RESTful e-commerce backend built using **Java, Spring Boot, Spring Security, JWT and PostgreSQL**. The application provides APIs for user authentication, product and category management, shopping cart operations, address management and order processing.

## Features

- **User Authentication:** User registration, login and logout using JWT-based authentication.
- **Role-Based Access:** Support for User, Seller and Admin roles.
- **Product Management:** Create, update, delete, search and retrieve products.
- **Category Management:** Create, update, delete and retrieve product categories.
- **Shopping Cart:** Add products, update quantities, view cart details and remove products.
- **Address Management:** Add, retrieve, update and delete delivery addresses.
- **Order Management:** Order placement endpoint with payment-related information.
- **Product Images:** Upload and manage product images.
- **Pagination and Sorting:** Paginated product and category listings.
- **Exception Handling:** Centralized API exception handling and custom exceptions.
- **Data Validation:** Request validation using Jakarta Bean Validation.

## Tech Stack

| Technology | Purpose |
|---|---|
| Java 17 | Programming language |
| Spring Boot 4.0.5 | Backend framework |
| Spring Web | REST API development |
| Spring Data JPA | Database operations |
| Spring Security | Authentication and authorization |
| JWT | Token-based authentication |
| PostgreSQL | Relational database |
| Hibernate | ORM |
| Lombok | Boilerplate code reduction |
| ModelMapper | Object mapping |
| Maven | Dependency management |
| Jakarta Validation | Request validation |

## Project Structure

```text
ecommerceapp/
│
├── src/main/java/com/ecommerce/project/
│   │
│   ├── config/
│   │   └── Application configuration
│   │
│   ├── controller/
│   │   ├── AuthController.java
│   │   ├── ProductController.java
│   │   ├── CategoryController.java
│   │   ├── CartController.java
│   │   ├── OrderController.java
│   │   └── AdressController.java
│   │
│   ├── exceptions/
│   │   ├── APIException.java
│   │   ├── ResourceNotFoundException.java
│   │   └── MyGlobalExceptionHandler.java
│   │
│   ├── model/
│   │   ├── User.java
│   │   ├── Role.java
│   │   ├── Product.java
│   │   ├── Category.java
│   │   ├── Cart.java
│   │   ├── CartItem.java
│   │   ├── Address.java
│   │   ├── Order.java
│   │   ├── OrderItem.java
│   │   └── Payment.java
│   │
│   ├── payload/
│   │   └── Request and response DTOs
│   │
│   ├── repositories/
│   │   └── Spring Data JPA repositories
│   │
│   ├── security/
│   │   ├── config/
│   │   ├── jwt/
│   │   ├── request/
│   │   ├── response/
│   │   └── services/
│   │
│   └── util/
│       └── AuthUtil.java
│
├── src/main/resources/
│   └── application.properties
│
├── images/
├── pom.xml
└── mvnw
```

## Getting Started

### Prerequisites

Make sure you have the following installed:

- Java Development Kit (JDK) 17 or compatible
- PostgreSQL
- Maven (optional, as Maven Wrapper is included)
- IntelliJ IDEA or another Java IDE
- Postman (for API testing)

### 1. Clone the repository

```bash
git clone <YOUR_REPOSITORY_URL>
cd ecommerceapp
```

### 2. Create the PostgreSQL database

Open PostgreSQL and execute:

```sql
CREATE DATABASE ecommerce;
```

### 3. Configure application properties

Configure your database connection and JWT settings in `src/main/resources/application.properties`.

Use environment variables for credentials rather than committing secrets.

Example configuration:

```properties
spring.application.name=ecommerceapp

spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/ecommerce}
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=update
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect

spring.app.jwtSecret=${JWT_SECRET}
spring.app.jwtExpirationMs=86400000
spring.app.jwtCookieName=billa

project.image=images/
```

### 4. Run the application

Using Maven Wrapper:

**Windows:**
```bash
mvnw.cmd spring-boot:run
```

**Linux/macOS:**
```bash
./mvnw spring-boot:run
```

Alternatively:

```bash
mvn spring-boot:run
```

The application runs at:

```text
http://localhost:8080
```

## API Endpoints

All endpoints use the `/api` base path unless otherwise specified.

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/signup` | Register a new user |
| POST | `/api/auth/signin` | Authenticate user |
| POST | `/api/auth/signout` | Sign out |
| GET | `/api/auth/username` | Get current username |
| GET | `/api/auth/user` | Get authenticated user details |

### Products

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/public/products` | Get all products |
| GET | `/api/public/categories/{categoryId}/products` | Get products by category |
| GET | `/api/public/products/keyword/{Keyword}` | Search products |
| POST | `/api/admin/categories/{categoryId}/products` | Add product |
| PUT | `/api/admin/products/{productId}` | Update product |
| DELETE | `/api/admin/products/{productId}` | Delete product |
| PUT | `/api/products/{productId}/image` | Upload/update product image |

Product and category listing endpoints support pagination and sorting through query parameters:

- `pageNumber`
- `pageSize`
- `sortBy`
- `sortOrder`

### Categories

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/public/categories` | Get all categories |
| POST | `/api/public/categories` | Create category |
| PUT | `/api/public/categories/{categoryId}` | Update category |
| DELETE | `/api/admin/categories/{categoryId}` | Delete category |

### Shopping Cart

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/carts/products/{productId}/quantity/{quantity}` | Add product to cart |
| GET | `/api/carts` | Get all carts |
| GET | `/api/carts/users/cart` | Get current user's cart |
| PUT | `/api/cart/products/{productId}/quantity/{operation}` | Update product quantity |
| DELETE | `/api/carts/{cartId}/product/{productId}` | Remove product from cart |

### Address Management

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/address` | Add address |
| GET | `/api/address` | Get addresses |
| GET | `/api/address/{address}` | Get address by ID |
| GET | `/api/user/address` | Get current user's addresses |
| PUT | `/api/address/{addressid}` | Update address |
| DELETE | `/api/address/{addressid}` | Delete address |

### Orders

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/order/users/payments/{paymentMethod}` | Place an order |

The order request accepts an address ID and payment-related information through `OrderRequestDto`.

## Authentication and Security

The application uses Spring Security with JWT authentication.

- Passwords are encrypted using BCrypt.
- JWT tokens are generated during successful authentication.
- Authentication is handled through an HTTP cookie.
- The application uses stateless session management.
- User roles include `ROLE_USER`, `ROLE_SELLER` and `ROLE_ADMIN`.
- Authenticated user information is accessed through the security context.

## Database Entities

The application uses PostgreSQL with JPA/Hibernate for persistence.

Main entities include:

- **User:** Stores user credentials and account information.
- **Role:** Defines application user roles.
- **Product:** Stores product details, pricing, inventory and images.
- **Category:** Groups products into categories.
- **Cart:** Represents a user's shopping cart.
- **CartItem:** Stores products and quantities within a cart.
- **Address:** Stores customer delivery addresses.
- **Order:** Stores order information and status.
- **OrderItem:** Represents individual products in an order.
- **Payment:** Stores payment method and payment gateway-related information.

## Error Handling

The application includes centralized exception handling with custom exceptions for API errors and resources that cannot be found.

## Future Improvements

- Integrate a live payment gateway such as Razorpay or Stripe.
- Complete and test the order placement and order history workflows.
- Add comprehensive unit and integration tests.
- Improve API documentation using Swagger/OpenAPI.
- Implement more granular role-based authorization.
- Add product reviews, ratings and wishlists.
- Add Docker support for easier deployment.
- Improve image validation and storage management.
