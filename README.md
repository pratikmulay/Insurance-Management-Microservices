# Insurance Management System - Microservices Architecture

This project is a robust, scalable Insurance Management System built using a microservices architecture. It leverages Spring Boot and Spring Cloud to provide a decentralized, highly available set of services that handle various aspects of insurance operations.

## Architecture Overview

The system is composed of several independent microservices, each responsible for a specific domain within the insurance ecosystem. They communicate with each other and are managed centrally through a Service Registry and an API Gateway.

### Core Services

*   **API Gateway (`api-gateway`)**: Acts as the single entry point for all client requests, routing them to the appropriate backend microservices.
*   **Service Registry (`eureka-server`)**: Utilizes Netflix Eureka for service discovery, allowing microservices to find and communicate with each other dynamically.
*   **Policy Service (`policy-service`)**: Manages the lifecycle of insurance policies, including creation, modification, and retrieval.
*   **Customer Service (`customer-service`)**: Handles customer profiles, personal information, and customer-related operations.
*   **Claim Service (`claim-service`)**: Processes insurance claims, tracking their status from submission to resolution.
*   **Agent Service (`agent-service`)**: Manages insurance agents, their portfolios, and performance metrics.
*   **Payment Service (`payment-service`)**: Facilitates premium payments, billing, and financial transactions.

## Technology Stack

*   **Language**: Java 21
*   **Framework**: Spring Boot 3.3.x
*   **Microservices Infrastructure**: Spring Cloud 2023.0.x
    *   **Service Discovery**: Netflix Eureka
    *   **API Gateway**: Spring Cloud Gateway
*   **Build Tool**: Maven
*   **Utilities**: Lombok

## Getting Started

### Prerequisites

*   Java Development Kit (JDK) 21 or higher
*   Maven installed and configured

### Running the Application

To run the entire system locally, you need to start the services in a specific order to ensure proper registration and discovery.

1.  **Start the Service Registry**:
    Navigate to the `eureka-server` directory and run:
    ```bash
    cd eureka-server
    mvn spring-boot:run
    ```
    Wait for the Eureka server to start fully.

2.  **Start the Microservices**:
    You can start the remaining domain services in any order. For each service (e.g., `policy-service`, `customer-service`), navigate to its directory and start it:
    ```bash
    cd policy-service
    mvn spring-boot:run
    ```
    Repeat this step for `customer-service`, `claim-service`, `agent-service`, and `payment-service`.

3.  **Start the API Gateway**:
    Finally, start the API Gateway:
    ```bash
    cd api-gateway
    mvn spring-boot:run
    ```

Once all services are running, the API Gateway will route your requests to the respective services, and you can monitor the registered service instances via the Eureka Dashboard (typically accessible at `http://localhost:8761`).
