# Claim Connect – Healthcare Insurance Claim Management System

## Overview

**Claim Connect** is a microservices-based Healthcare Insurance Claim Management System developed using Java and Spring Boot. It connects Patients, Hospitals, and Insurance Companies through a centralized platform to manage healthcare insurance claims efficiently.

The application allows patients to register and manage their accounts, hospitals to create insurance claims on behalf of patients, and insurance companies to review, approve, reject, or revert claims.

The system uses a microservices architecture to separate business responsibilities into independent services. Spring Cloud Gateway handles incoming API requests, Eureka Server provides service discovery, and Spring Cloud Config Server manages centralized application configuration.

## Key Features

### 1. Patient Management
- Patient registration and login.
- JWT-based authentication.
- Retrieve patient details using patient ID or email.
- Update patient password.
- Delete patient accounts.
- View insurance claims associated with a patient.
- View hospital and insurance company details.
- Accept, reject, or revert insurance claims.

### 2. Hospital Management
- Hospital registration and login.
- JWT-based authentication.
- Retrieve hospital profile information.
- Update hospital password.
- Delete hospital accounts.
- Retrieve patient information.
- Retrieve insurance company information.
- Generate new insurance claims for patients.
- Update existing claim information.
- View claims associated with a hospital.

### 3. Insurance Company Management
- Insurance company registration and login.
- JWT-based authentication.
- Retrieve insurance company profile information.
- Update company details and password.
- Delete insurance company accounts.
- View registered insurance companies.
- Retrieve patient and hospital information.
- View insurance claims assigned to the company.
- Approve, reject, or revert insurance claims.

### 4. Insurance Claim Management
- Create new insurance claims.
- Retrieve claims using:
  - Claim ID
  - Patient ID
  - Hospital ID
  - Insurance Company ID
- Update existing claim information.
- Track claim status and status messages.
- Maintain information about the last user who updated a claim.

### 5. Authentication and Authorization
- JWT-based authentication.
- Role-based access control for Patients, Hospitals, and Insurance Companies.
- Password encryption using BCrypt.
- Centralized authentication filtering through Spring Cloud Gateway.
- Authorization based on user roles and requested API paths.
- Stateless authentication using Spring Security.

### 6. Microservices Infrastructure
- API Gateway for centralized request routing.
- Eureka Server for service discovery.
- Spring Cloud Config Server for centralized configuration.
- OpenFeign for communication between microservices.
- Load-balanced service communication using Eureka.

### 7. API Documentation
- Swagger UI integration.
- OpenAPI documentation for individual microservices.
- Centralized Swagger UI configuration through the API Gateway.

---

## Technology Stack

| Category | Technologies |
|---|---|
| Programming Language | Java 17 |
| Backend Framework | Spring Boot 4.2.0 |
| Microservices | Spring Cloud |
| API Gateway | Spring Cloud Gateway (WebFlux) |
| Service Discovery | Netflix Eureka |
| Configuration Management | Spring Cloud Config |
| Inter-service Communication | OpenFeign |
| Security | Spring Security |
| Authentication | JWT |
| Password Encryption | BCrypt |
| ORM | Hibernate |
| Persistence | Spring Data JPA |
| Database | MySQL |
| API Documentation | Swagger / OpenAPI |
| Build Tool | Maven |
| Development IDE | Eclipse IDE |

---

## System Architecture

Claim Connect follows a microservices architecture in which each service is responsible for a specific business function.

### Architecture Diagram

```mermaid
flowchart TD
    A[Client / API Consumer] --> B[API Gateway :8085]
    B --> C[Eureka Server :8761]
    B --> D[Patient Service :8083]
    B --> E[Hospital Service :8081]
    B --> F[Insurance Company Service :8084]
    B --> G[Claim Request Service :8082]
    H[Config Server :8080] -. Configuration .-> D
    H -. Configuration .-> E
    H -. Configuration .-> F
    H -. Configuration .-> G
    D <--> G
    E <--> G
    F <--> G
    D <--> E
    D <--> F
    E <--> F
    D --> I[(MySQL Database)]
    E --> I
    F --> I
    G --> I
```

*The diagram represents the main service responsibilities and communication relationships. Service discovery is used for load-balanced service routing.*

### Microservices Description

| Microservice | Port | Responsibility |
|---|---:|---|
| ApiGateWay | 8085 | Centralized API routing and authentication filtering |
| EurekaServer | 8761 | Service registration and discovery |
| ConfigServer | 8080 | Centralized configuration management |
| PatientService | 8083 | Patient registration, authentication and claim operations |
| HospitalService | 8081 | Hospital management and claim generation |
| InsuranceCompanyService | 8084 | Insurance company management and claim processing |
| ClaimRequestService | 8082 | Centralized insurance claim management |

