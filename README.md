# Smart Expense Tracker

A full-stack REST API for personal finance management built with Spring Boot. Track expenses, manage budgets, set savings goals, and gain insights through analytics — all secured with JWT authentication.

## Features

- **JWT Authentication** — Secure register/login with refresh tokens
- **Expense Management** — Full CRUD with categories, tags, and receipt uploads
- **Income Tracking** — Record and categorize income sources
- **Budget Management** — Set monthly/weekly budgets per category with alerts
- **Category Management** — Custom categories with icons and color coding
- **Reminders** — Scheduled reminders for bills and recurring expenses
- **Savings Goals** — Track progress toward financial goals with milestones
- **Analytics & Reports** — Overview, monthly trends, category-wise breakdowns, income vs expense
- **File Upload** — Attach receipts and documents to expenses
- **Export** — Download data as CSV, Excel, or PDF
- **Email Notifications** — Budget alerts and reminder notifications
- **Scheduling** — Automated tasks for recurring expenses and reports

## Tech Stack

| Layer          | Technology                                  |
|----------------|---------------------------------------------|
| Language       | Java 21                                     |
| Framework      | Spring Boot 3.2                             |
| Security       | Spring Security + JWT                       |
| Database       | PostgreSQL                                  |
| ORM            | Spring Data JPA / Hibernate                 |
| Build          | Maven                                       |
| Mapping        | MapStruct + Lombok                          |
| Documentation  | SpringDoc OpenAPI (Swagger UI)              |
| Validation     | Jakarta Bean Validation                     |
| Export         | Apache POI (Excel), iText (PDF), Opencsv    |
| Email          | Spring Boot Starter Mail                    |
| Scheduling     | Spring Boot Starter Quartz                  |
| Containerization | Docker + Docker Compose                  |
| CI/CD          | GitHub Actions                              |

## Prerequisites

- **Java 21** (JDK or compatible runtime)
- **Maven 3.9+**
- **PostgreSQL 15+**
- **Docker & Docker Compose** (optional, for containerized setup)

## Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/yourusername/smart-expense-tracker.git
cd smart-expense-tracker
```

### 2. Set up PostgreSQL

```sql
CREATE USER expense_tracker WITH PASSWORD 'your_password';
CREATE DATABASE expense_tracker_db OWNER expense_tracker;
GRANT ALL PRIVILEGES ON DATABASE expense_tracker_db TO expense_tracker;
```

### 3. Configure the application

Edit `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/expense_tracker_db
    username: expense_tracker
    password: your_password
  mail:
    host: smtp.gmail.com
    port: 587
    username: your-email@gmail.com
    password: your-app-password

jwt:
  secret: your-256-bit-secret-key-here
  expiration: 86400000
```

Or set environment variables:

```bash
export DB_USERNAME=expense_tracker
export DB_PASSWORD=your_password
export JWT_SECRET=your-256-bit-secret-key-here
```

### 4. Run with Maven

```bash
mvn spring-boot:run
```

The API will be available at `http://localhost:8080`. Swagger UI at `http://localhost:8080/swagger-ui.html`.

### 5. Run with Docker

```bash
docker compose up -d
```

This starts both the application and a PostgreSQL instance.

## API Endpoints

### Authentication

| Method | Endpoint                        | Description         |
|--------|---------------------------------|---------------------|
| POST   | `/api/v1/auth/register`         | Register new user   |
| POST   | `/api/v1/auth/login`            | Login and get token |
| POST   | `/api/v1/auth/refresh`          | Refresh JWT token   |

### Users

| Method | Endpoint                        | Description         |
|--------|---------------------------------|---------------------|
| GET    | `/api/v1/users/profile`         | Get user profile    |
| PUT    | `/api/v1/users/profile`         | Update profile      |
| PUT    | `/api/v1/users/change-password` | Change password     |

### Expenses

| Method | Endpoint                              | Description              |
|--------|---------------------------------------|--------------------------|
| POST   | `/api/v1/expenses`                    | Create expense           |
| GET    | `/api/v1/expenses`                    | Get all expenses (paginated) |
| GET    | `/api/v1/expenses/{id}`               | Get expense by ID        |
| PUT    | `/api/v1/expenses/{id}`               | Update expense           |
| DELETE | `/api/v1/expenses/{id}`               | Delete expense           |
| GET    | `/api/v1/expenses/search?keyword=`    | Search expenses          |
| GET    | `/api/v1/expenses/filter`             | Filter by date/category/amount |

### Incomes

| Method | Endpoint                              | Description              |
|--------|---------------------------------------|--------------------------|
| POST   | `/api/v1/incomes`                     | Create income            |
| GET    | `/api/v1/incomes`                     | Get all incomes (paginated) |
| GET    | `/api/v1/incomes/{id}`                | Get income by ID         |
| PUT    | `/api/v1/incomes/{id}`                | Update income            |
| DELETE | `/api/v1/incomes/{id}`                | Delete income            |

### Budgets

| Method | Endpoint                              | Description              |
|--------|---------------------------------------|--------------------------|
| POST   | `/api/v1/budgets`                     | Create budget            |
| GET    | `/api/v1/budgets`                     | Get all budgets          |
| GET    | `/api/v1/budgets/{id}`                | Get budget by ID         |
| PUT    | `/api/v1/budgets/{id}`                | Update budget            |
| DELETE | `/api/v1/budgets/{id}`                | Delete budget            |
| GET    | `/api/v1/budgets/current`             | Get current month budgets|

### Categories

