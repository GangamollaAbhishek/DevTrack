# DevTrack Backend

## 1. Project Overview

DevTrack is a web application designed to help teams plan, manage, and track their work.

The backend handles application logic, database operations, and communication between the frontend and database.

## 2. Technologies Used

- Java 21
- Spring Boot
- Spring MVC
- Spring Data JPA
- MySQL
- Maven
- JSP
- Bootstrap 5.3.3

## 3. Prerequisites

Install the following before running the project:

- JDK 21
- Eclipse IDE
- Apache Maven
- MySQL Server
- Git

## 4. Database Setup

1. Start MySQL Server.
2. Create a database named `devtrack`.
3. Configure the database connection in your local `application.properties` file.

Example:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/devtrack
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD
```

Do not commit database credentials to GitHub.

## 5. How to Run the Project

1. Clone the DevTrack repository.
2. Import the `backend` folder as an existing Maven project in Eclipse.
3. Make sure JDK 21 is configured.
4. Configure the database connection.
5. Update the Maven project.
6. Run the application using:

```bash
mvn spring-boot:run
```

7. Open the application in your browser:

```text
http://localhost:8080/
```

## 6. Mock Profile

Use the mock/demo profile or test account provided by the development team, if available.

Do not use real employee or user credentials for testing.

## 7. Application Configuration

Main configuration file:

```text
src/main/resources/application.properties
```

The configuration includes:

- Application name
- Server port
- Database connection
- JPA settings
- JSP view configuration

## 8. Project Structure

```text
backend/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/devtrack/
│   │   ├── resources/
│   │   │   └── static/
│   │   └── webapp/
│   │       └── WEB-INF/
│   │           └── views/
│   └── test/
├── pom.xml
└── README.md
```

## 9. Default Application URL

```text
http://localhost:8080/
```

