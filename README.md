# DevConnect API – Spring Boot Lab 01

**Name:** Priyansh Khanna  
**Group:** C

## About the Project

DevConnect is a REST API for managing developer profiles, projects, skills and project memberships.

In this assignment, I completed the Developer and Project modules using DTOs, service-layer logic, JPA relationships and custom repository queries.

## Tech Stack

- Java
- Spring Boot
- Spring Data JPA and Hibernate
- PostgreSQL
- Maven
- Postman

## Setup and Running

Create a PostgreSQL database named `devconnectc` and configure `application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/devconnectc
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
```

Set the database credentials in PowerShell:

```powershell
$env:DB_USERNAME="your_username"
$env:DB_PASSWORD="your_password"
```

Run the application:

```powershell
.\mvnw.cmd spring-boot:run
```

The server runs on port `8080`.

## Developer APIs

| Method | Endpoint                             | Description         |
| ------ | ------------------------------------ | ------------------- |
| GET    | /api/v1/developers                   | Get all developers  |
| GET    | /api/v1/developers/{id}              | Get developer by ID |
| POST   | /api/v1/developers                   | Create developer    |
| PUT    | /api/v1/developers/{id}              | Full update         |
| PATCH  | /api/v1/developers/{id}              | Partial update      |
| GET    | /api/v1/developers/search?skill=Java | Search by skill     |

### Sample Developer Request

```json
{
  "name": "Test Developer",
  "email": "developer@example.com",
  "phoneNumber": "9876543212",
  "bio": "Full Stack Developer",
  "city": "Bengaluru",
  "yearsOfExperience": 2.0,
  "skillIds": [1, 2]
}
```

Optional fields also include `githubUrl` and `linkedInUrl`.

The response additionally contains `id`, `createdAt` and `updatedAt`.

## Project APIs

| Method | Endpoint                                 | Description              |
| ------ | ---------------------------------------- | ------------------------ |
| GET    | /api/v1/projects                         | Get all projects         |
| GET    | /api/v1/projects/{id}                    | Get project by ID        |
| POST   | /api/v1/projects                         | Create project           |
| PUT    | /api/v1/projects/{id}                    | Full update              |
| PATCH  | /api/v1/projects/{id}                    | Partial update           |
| GET    | /api/v1/projects/search?skill=Java       | Search by skill          |
| GET    | /api/v1/projects/developer/{developerId} | Get developer's projects |

### Sample Project Request

```json
{
  "projectTitle": "DevConnect",
  "projectDescription": "Developer networking platform",
  "ownerId": 1,
  "memberIds": [2],
  "skillIds": [1, 2, 4]
}
```

An optional `gitHubUrl` can also be provided.

The response additionally contains `projectId`, `projectCreatedAt` and `projectUpdatedAt`.

All referenced developer and skill IDs must exist in the database.

## Implementation Details

- DTOs are used instead of directly exposing entities.
- PUT replaces editable fields while preserving IDs and creation timestamps.
- PATCH updates only provided non-null fields.
- Omitted and explicitly null PATCH fields remain unchanged.
- Empty skill or member lists remove existing relationships.
- Skill searches are case-insensitive.
- Projects can be retrieved by their owner or members.
- New project members receive the MEMBER role.

## Testing

The APIs were manually tested using Postman.

All six Developer endpoints
All seven Project endpoints
Duplicate email and phone number checks
Missing required developer fields
Invalid developer and skill IDs
PostgreSQL connectivity
Application restart and subsequent GET requests

## HTTP Status Codes

| Code | Meaning     |
| ---- | ----------- |
| 200  | Success     |
| 201  | Created     |
| 400  | Bad Request |
| 404  | Not Found   |
| 409  | Conflict    |
