# Wallet System API

## Overview

This project implements a digital wallet system that supports:

1. User registration and account creation
2. Wallet funding (admin interface)
3. Login with device management and session handling
4. Transaction PIN setup
5. Intra-wallet transfers
6. Balance inquiry
7. Built using Spring Boot, Hibernate/JPA, and H2 Database (for development/testing).

## Features

### 1. User Management

* Create user accounts
* Login with device validation
* Password and PIN authentication

### 2. Wallet Operations

* Fund wallets (admin and any onboarded user)
* Check wallet balance
* Intra-wallet transfers with PIN verification

### 3. Security

* Session management with timeout
* Password hashing using PasswordEncoder
* Device-based login validation

### 4.Data Persistence

* JPA Entities: User, Account, WalletBalance, Device
* Repositories: UserRepo, AccountRepo, WalletBalanceRepo, DeviceRepo

## Tech Stack

* Java 17
* Spring Boot 3
* Spring Data JPA (Hibernate)
* H2 Database (in-memory)
* Maven
* Lombok

## Getting Started

### Prerequisites

* Java 17+
* Maven 3.8+
* IDE (IntelliJ IDEA, Eclipse, or VS Code)

## Clone the repository

* git clone https://github.com/yourusername/wallet-system.git
* cd wallet-system

## Configuration

Add the following in application.properties:

### H2 Database

spring.datasource.url=jdbc:h2:mem:walletdb
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# Admin credentials

* admin.email=admin@wallet.com
* admin.password=Admin@123

## Run the application

mvn spring-boot:run

# API Endpoints

### Authentication

* Login

POST /api/auth/login

- Body:

{

"email": "user@example.com",

"password": "password123",

"deviceDto": {

"deviceId": "device123",

"deviceName": "Samsung S21",

"deviceModel": "Galaxy S21"

}

}

Response:

{

"sessionId": "1234567890",

"newDevice": true,

"accountNumber": "1000000001"

}

* Wallet
* Fund Wallet (Admin Interface)

POST /api/admin/fund-wallet

Params:

sessionId=<admin-session-id>

accountNumber=1000000001

amount=5000

Response:
"Wallet funded successfully. New balance: 5000.00"

* Check Balance

GET /api/wallet/balance

Params:

sessionId=<user-session-id>
deviceId=<user-device-id>
Response:
5000.00

* Set Transaction PIN

POST /api/set-transaction-pin

Body:

{

"sessionId": "<user-session-id>",

"deviceId": "<device-id>",

"pin": "1234",

"repeatPin": "1234"

}

Response:
"Transaction PIN set successfully"

* Transfers
  Intra-Wallet Transfer

POST api/wallet/transfer/intra

Body:

{

"sessionId": "<user-session-id>",

"deviceId": "<device-id>",

"destinationAccountNumber": "1000000002",

"amount": 1000,

"pin": "1234",

"narration": "Payment"

}

Response:

{

"responseCode": "00",

"message": "Transfer successful",

"reference": "TRX123456"

}

- Folder Structure
- src/main/java
- └── com.example.wallet
- ├── controller # API Controllers
- ├── service # Business Logic
- ├── repository # JPA Repositories
- ├── model # Entities
- ├── exception # Custom Exceptions
- └── config # Configuration Classes

## Notes

All sensitive credentials should be stored in application.properties or environment variables.

Sessions are valid for 5 minutes by default.

Admins and regular users can fund wallets directly.

## Testing

H2 console available at: http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:walletdb

## License

This project is licensed under the MIT License.

