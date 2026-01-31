# TodoApp - Microservices Architecture

A comprehensive todo list application built with modern technologies following microservices, event-driven architecture, and reactive programming principles.

## Architecture

### Backend (Java Spring WebFlux)
- **Todo Service** - Manages todo items (Port 8080)
- **User Service** - Handles authentication and user management (Port 8081)
- **Event-Driven** - Kafka for inter-service communication
- **Reactive** - Spring WebFlux with R2DBC for non-blocking operations
- **Database** - PostgreSQL with R2DBC driver
- **Caching** - Redis for distributed caching
- **Security** - JWT-based authentication

### Frontend (Next.js 14)
- Server-side rendering
- React Query for data fetching
- Zustand for state management
- Tailwind CSS for styling
- TypeScript for type safety

### Mobile (React Native with Expo)
- Cross-platform iOS and Android
- Expo Router for navigation
- Secure token storage
- React Query for API integration

## Tech Stack

### Backend
- Java 21
- Spring Boot 3.2.0
- Spring WebFlux (Reactive)
- R2DBC (Reactive Database)
- PostgreSQL
- Redis
- Apache Kafka
- Flyway (Migrations)
- JWT Authentication

### Frontend
- Next.js 14
- React 18
- TypeScript
- Tailwind CSS
- Axios
- React Query
- Zustand

### Mobile
- React Native
- Expo
- TypeScript
- React Query
- Zustand

### Infrastructure
- Docker & Docker Compose
- Prometheus (Metrics)
- Grafana (Monitoring)

## Key Features

### Following Coding Guidelines
✅ Immutable POJOs using `@Value` and `@Builder`
✅ Reactive streams (Mono/Flux) throughout
✅ R2DBC for reactive database access
✅ WebClient for reactive HTTP calls
✅ Event-driven architecture with Kafka
✅ Distributed caching with Redis
✅ Direct update queries for performance
✅ BlockHound integration in development
✅ No blocking operations in reactive chains
✅ Proper error handling and logging

### Microservices Design
✅ Single responsibility per service
✅ Independent databases per service
✅ Asynchronous communication via events
✅ API versioning (/api/v1)
✅ Health checks and metrics
✅ Containerized deployment

### Performance Optimizations
✅ In-memory and Redis caching
✅ Batch database operations
✅ Direct update queries (no full entity loading)
✅ Connection pooling
✅ Parallel reactive operations
✅ Minimal dependencies

## Getting Started

### Prerequisites
- Docker and Docker Compose
- Java 21 (for local development)
- Node.js 20+ (for frontend)
- Maven 3.9+

### Quick Start with Docker

```bash
# Clone the repository
git clone <repository-url>
cd todoApp

# Start all services
docker-compose up -d

# Services will be available at:
# - Todo Service: http://localhost:8080
# - User Service: http://localhost:8081
# - Frontend: http://localhost:3000
# - Prometheus: http://localhost:9090
# - Grafana: http://localhost:3002
```

### Local Development

#### Backend Services

```bash
# Todo Service
cd backend/todo-service
mvn spring-boot:run

# User Service
cd backend/user-service
mvn spring-boot:run
```

#### Frontend

```bash
cd frontend
npm install
npm run dev
```

#### Mobile

```bash
cd mobile
npm install
npm start
```

### Environment Variables

#### Todo Service
```
SPRING_R2DBC_URL=r2dbc:postgresql://localhost:5432/todoapp
SPRING_R2DBC_USERNAME=todouser
SPRING_R2DBC_PASSWORD=todopass
SPRING_KAFKA_BOOTSTRAP_SERVERS=localhost:9092
SPRING_DATA_REDIS_HOST=localhost
```

#### User Service
```
SPRING_R2DBC_URL=r2dbc:postgresql://localhost:5433/todoapp_users
SPRING_R2DBC_USERNAME=userservice
SPRING_R2DBC_PASSWORD=userpass
SPRING_KAFKA_BOOTSTRAP_SERVERS=localhost:9092
APP_JWT_SECRET=your-secret-key
```

## API Documentation

### User Service (/api/v1)

#### Authentication
- `POST /auth/register` - Register new user
- `POST /auth/login` - Login user
- `GET /users/me` - Get current user profile
- `PUT /users/me` - Update profile
- `DELETE /users/me` - Deactivate account

### Todo Service (/api/v1)

#### Todos
- `GET /todos` - Get all todos
- `POST /todos` - Create todo
- `GET /todos/{id}` - Get todo by ID
- `PUT /todos/{id}` - Update todo
- `DELETE /todos/{id}` - Delete todo
- `PATCH /todos/{id}/complete` - Mark as completed
- `GET /todos/status/{status}` - Get by status
- `GET /todos/overdue` - Get overdue todos
- `GET /todos/stats` - Get statistics

## Testing

```bash
# Backend tests
cd backend/todo-service
mvn test

# Frontend tests
cd frontend
npm test
```

## Monitoring

- **Prometheus**: http://localhost:9090
- **Grafana**: http://localhost:3002 (admin/admin)
- **Health Checks**:
  - Todo Service: http://localhost:8080/actuator/health
  - User Service: http://localhost:8081/actuator/health

## Event Topics

### Kafka Topics
- `todo-events` - Todo domain events
  - `todo.created.v1`
  - `todo.updated.v1`
  - `todo.deleted.v1`
  - `todo.completed.v1`

- `user-events` - User domain events
  - `user.registered.v1`
  - `user.updated.v1`

## Development Guidelines

This project follows strict guidelines from `.copilot` folder:

1. **Coding Guidelines** - Clean code, naming conventions, error handling
2. **Microservice Guidelines** - Service boundaries, API design, security
3. **Event-Driven Architecture** - Event design, messaging patterns
4. **Performance Guidelines** - Caching, database optimization, async processing
5. **WebFlux Guidelines** - Reactive programming, immutability, non-blocking

## Project Structure

```
todoApp/
├── backend/
│   ├── todo-service/
│   │   ├── src/main/java/com/todoapp/todoservice/
│   │   │   ├── controller/
│   │   │   ├── service/
│   │   │   ├── repository/
│   │   │   ├── model/
│   │   │   ├── dto/
│   │   │   ├── mapper/
│   │   │   ├── event/
│   │   │   ├── exception/
│   │   │   └── config/
│   │   └── pom.xml
│   └── user-service/
│       └── [similar structure]
├── frontend/
│   ├── src/
│   │   ├── app/
│   │   ├── components/
│   │   ├── lib/
│   │   ├── services/
│   │   ├── store/
│   │   └── types/
│   └── package.json
├── mobile/
│   ├── app/
│   ├── src/
│   └── package.json
├── docker-compose.yml
└── README.md
```

## Contributing

1. Follow the coding guidelines in `.copilot` folder
2. Ensure all tests pass
3. Use conventional commits
4. Update documentation

## License

MIT
