# 🏗️ Architecture Documentation

## Overview

This Real-Time Chat Application follows **Clean Architecture** (also known as Hexagonal Architecture or Ports and Adapters) principles to ensure maintainability, testability, and scalability.

## Architecture Layers

### 1. Domain Layer (Core Business Logic)

**Location**: `src/main/java/com/chatapp/domain/`

The innermost layer containing pure business logic with no external dependencies.

**Components:**
- **Models**: Core business entities (`User`, `Message`, `Conversation`, `GroupChat`)
- **Value Objects**: Immutable objects representing concepts (`ConversationId`, `MessageId`, `Timestamp`)
- **Domain Services**: Business logic that doesn't belong to a single entity
- **Events**: Domain events for event-driven architecture
- **Exceptions**: Domain-specific exceptions

**Rules:**
- ✅ No dependencies on outer layers
- ✅ Pure Java with business logic only
- ✅ Framework-agnostic
- ❌ No Spring annotations (except value objects can use `@Value`)
- ❌ No database or external service dependencies

**Example:**
```java
// domain/model/message/Message.java
public class Message {
    private MessageId id;
    private UserId senderId;
    private UserId recipientId;
    private String content;
    private Timestamp sentAt;
    private MessageStatus status;
    
    public void markAsDelivered() {
        if (this.status == MessageStatus.SENT) {
            this.status = MessageStatus.DELIVERED;
        }
    }
}
```

### 2. Application Layer (Use Cases)

**Location**: `src/main/java/com/chatapp/application/`

Orchestrates the flow of data between the domain and infrastructure layers.

**Components:**
- **Use Cases**: Application-specific business rules (e.g., `SendMessageUseCase`)
- **DTOs**: Data Transfer Objects for request/response
- **Ports (Interfaces)**: 
  - **Input Ports**: Interfaces that use cases implement
  - **Output Ports**: Interfaces that infrastructure implements
- **Exceptions**: Application-level exceptions

**Rules:**
- ✅ Depends on Domain Layer only
- ✅ Defines interfaces (ports) for infrastructure
- ✅ Coordinates domain objects
- ❌ No direct dependency on infrastructure
- ❌ No framework-specific code

**Example:**
```java
// application/usecase/message/SendMessageUseCase.java
@Service
@RequiredArgsConstructor
public class SendMessageUseCase implements SendMessagePort {
    private final MessageRepositoryPort messageRepository;
    private final MessageQueuePort messageQueue;
    
    @Override
    public MessageResponse execute(SendMessageRequest request) {
        // 1. Create domain object
        Message message = Message.create(request);
        
        // 2. Save to repository
        message = messageRepository.save(message);
        
        // 3. Publish to message queue
        messageQueue.publish(message);
        
        // 4. Return response
        return MessageMapper.toResponse(message);
    }
}
```

### 3. Infrastructure Layer

**Location**: `src/main/java/com/chatapp/infrastructure/`

Implements the technical details and adapts external services.

**Components:**

#### 3.1 Configuration
- **Security**: JWT, WebSocket security, CORS
- **Database**: MongoDB, Redis configuration
- **Messaging**: RabbitMQ queues and exchanges
- **Cache**: Redis cache configuration

#### 3.2 Persistence
- **Documents**: MongoDB document models
- **Repositories**: Spring Data repositories
- **Mappers**: Convert between domain models and documents

#### 3.3 Adapters
- **Repository Adapters**: Implement output ports for data access
- **Cache Adapters**: Redis caching implementations
- **Messaging Adapters**: RabbitMQ publishers and consumers
- **Storage Adapters**: File storage implementations

**Rules:**
- ✅ Implements interfaces defined in Application Layer
- ✅ Contains all framework-specific code
- ✅ Handles external dependencies
- ❌ Should not contain business logic

**Example:**
```java
// infrastructure/adapter/repository/MessageRepositoryAdapter.java
@Component
@RequiredArgsConstructor
public class MessageRepositoryAdapter implements MessageRepositoryPort {
    private final MessageMongoRepository mongoRepository;
    private final MessageDocumentMapper mapper;
    
    @Override
    public Message save(Message message) {
        MessageDocument document = mapper.toDocument(message);
        MessageDocument saved = mongoRepository.save(document);
        return mapper.toDomain(saved);
    }
}
```

### 4. API Layer (Presentation)

**Location**: `src/main/java/com/chatapp/api/`

Exposes the application through REST and WebSocket endpoints.

