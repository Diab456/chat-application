# 💬 Real-Time Chat Application

A production-ready, scalable real-time chat application built with Spring Boot, WebSocket, MongoDB, Redis, and RabbitMQ.

[![Java](https://img.shields.io/badge/Java-21-orange)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen)](https://spring.io/projects/spring-boot)
[![MongoDB](https://img.shields.io/badge/MongoDB-7.0-green)](https://www.mongodb.com/)
[![Redis](https://img.shields.io/badge/Redis-7.2-red)](https://redis.io/)
[![RabbitMQ](https://img.shields.io/badge/RabbitMQ-3.12-orange)](https://www.rabbitmq.com/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

---

## 🚀 Features

### Core Features
- ✅ **One-to-One Chat** - Private messaging between users
- ✅ **Group Chat** - Create and manage group conversations
- ✅ **Real-time Message Delivery** - Instant message delivery using WebSocket
- ✅ **Read Receipts** - Track message delivery and read status (Sent / Delivered / Read)
- ✅ **Typing Indicators** - See when someone is typing
- ✅ **User Presence** - Online/Offline status tracking
- ✅ **File Sharing** - Share images, documents, and other files (up to 50MB)
- ✅ **Message History** - Persistent message storage with pagination
- ✅ **User Authentication** - Secure JWT-based authentication

### Technical Features
- 🔄 **Real-time Communication** - WebSocket with STOMP protocol
- 📦 **Message Queue** - RabbitMQ for reliable async message delivery with Dead Letter Queue
- 💾 **NoSQL Database** - MongoDB Replica Set for flexible message storage
- ⚡ **Caching** - Redis for online users, presence tracking, and refresh tokens
- 🔒 **Security** - JWT (HS256) + Rate Limiting + BCrypt password hashing
- 🐳 **Docker Support** - Complete containerization with Docker Compose
- 📊 **Clean Architecture** - Hexagonal architecture with clear separation of concerns
- 📈 **Observability** - Request ID tracking, Prometheus metrics, Spring Actuator

---

## 🏗️ Architecture

This project follows **Clean Architecture** (Hexagonal Architecture) principles:

```
┌─────────────────────────────────────────────────────────┐
│                     API Layer                            │
│              (REST + WebSocket Controllers)              │
└───────────────────┬─────────────────────────────────────┘
                    │
┌───────────────────▼─────────────────────────────────────┐
│                Application Layer                         │
│        (Use Cases, DTOs, Input/Output Ports)            │
└───────────────────┬─────────────────────────────────────┘
                    │
┌───────────────────▼─────────────────────────────────────┐
│                  Domain Layer                            │
│         (Business Logic, Entities, Events)               │
└───────────────────┬─────────────────────────────────────┘
                    │
┌───────────────────▼─────────────────────────────────────┐
│              Infrastructure Layer                        │
│  (MongoDB, Redis, RabbitMQ, Security, File Storage)     │
└─────────────────────────────────────────────────────────┘
```

See [ARCHITECTURE.md](ARCHITECTURE.md) for detailed architecture documentation.

---

## 🛠️ Tech Stack

### Backend
- **Java 21 LTS**
- **Spring Boot 3.x**
- **Spring WebSocket + STOMP** - Real-time communication
- **Spring Data MongoDB** - Data persistence
- **Spring Data Redis** - Caching & presence management
- **Spring AMQP (RabbitMQ)** - Message queuing
- **Spring Security** - Authentication & Authorization
- **JWT (JJWT)** - Stateless authentication with HS256

### Databases & Message Broker
- **MongoDB 7.0** - Replica Set (rs0) for message and conversation storage
- **Redis 7.2** - User presence, online status caching, and refresh tokens
- **RabbitMQ 3.12** - Message queue with DLQ and retry mechanism

### Development Tools
- **Maven** - Build tool
- **Lombok** - Reduce boilerplate code
- **Docker & Docker Compose** - Containerization
- **Swagger / OpenAPI 3** - API documentation

---

## 📋 Prerequisites

- Java 21 or higher
- Maven 3.8+
- Docker Desktop (for MongoDB, Redis, RabbitMQ)

---

## 🚀 Getting Started

### 1. Clone the Repository
```bash
git clone https://github.com/Diab456/chat-application.git
cd chat-application
```

### 2. Create Configuration Files
Create `src/main/resources/application.yml`:
```yaml
spring:
  profiles:
    active: dev
app:
  jwt:
    secret: YOUR_BASE64_ENCODED_SECRET_KEY
    expiration: 86400000
    refresh-expiration: 604800000
```

Create `src/main/resources/application-dev.yml` with your MongoDB, Redis, and RabbitMQ connection details.

### 3. Start Infrastructure Services
```bash
docker-compose up -d
```

This will start:
- **MongoDB** on port `27017` (Replica Set rs0)
- **Redis** on port `6379`
- **RabbitMQ** on port `5672` (Management UI on `15672`)

### 4. Initialize MongoDB User (First Time Only)
```bash
docker exec -it chatapp-mongodb mongosh --eval "db.getSiblingDB('admin').createUser({user:'chatuser', pwd:'chatpass123', roles:[{role:'root', db:'admin'}]})"
```

### 5. Run the Application
```bash
./mvnw spring-boot:run
```

The application will start on `http://localhost:8080`

---

## 📚 API Documentation

Once the application is running, access the **Swagger UI** at:
```
http://localhost:8080/swagger-ui/index.html
```

### Authentication Flow
1. **Register** → `POST /api/v1/auth/register`
2. **Login** → `POST /api/v1/auth/login` → Get JWT token
3. **Authorize** in Swagger → `Bearer <your_token>`
4. Access all protected endpoints

### Key Endpoints

#### Authentication
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/auth/register` | Register new user |
| POST | `/api/v1/auth/login` | Login and get JWT token |
| POST | `/api/v1/auth/logout` | Logout user |

#### Users
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/users/{id}` | Get user by ID |
| PUT | `/api/v1/users/me` | Update current user profile |

#### Conversations
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/conversations` | Get all user conversations |
| POST | `/api/v1/conversations` | Create new conversation |

#### Messages
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/messages/{conversationId}` | Get messages with pagination |
| POST | `/api/v1/messages` | Send a message |
| DELETE | `/api/v1/messages/{id}` | Delete a message |

#### Groups
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/groups` | Create group chat |
| PUT | `/api/v1/groups/{id}` | Update group info |
| POST | `/api/v1/groups/{id}/members` | Add member to group |

#### Files
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/files/upload` | Upload file (multipart/form-data) |
| GET | `/api/v1/files/{fileId}` | Get file URL |
| GET | `/api/v1/files/{fileId}/download` | Download file |

### WebSocket Endpoints

Connect to WebSocket:
```
ws://localhost:8080/ws
```

| Action | Destination |
|--------|-------------|
| Send message | `/app/chat.send` |
| Send private message | `/app/chat.private` |
| Update presence | `/app/presence.update` |
| Start typing | `/app/typing.start` |
| Stop typing | `/app/typing.stop` |

---

## 🔒 Security

- **JWT Access Token** - Expires in 24 hours (HS256 algorithm)
- **JWT Refresh Token** - Expires in 7 days (stored in Redis)
- **Password** - BCrypt hashing with validation rules
- **Rate Limiting** - Login: 10 req/min, Messages: 200 req/min, API: 2000 req/hour
- **CORS** - Configurable allowed origins

---

## 📊 Monitoring

### Actuator Endpoints
- Health: `http://localhost:8080/actuator/health`
- Metrics: `http://localhost:8080/actuator/metrics`
- Info: `http://localhost:8080/actuator/info`

### RabbitMQ Management
- URL: `http://localhost:15672`
- Username: `guest`
- Password: `guest`

---

## 📁 Project Structure

```
chat-application/
├── src/main/java/com/chatapp/
│   ├── domain/                    # Business logic, entities, domain events
│   │   ├── model/                 # User, Message, Conversation, GroupChat
│   │   ├── service/               # Domain services
│   │   ├── event/                 # Domain events
│   │   └── valueobject/           # Value objects
│   ├── application/               # Use cases & DTOs
│   │   ├── usecase/               # auth, message, conversation, group, file
│   │   ├── dto/                   # Request/Response DTOs
│   │   └── port/                  # Input/Output ports
│   ├── infrastructure/            # External services & adapters
│   │   ├── adapter/               # Cache, Messaging, Repository, Storage
│   │   ├── config/                # Security, WebSocket, RabbitMQ, Redis configs
│   │   ├── persistence/           # MongoDB documents, repositories, mappers
│   │   └── health/                # Health indicators
│   ├── api/                       # REST & WebSocket controllers
│   │   ├── rest/                  # auth, user, conversation, message, file, group
│   │   └── websocket/             # Chat, Presence, Typing controllers
│   └── shared/                    # Common utilities, exceptions, validators
├── docker/                        # Docker configurations
│   ├── mongodb/                   # MongoDB init scripts
│   ├── rabbitmq/                  # RabbitMQ config
│   └── redis/                     # Redis config
├── docker-compose.yml             # Infrastructure services
├── Dockerfile                     # Application Docker image
└── src/main/resources/            # Application configurations (not committed)
```

---

## 🐳 Docker Deployment

### Build Docker Image
```bash
docker build -t chat-application:latest .
```

### Run with Docker Compose
```bash
docker-compose up -d
```

---

## 🤝 Contributing

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

---

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

## 👤 Author

**Mohamed Diab**
- GitHub: [@Diab456](https://github.com/Diab456)
- Email: mohamedmagdymohameddiab@gmail.com

---

## 🙏 Acknowledgments

- Spring Boot team for the excellent framework
- MongoDB, Redis, and RabbitMQ communities
- Clean Architecture principles by Robert C. Martin

---

**Made with ❤️ using Spring Boot**