---

## Project Structure

```text
Claim_Connect_Proj/
│
├── ApiGateWay/
│   ├── src/main/java/com/gateway/
│   │   ├── config/
│   │   │   └── SwaggerConfig.java
│   │   ├── filter/
│   │   │   ├── AuthenticationFilter.java
│   │   │   └── RouteValidator.java
│   │   ├── utils/
│   │   │   └── JwtUtils.java
│   │   └── ApiGateWayApplication.java
│   └── pom.xml
│
├── EurekaServer/
│   ├── src/main/java/
│   │   └── EurekaServerApplication.java
│   ├── src/main/resources/
│   │   └── application.properties
│   └── pom.xml
│
├── ConfigServer/
│   ├── src/main/java/
│   │   └── ConfigServerApplication.java
│   ├── src/main/resources/
│   │   └── application.properties
│   └── pom.xml
│
├── PatientService/
│   ├── src/main/java/com/patient/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── entity/
│   │   ├── exception/
│   │   ├── filter/
│   │   ├── repo/
│   │   ├── service/
│   │   ├── utils/
│   │   └── PatientServiceApplication.java
│   ├── src/main/resources/
│   └── pom.xml
│
├── HospitalService/
│   ├── src/main/java/com/hospital/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── entity/
│   │   ├── exception/
│   │   ├── filter/
│   │   ├── repo/
│   │   ├── service/
│   │   ├── utils/
│   │   └── HospitalServiceApplication.java
│   ├── src/main/resources/
│   └── pom.xml
│
├── InsuranceCompanyService/
│   ├── src/main/java/com/insurancecompany/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── entity/
│   │   ├── exception/
│   │   ├── filter/
│   │   ├── repo/
│   │   ├── service/
│   │   ├── utils/
│   │   └── InsuranceCompanyServiceApplication.java
│   ├── src/main/resources/
│   └── pom.xml
│
└── ClaimRequestService/
    ├── src/main/java/com/claimrequest/
    │   ├── controller/
    │   ├── entity/
    │   ├── exception/
    │   ├── repo/
    │   ├── service/
    │   └── ClaimRequestServiceApplication.java
    ├── src/main/resources/
    └── pom.xml
```

---

## How the System Works

### 1. Patient Registration and Authentication

1. A patient registers through the Patient Service.
2. Patient details are stored in the MySQL database.
3. Passwords are encrypted using BCrypt.
4. The patient authenticates using their registered email and password.
5. After successful authentication, the application generates a JWT token.
6. The token is used to access protected APIs.

### 2. Hospital Creates an Insurance Claim

1. A hospital registers and authenticates with the system.
2. The hospital retrieves the required patient information.
3. The hospital creates an insurance claim for the patient.
4. The Hospital Service communicates with the Claim Request Service through OpenFeign.
5. The Claim Request Service saves the claim information.
6. The claim becomes available for the associated patient and insurance company.

### 3. Patient Reviews the Claim

1. The patient logs into the application.
2. The patient retrieves their insurance claims.
3. The patient can accept, reject, or revert a claim.
4. The claim status and status message are updated through the Claim Request Service.

### 4. Insurance Company Processes the Claim

1. The insurance company authenticates with the system.
2. It retrieves claims associated with its company ID.
3. It reviews the claim details.
4. It can approve, reject, or revert the claim.
5. The updated claim information is stored in the Claim Request Service.

---

## Claim Status Management

The application maintains claim status information using the `status`, `statusMessage`, and `lastUpdatedBy` fields.

The implemented operations include:

| Operation | Description |
|---|---|
| Create | Hospital generates a new claim |
| Accept | Patient accepts and forwards the claim |
| Approve | Insurance company approves the claim |
| Reject | Patient or insurance company rejects the claim |
| Revert | Patient or insurance company reverts the claim with a message |
| Update | Existing claim information is modified |

---

## API Endpoints

All application APIs can be accessed through the API Gateway running on port `8085`.

**Base URL:**

```text
http://localhost:8085
```

### Patient Service

