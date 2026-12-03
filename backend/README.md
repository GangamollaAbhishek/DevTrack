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

The `mock` profile runs DevTrack **without MySQL**. It uses an in-memory H2 database
(`application-mock.properties`) and in-memory stub services instead of real ones.

### Start with the mock profile

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=mock
```

In Eclipse: Run Configurations > Arguments > VM arguments: `-Dspring.profiles.active=mock`

Expected in the log: `The following 1 profile is active: "mock"`, a `jdbc:h2:mem:devtrack`
connection, and `Started DevTrackApplication`.

> The app runs on port 8080. If your log says `Tomcat started on port 8081`, your local
> `src/main/resources/application.properties` has `server.port=8081`. Change it to
> `server.port=8080` (that file is not tracked by Git), or start with `--server.port=8080`.

### Pages available in the mock profile

| URL | Page |
|---|---|
| http://localhost:8080/projects | Project list with search and paging (3 stub projects) |
| http://localhost:8080/projects?q=web&status=ACTIVE&size=2 | Search text, status filter and page size are URL parameters |
| http://localhost:8080/projects/new | Create a project (try key `DT` to see the duplicate-key message) |
| http://localhost:8080/projects/1/edit | Edit a project (the key is read-only) |
| http://localhost:8080/projects/1/issues | Issues of one project (project 1 has 9) |
| http://localhost:8080/issues | All issues (20 stub issues) |

The project and issue page controllers (`ProjectPageController`, `IssuePageController`) are
marked `@Profile("mock")` for now, because no real `ProjectService` or `IssueService` exists
outside the mock profile yet. Without the mock profile the app still starts, but these pages
are not registered. When the real services are added (annotated `@Profile("!mock")`), remove
the `@Profile("mock")` line from both controllers.

### Start without the mock profile

```bash
mvn spring-boot:run
```

This needs MySQL running with the `devtrack` database (see section 4). Expected in the log:
no `mock` profile line, a `jdbc:mysql://localhost:3306/devtrack` connection, Flyway migrations,
and `Started DevTrackApplication`. A `Communications link failure` message means MySQL is not
running. It is not a code error.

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

