# 💬 Real-Time Chat Application

A production-ready, scalable real-time chat application built with Spring Boot, WebSocket, MongoDB, Redis, and RabbitMQ.

## 🚀 Features

### Core Features
- ✅ **One-to-One Chat** - Private messaging between users
- ✅ **Group Chat** - Create and manage group conversations
- ✅ **Real-time Message Delivery** - Instant message delivery using WebSocket
- ✅ **Read Receipts** - Track message delivery and read status
- ✅ **Typing Indicators** - See when someone is typing
- ✅ **User Presence** - Online/Offline status tracking
- ✅ **File Sharing** - Share images, documents, and other files
- ✅ **Message History** - Persistent message storage with pagination
- ✅ **User Authentication** - Secure JWT-based authentication

### Technical Features
- 🔄 **Real-time Communication** - WebSocket with STOMP protocol
- 📦 **Message Queue** - RabbitMQ for reliable message delivery
- 💾 **NoSQL Database** - MongoDB for flexible message storage
- ⚡ **Caching** - Redis for online users and presence tracking
- 🔒 **Security** - JWT authentication and WebSocket security
- 🐳 **Docker Support** - Complete containerization with Docker Compose
- 📊 **Clean Architecture** - Hexagonal architecture with clear separation of concerns
- ✅ **Testing** - Comprehensive unit and integration tests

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

## 🛠️ Tech Stack

### Backend
- **Java 17**
- **Spring Boot 3.2.2**
- **Spring WebSocket** - Real-time communication
- **Spring Data MongoDB** - Data persistence
- **Spring Data Redis** - Caching
- **Spring AMQP (RabbitMQ)** - Message queuing
- **Spring Security** - Authentication & Authorization
- **JWT (JSON Web Tokens)** - Stateless authentication

### Databases & Message Broker
- **MongoDB** - Message and conversation storage
- **Redis** - User presence and online status caching
- **RabbitMQ** - Message queue for reliable delivery

### Development Tools
- **Maven** - Build tool
- **Lombok** - Reduce boilerplate code
- **MapStruct** - Object mapping
- **Docker & Docker Compose** - Containerization

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.8+
- Docker & Docker Compose (for running databases)

## 🚀 Getting Started

### 1. Clone the Repository
```bash
git clone https://github.com/yourusername/chat-application.git
cd chat-application
```

### 2. Start Infrastructure Services
```bash
docker-compose up -d
```

This will start:
- MongoDB on port `27017`
- Redis on port `6379`
- RabbitMQ on port `5672` (Management UI on `15672`)

### 3. Configure Environment Variables
Copy `.env.example` to `.env` and update the values:
```bash
cp .env.example .env
```

### 4. Build the Application
```bash
mvn clean install
```

### 5. Run the Application
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## 📚 API Documentation

Once the application is running, access the Swagger UI at:
```
http://localhost:8080/swagger-ui.html
```

### Key Endpoints

#### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login user
- `POST /api/auth/refresh` - Refresh JWT token
- `POST /api/auth/logout` - Logout user

#### Messages
- `GET /api/messages/{conversationId}` - Get conversation messages
- `POST /api/messages` - Send message (also via WebSocket)
- `PUT /api/messages/{messageId}/read` - Mark message as read
- `DELETE /api/messages/{messageId}` - Delete message

#### Conversations
- `GET /api/conversations` - Get user conversations
- `POST /api/conversations` - Create new conversation
- `GET /api/conversations/{id}` - Get conversation details
- `DELETE /api/conversations/{id}` - Delete conversation

#### Groups
- `POST /api/groups` - Create group chat
- `PUT /api/groups/{id}` - Update group info
- `POST /api/groups/{id}/members` - Add members
- `DELETE /api/groups/{id}/members/{userId}` - Remove member

#### Files
- `POST /api/files/upload` - Upload file
- `GET /api/files/{fileId}` - Download file

### WebSocket Endpoints

Connect to WebSocket:
```
ws://localhost:8080/ws
```

**Subscribe to topics:**
- `/user/queue/messages` - Personal messages
- `/topic/group/{groupId}` - Group messages
- `/user/queue/typing` - Typing indicators
- `/user/queue/presence` - Presence updates

**Send messages:**
- `/app/chat.send` - Send message
- `/app/chat.typing` - Send typing indicator

## 🧪 Testing

### Run All Tests
```bash
mvn test
```

### Run Specific Test
```bash
mvn test -Dtest=MessageServiceTest
```

### Run Integration Tests
```bash
mvn verify -P integration-tests
```

## 🐳 Docker Deployment

### Build Docker Image
```bash
docker build -t chat-application:latest .
```

### Run with Docker Compose
```bash
docker-compose -f docker-compose.yml -f docker-compose.prod.yml up -d
```

## 📊 Monitoring

### Actuator Endpoints
- Health: `http://localhost:8080/actuator/health`
- Metrics: `http://localhost:8080/actuator/metrics`
- Info: `http://localhost:8080/actuator/info`

### RabbitMQ Management
- URL: `http://localhost:15672`
- Username: `guest`
- Password: `guest`

## 🔧 Configuration

### Application Profiles
- `dev` - Development environment
- `prod` - Production environment

Activate profile:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

## 📁 Project Structure

```
chat-application/
├── src/main/java/com/chatapp/
│   ├── domain/           # Business logic & entities
│   ├── application/      # Use cases & DTOs
│   ├── infrastructure/   # External services & adapters
│   ├── api/             # REST & WebSocket controllers
│   └── shared/          # Common utilities
├── docker/              # Docker configurations
└── src/main/resources/  # Application configurations
```

## 🤝 Contributing

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 👥 Authors

- **Your Name** - [GitHub Profile](https://github.com/yourusername)

## 🙏 Acknowledgments

- Spring Boot team for the excellent framework
- MongoDB, Redis, and RabbitMQ communities
- Clean Architecture principles by Robert C. Martin

## 📞 Support

For support, email your-email@example.com or open an issue in the repository.

---

**Made with ❤️ using Spring Boot**