**Components:**
- **REST Controllers**: HTTP endpoints
- **WebSocket Controllers**: Real-time endpoints
- **Exception Handlers**: Global exception handling
- **Response Wrappers**: Standardized API responses

**Rules:**
- ✅ Depends on Application Layer
- ✅ Handles HTTP/WebSocket protocols
- ✅ Request validation
- ❌ No business logic

**Example:**
```java
// api/rest/message/MessageController.java
@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {
    private final SendMessagePort sendMessageUseCase;
    
    @PostMapping
    public ResponseEntity<ApiResponse<MessageResponse>> sendMessage(
            @Valid @RequestBody SendMessageRequest request) {
        MessageResponse response = sendMessageUseCase.execute(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
```

## Data Flow

### Sending a Message Flow

```
┌─────────────┐
│   Client    │
└──────┬──────┘
       │ 1. POST /api/messages
       ▼
┌─────────────────────┐
│ MessageController   │ (API Layer)
└──────┬──────────────┘
       │ 2. sendMessage(request)
       ▼
┌─────────────────────┐
│ SendMessageUseCase  │ (Application Layer)
└──────┬──────────────┘
       │ 3. Create domain Message
       ▼
┌─────────────────────┐
│    Message          │ (Domain Layer)
└──────┬──────────────┘
       │ 4. validate(), prepare()
       ▼
┌─────────────────────┐
│ MessageRepository   │ (Infrastructure - Port Implementation)
│ Adapter             │
└──────┬──────────────┘
       │ 5. Save to MongoDB
       ▼
┌─────────────────────┐
│ MessageQueue        │ (Infrastructure)
│ Adapter             │
└──────┬──────────────┘
       │ 6. Publish to RabbitMQ
       ▼
┌─────────────────────┐
│ WebSocket Handler   │ (Infrastructure)
└──────┬──────────────┘
       │ 7. Send to client
       ▼
┌─────────────┐
│   Client    │
└─────────────┘
```

## Real-Time Message Delivery

### WebSocket Architecture

```
┌────────────────────────────────────────────────────────┐
│                    Client Browser                      │
└───────────────────┬────────────────────────────────────┘
                    │ WebSocket Connection
                    ▼
┌────────────────────────────────────────────────────────┐
│              WebSocket Handler (STOMP)                 │
│  - Authentication via JWT in header                    │
│  - Session management                                  │
└───────────────────┬────────────────────────────────────┘
                    │
        ┌───────────┴───────────┐
        ▼                       ▼
┌──────────────┐      ┌──────────────────┐
│   User Queue │      │   Topic Queue    │
│  /user/queue │      │   /topic/group   │
└──────┬───────┘      └────────┬─────────┘
       │                       │
       └───────────┬───────────┘
                   ▼
       ┌──────────────────────┐
       │   RabbitMQ Broker    │
       │  - Message routing   │
       │  - Persistence       │
       │  - Delivery ACK      │
       └──────────────────────┘
```

### Message Queue Flow

1. **Message Published**: Application publishes message to RabbitMQ
2. **Queue Routing**: RabbitMQ routes to appropriate exchange/queue
3. **Consumer Processing**: Message consumer receives and processes
4. **WebSocket Delivery**: Sends to connected WebSocket clients
5. **Acknowledgment**: Client acknowledges receipt

## Database Design

### MongoDB Collections

#### messages
```json
{
  "_id": "ObjectId",
  "conversationId": "string",
  "senderId": "string",
  "recipientId": "string",
  "content": "string",
  "type": "TEXT|IMAGE|FILE|VIDEO",
  "status": "SENT|DELIVERED|READ",
  "metadata": {
    "fileName": "string",
    "fileSize": "number",
    "fileUrl": "string"
  },
  "createdAt": "ISODate",
  "updatedAt": "ISODate",
  "deliveredAt": "ISODate",
  "readAt": "ISODate"
}
```

#### conversations
```json
{
  "_id": "ObjectId",
  "type": "PRIVATE|GROUP",
  "participants": ["userId1", "userId2"],
  "lastMessage": {
    "content": "string",
    "senderId": "string",
    "timestamp": "ISODate"
  },
  "unreadCount": {
    "userId1": 5,
    "userId2": 0
  },
  "createdAt": "ISODate",
  "updatedAt": "ISODate"
}
```

#### users
```json
{
  "_id": "ObjectId",
  "username": "string",
  "email": "string",
  "password": "hashed_string",
  "displayName": "string",
  "avatar": "string",
  "status": "ONLINE|OFFLINE|AWAY",
  "lastSeen": "ISODate",
  "createdAt": "ISODate"
}
```