Base path: `/api/patient`

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | `/signup` | Register a patient |
| POST | `/authenticate` | Generate authentication token |
| POST | `/login` | Patient login |
| GET | `/getPatientById/{patientId}` | Retrieve patient by ID |
| GET | `/getPatientByEmail?email={email}` | Retrieve patient by email |
| PUT | `/updatePassword` | Update patient password |
| DELETE | `/deletePatient/{id}` | Delete patient |
| GET | `/getClaims` | Retrieve patient's claims |
| PUT | `/acceptClaim/{id}` | Accept a claim |
| PUT | `/rejectClaim/{id}` | Reject a claim |
| PUT | `/revertClaim/{id}` | Revert a claim |
| GET | `/getHospitalById/{hospitalId}` | Retrieve hospital details |
| GET | `/getIcById/{insuranceCompId}` | Retrieve insurance company details |

### Hospital Service

Base path: `/api/hospital`

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | `/signup` | Register a hospital |
| POST | `/authenticate` | Generate authentication token |
| POST | `/login` | Hospital login |
| GET | `/getHospital` | Retrieve authenticated hospital |
| GET | `/getHospitalById/{id}` | Retrieve hospital by ID |
| PUT | `/updatePassword` | Update hospital password |
| DELETE | `/deleteHospital/{id}` | Delete hospital |
| POST | `/addClaim` | Generate an insurance claim |
| PUT | `/updateClaim` | Update an existing claim |
| GET | `/getClaimsByHospitalId` | Retrieve hospital claims |
| GET | `/getPatientByEmail?email={email}` | Retrieve patient by email |
| GET | `/getPatientById/{patientId}` | Retrieve patient by ID |
| GET | `/getIcById/{insuranceCompId}` | Retrieve insurance company details |

### Insurance Company Service

Base path: `/api/insuranceComp`

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | `/signup` | Register an insurance company |
| POST | `/authenticate` | Generate authentication token |
| POST | `/login` | Insurance company login |
| GET | `/getIc` | Retrieve authenticated company |
| GET | `/getIcById/{id}` | Retrieve company by ID |
| PUT | `/update` | Update company details |
| PUT | `/updatePassword` | Update company password |
| DELETE | `/{id}` | Delete insurance company |
| GET | `/getClaimsByInsuranceCompId` | Retrieve company claims |
| PUT | `/approveClaim/{claimId}` | Approve a claim |
| PUT | `/rejectClaim/{claimId}` | Reject a claim |
| PUT | `/revertClaim/{claimId}` | Revert a claim |
| GET | `/getAllICs` | Retrieve all insurance companies |
| GET | `/getHospitalById/{hospitalId}` | Retrieve hospital details |
| GET | `/getPatientById/{patientId}` | Retrieve patient details |

### Claim Request Service

Base path: `/api/claims`

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | `/save` | Create or update a claim |
| GET | `/getClaimsByHospitalId/{hospitalId}` | Retrieve claims by hospital ID |
| GET | `/getClaimsByPatientId/{patientId}` | Retrieve claims by patient ID |
| GET | `/getClaimsByInsuranceCompId/{insuranceCompId}` | Retrieve claims by insurance company ID |
| GET | `/findById/{id}` | Retrieve a claim by ID |

*Note: The endpoints above reflect the controller mappings in the source code. Authentication requirements and request parameters should be checked against the respective controller and gateway configurations.*

---

## Database Configuration

The project uses MySQL with Spring Data JPA and Hibernate.

**Database name:**

```sql
claim_connect
```

Create the database using:

```sql
CREATE DATABASE claim_connect;
```

