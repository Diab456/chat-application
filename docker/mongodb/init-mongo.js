cat > mongodb/init-mongo.js << 'EOF'
// MongoDB Initialization Script for Chat Application

// Switch to the chat application database
db = db.getSiblingDB('chatapp');

// Create collections with schema validation
db.createCollection('users', {
    validator: {
        $jsonSchema: {
            bsonType: 'object',
            required: ['username', 'email', 'password', 'createdAt'],
            properties: {
                username: { bsonType: 'string' },
                email: {
                    bsonType: 'string',
                    pattern: '^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$'
                },
                password: { bsonType: 'string' },
                displayName: { bsonType: 'string' },
                avatar: { bsonType: 'string' },
                status: { enum: ['ONLINE', 'OFFLINE', 'AWAY', 'BUSY'] },
                lastSeen: { bsonType: 'date' },
                createdAt: { bsonType: 'date' },
                updatedAt: { bsonType: 'date' }
            }
        }
    }
});

db.createCollection('conversations', {
    validator: {
        $jsonSchema: {
            bsonType: 'object',
            required: ['type', 'participants', 'createdAt'],
            properties: {
                type: { enum: ['PRIVATE', 'GROUP'] },
                participants: { bsonType: 'array', minItems: 2, items: { bsonType: 'string' } },
                groupName: { bsonType: 'string' },
                groupAvatar: { bsonType: 'string' },
                lastMessage: { bsonType: 'object' },
                unreadCount: { bsonType: 'object' },
                createdAt: { bsonType: 'date' },
                updatedAt: { bsonType: 'date' }
            }
        }
    }
});

db.createCollection('messages', {
    validator: {
        $jsonSchema: {
            bsonType: 'object',
            required: ['conversationId', 'senderId', 'content', 'type', 'createdAt'],
            properties: {
                conversationId: { bsonType: 'string' },
                senderId: { bsonType: 'string' },
                recipientId: { bsonType: 'string' },
                content: { bsonType: 'string' },
                type: { enum: ['TEXT', 'IMAGE', 'FILE', 'VIDEO', 'AUDIO'] },
                status: { enum: ['SENT', 'DELIVERED', 'READ'] },
                metadata: { bsonType: 'object' },
                createdAt: { bsonType: 'date' },
                updatedAt: { bsonType: 'date' },
                deliveredAt: { bsonType: 'date' },
                readAt: { bsonType: 'date' }
            }
        }
    }
});

db.createCollection('file_metadata', {
    validator: {
        $jsonSchema: {
            bsonType: 'object',
            required: ['messageId', 'fileName', 'fileSize', 'fileType', 'uploadedAt'],
            properties: {
                messageId: { bsonType: 'string' },
                fileName: { bsonType: 'string' },
                fileSize: { bsonType: 'long' },
                fileType: { bsonType: 'string' },
                fileUrl: { bsonType: 'string' },
                uploadedBy: { bsonType: 'string' },
                uploadedAt: { bsonType: 'date' }
            }
        }
    }
});

// Indexes
db.users.createIndex({ 'email': 1 }, { unique: true });
db.users.createIndex({ 'username': 1 }, { unique: true });
db.users.createIndex({ 'createdAt': -1 });

db.conversations.createIndex({ 'participants': 1 });
db.conversations.createIndex({ 'type': 1 });
db.conversations.createIndex({ 'updatedAt': -1 });
db.conversations.createIndex({ 'participants': 1, 'type': 1 });

db.messages.createIndex({ 'conversationId': 1, 'createdAt': -1 });
db.messages.createIndex({ 'senderId': 1 });
db.messages.createIndex({ 'recipientId': 1 });
db.messages.createIndex({ 'status': 1 });
db.messages.createIndex({ 'conversationId': 1, 'status': 1 });
db.messages.createIndex({ 'createdAt': -1 });
db.messages.createIndex({ 'content': 'text' });

db.file_metadata.createIndex({ 'messageId': 1 });
db.file_metadata.createIndex({ 'uploadedBy': 1 });
db.file_metadata.createIndex({ 'uploadedAt': -1 });

print('MongoDB initialization completed successfully!');
EOF