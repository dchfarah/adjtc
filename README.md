# ADJTC

## Overview
ADJTC is a **Spring Boot** application as project for specialization course that provides **REST**
services for user, user type, menu item and restaurant management, including CRUD operations and
credential validation. It utilizes **Docker** to run a PostgreSQL database and the application.

## Features
- REST API for managing users, user types, menu items and restaurants
- User credential validation
- Email uniqueness checks
- Pagination support for easy retrieval
- A **Postman** collection for testing

## Technology Stack
- **Java** (Spring Boot)
- **PostgreSQL**
- **Docker**

## Getting Started

### Prerequisites
- [Docker 28.3.3+](https://docs.docker.com/get-docker/) installed on your machine.

### Installation

1. Clone this repository:
    ```bash
    git clone https://github.com/dchfarah/adjtc.git
    cd adjtc
    ```

2. Build and run the application using Docker:
    ```bash
    docker compose up
    ```
   - The application will be accessible at **http://localhost:8080**.
   - PostgreSQL database will run on **port 5432**.

## API Endpoints

### Users

| HTTP Method | Endpoint                                | Description                        | Possible Responses                                               |
|-------------|-----------------------------------------|------------------------------------|------------------------------------------------------------------|
| GET         | `/api/v1/users?page={page}&size={size}` | Retrieve all users with pagination | 200 OK                                                           |
| GET         | `/api/v1/users?name={name}`             | Search users by NAME               | 200 OK                                                           |
| POST        | `/api/v1/users/validate-credentials`    | Validate user credentials          | 200 OK, 400 Bad Request , 401 Unauthorized                       |
| POST        | `/api/v1/users`                         | Register a new user                | 201 Created, 400 Bad Request, 409 Conflict                       |
| PUT         | `/api/v1/users/{id}`                    | Update user fields                 | 204 No Content, 400 Bad Request, 404 Not Found                   |
| PUT         | `/api/v1/users/change-password`         | Change user password               | 204 No Content, 400 Bad Request, 401 Unauthorized, 404 Not Found |
| PUT         | `/api/v1/users/change-user-type`        | Change user type                   | 204 No Content, 400 Bad Request, 404 Not Found                   |
| DELETE      | `/api/v1/users/{id}`                    | Delete a user by ID                | 204 No Content, 404 Not Found                                    |

### User Types

| HTTP Method | Endpoint                         | Description               | Possible Responses                             |
|-------------|----------------------------------|---------------------------|------------------------------------------------|
| GET         | `/api/v1/user-types`             | Retrieve all users types  | 200 OK                                         |
| GET         | `/api/v1/user-types/id/{id}`     | Search user types by ID   | 200 OK                                         |
| GET         | `/api/v1/user-types/name/{name}` | Search user types by NAME | 200 OK                                         |
| POST        | `/api/v1/user-types`             | Register a new user type  | 201 Created, 400 Bad Request, 409 Conflict     |
| PUT         | `/api/v1/user-types/{id}`        | Update user type fields   | 204 No Content, 400 Bad Request, 404 Not Found |
| DELETE      | `/api/v1/user-types/{id}`        | Delete a user type by ID  | 204 No Content, 404 Not Found                  |

### Menu Items

| HTTP Method | Endpoint                                     | Description                             | Possible Responses                             |
|-------------|----------------------------------------------|-----------------------------------------|------------------------------------------------|
| GET         | `/api/v1/menu-items?page={page}&size={size}` | Retrieve all menu items with pagination | 200 OK                                         |
| GET         | `/api/v1/menu-items/{id}`                    | Search menu item by ID                  | 200 OK                                         |
| POST        | `/api/v1/menu-items`                         | Register a new menu item                | 201 Created, 400 Bad Request                   |
| PUT         | `/api/v1/menu-items/{id}`                    | Update menu item fields                 | 204 No Content, 400 Bad Request, 404 Not Found |
| DELETE      | `/api/v1/menu-items/{id}`                    | Delete a menu item by ID                | 204 No Content, 404 Not Found                  |

### Restaurants

| HTTP Method | Endpoint                                      | Description                              | Possible Responses                             |
|-------------|-----------------------------------------------|------------------------------------------|------------------------------------------------|
| GET         | `/api/v1/restaurants?page={page}&size={size}` | Retrieve all restaurants with pagination | 200 OK                                         |
| GET         | `/api/v1/restaurants/{id}`                    | Search restaurant by ID                  | 200 OK                                         |
| POST        | `/api/v1/restaurants`                         | Register a new restaurant                | 201 Created, 400 Bad Request, 409 Conflict     |
| PUT         | `/api/v1/restaurants/{id}`                    | Update restaurant fields                 | 204 No Content, 400 Bad Request, 404 Not Found |
| DELETE      | `/api/v1/restaurants/{id}`                    | Delete a restaurant by ID                | 204 No Content, 404 Not Found                  |

## Postman Collection
A Postman collection is included to facilitate API testing. Import it into your Postman app and start testing the endpoints.

## License
This project is licensed under the **Apache 2.0 License**. See the [LICENSE](LICENSE) file for details.