The application services use the following database URL:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/claim_connect?createDatabaseIfNotExist=true
```

Database username, password, and other environment-specific settings should be configured through the external Spring Cloud Config Server repository.

The main entities include:

- Patient
- Hospital
- InsuranceCompany
- ClaimRequest

The application uses JPA repositories for database operations.

---

## Installation and Setup

### Prerequisites

Make sure the following software is installed:

- Java Development Kit (JDK) 17
- MySQL Server
- Maven
- Eclipse IDE or IntelliJ IDEA
- Git

### Step 1: Clone the Repository

```bash
git clone https://github.com/Anil951608/Claim_Connect_Proj.git
```

```bash
cd Claim_Connect_Proj
```

### Step 2: Configure MySQL

Start your MySQL server and create the database:

```sql
CREATE DATABASE claim_connect;
```

Configure your database credentials in the external configuration repository used by the Config Server.

### Step 3: Configure Spring Cloud Config Server

The Config Server retrieves application configurations from a Git repository.

The current application configuration points to:

```text
https://github.com/Anil951608/ConfigServer.git
```

Make sure this repository is accessible and contains the configuration files required by the individual microservices.

If you use your own configuration repository, update the Git URI in:

```text
ConfigServer/src/main/resources/application.properties
```

### Step 4: Start Eureka Server

Navigate to the EurekaServer directory:

```bash
cd EurekaServer
```

Run:

```bash
mvn spring-boot:run
```

Eureka Dashboard:

```text
http://localhost:8761
```

### Step 5: Start Config Server

Navigate to the ConfigServer directory:

```bash
cd ConfigServer
```

Run:

```bash
mvn spring-boot:run
```

Config Server:

```text
http://localhost:8080
```

### Step 6: Start the Business Microservices

Start the following applications individually:

**Patient Service**

```bash
cd PatientService
mvn spring-boot:run
```

**Hospital Service**

```bash
cd HospitalService
mvn spring-boot:run
```

**Insurance Company Service**

```bash
cd InsuranceCompanyService
mvn spring-boot:run
```

**Claim Request Service**

```bash
cd ClaimRequestService
mvn spring-boot:run
```

### Step 7: Start API Gateway

Navigate to the ApiGateWay directory:

```bash
cd ApiGateWay
```

Run:

```bash
mvn spring-boot:run
```

The API Gateway will be available at:

```text
http://localhost:8085
```

**Important:** Run each application in a separate terminal or IDE launch configuration. Start Eureka and Config Server before starting the business services, and start the API Gateway after its dependent services are available.

---

## API Documentation – Swagger

Claim Connect integrates Swagger/OpenAPI to document and test the REST APIs.

Once the services and API Gateway are running, access:

```text
http://localhost:8085/swagger-ui.html
```

The Swagger UI provides documentation for:

- Patient Service
- Hospital Service
- Claim Request Service
- Insurance Company Service

For protected APIs, provide the JWT bearer token where authentication is required.

---

## Security Implementation

The project implements authentication and authorization using Spring Security and JWT.

### Authentication Flow

1. Users register with their respective services.
2. Passwords are encrypted using BCrypt.
3. Users authenticate with their credentials.
4. The respective service generates a JWT.
5. The client sends the token in the Authorization header.

Example:

```http
Authorization: Bearer <your-jwt-token>
```

### Authorization Flow

1. API Gateway receives the incoming request.
2. AuthenticationFilter checks whether the endpoint requires authentication.
3. The JWT token is validated.
4. User ID and role are extracted from the token.
5. Role-based access rules are checked against the requested API path.
6. The request is forwarded to the corresponding microservice when authorized.

---

## Inter-Service Communication

The application uses Spring Cloud OpenFeign for communication between microservices.

Examples include:

- Patient Service communicates with Hospital Service.
- Patient Service communicates with Insurance Company Service.
- Patient Service communicates with Claim Request Service.
- Hospital Service communicates with Patient Service, Insurance Company Service, and Claim Request Service.
- Insurance Company Service communicates with Patient Service, Hospital Service, and Claim Request Service.

Eureka provides service discovery, while the API Gateway uses service names for load-balanced routing.

---

## Exception Handling

The project includes centralized exception-handling classes within the individual business services.

Examples include:

- ResourceNotFoundException
- InvalidCredentialsException
- UnauthorizedAccessException
- ClaimNotFoundException
- GlobalExceptionHandler

These components help handle application errors and return structured API responses.

---

## Future Enhancements

Potential improvements for the project include:

- Integrating email and SMS notifications for claim status updates.
- Adding document upload functionality for medical bills and supporting claim documents.
- Implementing automated insurance claim validation.
- Adding payment and reimbursement tracking.
- Developing a frontend dashboard for patients, hospitals, and insurance companies.
- Adding Docker containerization and deployment automation.
- Implementing centralized monitoring and distributed tracing.
- Adding comprehensive integration and end-to-end tests.

---

## Learning Outcomes

Through this project, the following concepts were implemented and explored:

- Building RESTful APIs using Spring Boot.
- Designing a microservices-based application.
- Implementing JWT authentication and role-based authorization.
- Working with Spring Security and BCrypt password encoding.
- Implementing inter-service communication using OpenFeign.
- Configuring service discovery using Netflix Eureka.
- Implementing centralized configuration using Spring Cloud Config.
- Routing requests through Spring Cloud Gateway.
- Integrating MySQL using Spring Data JPA and Hibernate.
- Documenting REST APIs using Swagger/OpenAPI.
- Implementing exception handling and DTO-based data transfer.

---

## Author

**Anil**

GitHub: [Anil951608](https://github.com/Anil951608)

Project: **Claim Connect – Healthcare Insurance Claim Management System**

---

## License

This project is developed for educational and learning purposes. Add an appropriate open-source license if you intend to distribute or reuse the project under specific licensing terms.