### Redis Data Structures

#### Online Users (Set)
```
Key: "online:users"
Value: Set<userId>
TTL: 5 minutes (refreshed on heartbeat)
```

#### User Presence (Hash)
```
Key: "presence:{userId}"
Value: {
  status: "online",
  lastSeen: "timestamp",
  socketId: "session-id"
}
TTL: 10 minutes
```

#### Typing Indicators (Hash)
```
Key: "typing:{conversationId}"
Value: {
  userId: timestamp
}
TTL: 5 seconds
```

## Security Architecture

### Authentication Flow

```
┌────────┐                 ┌────────┐                ┌────────┐
│ Client │                 │  API   │                │  JWT   │
└───┬────┘                 └───┬────┘                └───┬────┘
    │ 1. POST /auth/login      │                         │
    ├─────────────────────────>│                         │
    │                           │ 2. Validate credentials │
    │                           ├────────────────────────>│
    │                           │ 3. Generate JWT         │
    │                           │<────────────────────────┤
    │ 4. Return JWT + Refresh  │                         │
    │<─────────────────────────┤                         │
    │                           │                         │
    │ 5. Request with JWT      │                         │
    ├─────────────────────────>│                         │
    │                           │ 6. Validate JWT         │
    │                           ├────────────────────────>│
    │                           │ 7. Valid                │
    │                           │<────────────────────────┤
    │ 8. Protected Resource    │                         │
    │<─────────────────────────┤                         │
```

### WebSocket Security

1. **Connection Authentication**: JWT token in WebSocket handshake header
2. **Session Validation**: Verify user session on each message
3. **Message Authorization**: Verify sender has permission
4. **Rate Limiting**: Prevent message flooding

## Scalability Considerations

### Horizontal Scaling

1. **Stateless Design**: All session data in Redis
2. **Message Queue**: RabbitMQ handles distributed messaging
3. **Database Sharding**: MongoDB supports horizontal partitioning
4. **Load Balancer**: Distribute WebSocket connections

### Caching Strategy

- **User Presence**: Redis with TTL
- **Online Users**: Redis Set
- **Recent Messages**: Redis with MongoDB fallback
- **Conversation List**: Cache with invalidation on new message

### Performance Optimizations

1. **Database Indexes**:
   - `conversationId` + `createdAt` (messages)
   - `participants` (conversations)
   - `email` (users)

2. **Message Batching**: Group multiple messages in queue

3. **Connection Pooling**: Redis and MongoDB connection pools

4. **Async Processing**: Non-blocking I/O for file uploads

## Testing Strategy

### Unit Tests
- Domain logic tests
- Use case tests
- Mapper tests

### Integration Tests
- Repository tests with TestContainers
- WebSocket integration tests
- Message queue tests

### End-to-End Tests
- Full message flow
- Multi-user scenarios
- File upload/download

## Deployment Architecture

```
┌─────────────────────────────────────────────────────┐
│                  Load Balancer                       │
│                  (Nginx/AWS ELB)                     │
└────────────┬────────────────────────────────────────┘
             │
    ┌────────┴────────┐
    ▼                 ▼
┌─────────┐      ┌─────────┐
│  App 1  │      │  App 2  │  (Multiple instances)
└────┬────┘      └────┬────┘
     │                │
     └────────┬───────┘
              ▼
    ┌──────────────────┐
    │   RabbitMQ       │
    │   (Cluster)      │
    └──────────────────┘
              │
    ┌─────────┴─────────┐
    ▼                   ▼
┌─────────┐      ┌──────────┐
│ MongoDB │      │  Redis   │
│(Replica │      │ (Cluster)│
│  Set)   │      │          │
└─────────┘      └──────────┘
```

## Monitoring & Observability

### Metrics to Track
- WebSocket connections count
- Messages per second
- Message delivery latency
- Queue depth
- Cache hit ratio
- Database query performance

### Logging Strategy
- Structured logging (JSON format)
- Request/Response logging
- Error tracking
- Audit logging for security events

## Future Enhancements

1. **Message Encryption**: End-to-end encryption
2. **Voice/Video Calls**: WebRTC integration
3. **Message Search**: Elasticsearch integration
4. **Push Notifications**: Firebase/APNs
5. **Message Reactions**: Emoji reactions
6. **Message Threading**: Reply to specific messages
7. **User Blocking**: Block/Unblock users
8. **Admin Dashboard**: Monitor and manage system

---

**Last Updated**: February 2026