| Method | Endpoint                              | Description              |
|--------|---------------------------------------|--------------------------|
| POST   | `/api/v1/categories`                  | Create category          |
| GET    | `/api/v1/categories`                  | Get all categories       |
| GET    | `/api/v1/categories/active`           | Get active categories    |
| GET    | `/api/v1/categories/{id}`             | Get category by ID       |
| PUT    | `/api/v1/categories/{id}`             | Update category          |
| DELETE | `/api/v1/categories/{id}`             | Delete category          |

### Reminders

| Method | Endpoint                              | Description              |
|--------|---------------------------------------|--------------------------|
| POST   | `/api/v1/reminders`                   | Create reminder          |
| GET    | `/api/v1/reminders`                   | Get all reminders        |
| GET    | `/api/v1/reminders/pending`           | Get pending reminders    |
| GET    | `/api/v1/reminders/{id}`              | Get reminder by ID       |
| PUT    | `/api/v1/reminders/{id}`              | Update reminder          |
| DELETE | `/api/v1/reminders/{id}`              | Delete reminder          |
| PUT    | `/api/v1/reminders/{id}/complete`     | Mark as completed        |

### Savings Goals

| Method | Endpoint                                    | Description              |
|--------|---------------------------------------------|--------------------------|
| POST   | `/api/v1/savings-goals`                     | Create savings goal      |
| GET    | `/api/v1/savings-goals`                     | Get all goals            |
| GET    | `/api/v1/savings-goals/{id}`                | Get goal by ID           |
| PUT    | `/api/v1/savings-goals/{id}`                | Update goal              |
| DELETE | `/api/v1/savings-goals/{id}`                | Delete goal              |
| POST   | `/api/v1/savings-goals/{id}/add-amount`     | Add amount to goal       |

### Analytics

| Method | Endpoint                                    | Description              |
|--------|---------------------------------------------|--------------------------|
| GET    | `/api/v1/analytics/overview`                | Financial overview       |
| GET    | `/api/v1/analytics/monthly?year=&month=`    | Monthly report           |
| GET    | `/api/v1/analytics/category-wise`           | Category breakdown       |
| GET    | `/api/v1/analytics/income-vs-expense`       | Income vs expense trend  |

### File Upload

| Method | Endpoint                              | Description              |
|--------|---------------------------------------|--------------------------|
| POST   | `/api/v1/files/upload`                | Upload receipt/document  |
| GET    | `/api/v1/files/{id}`                  | Download file            |
| DELETE | `/api/v1/files/{id}`                  | Delete file              |

### Export

| Method | Endpoint                              | Description              |
|--------|---------------------------------------|--------------------------|
| GET    | `/api/v1/export/csv`                  | Export expenses as CSV   |
| GET    | `/api/v1/export/excel`                | Export expenses as Excel |
| GET    | `/api/v1/export/pdf`                  | Export expenses as PDF   |

## Authentication

The API uses JWT (JSON Web Token) for authentication.

1. **Register** or **Login** via `/api/v1/auth/register` or `/api/v1/auth/login`
2. Receive an `accessToken` and `refreshToken` in the response
3. Include the access token in the `Authorization` header for all protected endpoints:
   ```
   Authorization: Bearer <your-access-token>
   ```
4. When the access token expires, use `/api/v1/auth/refresh` with the refresh token to obtain a new pair

## Project Structure

```
smart-expense-tracker/
├── src/
│   └── main/
│       ├── java/com/expensetracker/
│       │   ├── config/
│       │   ├── controller/
│       │   ├── dto/
│       │   │   ├── request/
│       │   │   └── response/
│       │   ├── entity/
│       │   ├── exception/
│       │   ├── mapper/
│       │   ├── repository/
│       │   ├── security/
│       │   ├── service/
│       │   └── ExpenseTrackerApplication.java
│       └── resources/
│           ├── application.yml
│           ├── application-dev.yml
│           └── application-prod.yml
├── src/
│   └── test/
│       └── java/com/expensetracker/
│           ├── controller/
│           ├── service/
│           └── repository/
├── postman/
│   └── Smart_Expense_Tracker.postman_collection.json
├── docker/
│   └── Dockerfile
├── docker-compose.yml
├── pom.xml
└── README.md
```

## Testing

```bash
mvn test
```

Run with coverage:

```bash
mvn verify jacoco:report
```

Coverage report available at `target/site/jacoco/index.html`.

## CI/CD

This project uses **GitHub Actions** for continuous integration and deployment.

The pipeline runs on every push and pull request:

1. **Build** — Compiles the project with Maven
2. **Test** — Runs the test suite
3. **Docker Build** — Builds the Docker image
4. **Deploy** — Deploys to the target environment on `main` branch merges

Workflow file: `.github/workflows/ci-cd.yml`

## Deployment

### Render

1. Create a new **Web Service** on Render
2. Connect your GitHub repository
3. Set build command: `mvn clean package -DskipTests`
4. Set start command: `java -jar target/expense-tracker-1.0.0.jar`
5. Add environment variables for DB credentials and JWT secret
6. Create a **PostgreSQL** database on Render and link it

### Railway

1. Create a new project on Railway
2. Add a **PostgreSQL** plugin
3. Connect your GitHub repository
4. Railway auto-detects Java and deploys
5. Set environment variables for secrets

### Neon PostgreSQL

1. Create a free PostgreSQL database at [neon.tech](https://neon.tech)
2. Copy the connection string
3. Set `SPRING_DATASOURCE_URL` to the Neon connection string
4. Deploy the app on Render, Railway, or any cloud provider

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE) for details.
