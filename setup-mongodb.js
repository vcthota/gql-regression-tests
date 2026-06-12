#!/usr/bin/env mongosh

// MongoDB Setup Script for GraphQL Regression Test Suite
// Run: mongosh < setup-mongodb.js

console.log("=== GraphQL Regression Test Suite - MongoDB Setup ===\n");

// Switch to admin database
db = db.getSiblingDB('admin');

// Create test database
db = db.getSiblingDB('graphql_operations');
console.log("✓ Created database: graphql_operations");

// Create payloads collection with schema validation
db.createCollection('payloads', {
  validator: {
    $jsonSchema: {
      bsonType: 'object',
      required: ['operationName', 'timestamp', 'status'],
      properties: {
        _id: { bsonType: 'objectId' },
        operationName: { 
          bsonType: 'string',
          description: 'GraphQL operation name'
        },
        query: { 
          bsonType: 'string',
          description: 'GraphQL query string'
        },
        variables: { 
          bsonType: 'object',
          description: 'Query variables'
        },
        response: { 
          bsonType: 'object',
          description: 'GraphQL response data'
        },
        timestamp: { 
          bsonType: 'date',
          description: 'Operation execution timestamp'
        },
        status: { 
          bsonType: 'string',
          enum: ['SUCCESS', 'ERROR', 'PENDING'],
          description: 'Operation status'
        },
        duration: { 
          bsonType: 'int',
          description: 'Operation duration in milliseconds'
        },
        errors: { 
          bsonType: 'array',
          description: 'GraphQL errors array'
        },
        metadata: { 
          bsonType: 'object',
          description: 'Additional metadata'
        }
      }
    }
  }
});
console.log("✓ Created collection: payloads");

// Create indexes for better query performance
db.payloads.createIndex({ operationName: 1, timestamp: -1 });
console.log("✓ Created index: operationName, timestamp");

db.payloads.createIndex({ timestamp: -1 });
console.log("✓ Created index: timestamp");

db.payloads.createIndex({ status: 1 });
console.log("✓ Created index: status");

db.payloads.createIndex({ 'metadata.duration': 1 });
console.log("✓ Created index: metadata.duration");

// Create sample data
const samplePayloads = [
  {
    operationName: 'GetUser',
    query: 'query GetUser($id: ID!) { user(id: $id) { id name email } }',
    variables: { id: 'user-123' },
    response: {
      user: { id: 'user-123', name: 'John Doe', email: 'john@example.com' }
    },
    timestamp: new Date('2024-06-12T10:00:00Z'),
    status: 'SUCCESS',
    duration: 150,
    errors: [],
    metadata: { cached: false, source: 'database' }
  },
  {
    operationName: 'GetUser',
    query: 'query GetUser($id: ID!) { user(id: $id) { id name email } }',
    variables: { id: 'user-456' },
    response: {
      user: { id: 'user-456', name: 'Jane Smith', email: 'jane@example.com' }
    },
    timestamp: new Date('2024-06-12T10:05:00Z'),
    status: 'SUCCESS',
    duration: 145,
    errors: [],
    metadata: { cached: true, source: 'cache' }
  },
  {
    operationName: 'GetProduct',
    query: 'query GetProduct($id: ID!) { product(id: $id) { id name price inventory } }',
    variables: { id: 'prod-789' },
    response: {
      product: { id: 'prod-789', name: 'Laptop', price: 999.99, inventory: 50 }
    },
    timestamp: new Date('2024-06-12T10:10:00Z'),
    status: 'SUCCESS',
    duration: 200,
    errors: [],
    metadata: { cached: false, source: 'database' }
  },
  {
    operationName: 'CreateOrder',
    query: 'mutation CreateOrder($items: [OrderItem!]!) { createOrder(items: $items) { id total } }',
    variables: { items: [{ productId: 'prod-789', quantity: 2 }] },
    response: {
      createOrder: { id: 'order-001', total: 1999.98 }
    },
    timestamp: new Date('2024-06-12T10:15:00Z'),
    status: 'SUCCESS',
    duration: 350,
    errors: [],
    metadata: { cached: false, source: 'database', transactional: true }
  },
  {
    operationName: 'GetUser',
    query: 'query GetUser($id: ID!) { user(id: $id) { id name email } }',
    variables: { id: 'user-invalid' },
    response: null,
    timestamp: new Date('2024-06-12T10:20:00Z'),
    status: 'ERROR',
    duration: 50,
    errors: [{
      message: 'User not found',
      path: ['user'],
      extensions: { code: 'NOT_FOUND', statusCode: 404 }
    }],
    metadata: { cached: false }
  },
  {
    operationName: 'ListProducts',
    query: 'query ListProducts($limit: Int!, $offset: Int!) { products(limit: $limit, offset: $offset) { id name price } }',
    variables: { limit: 10, offset: 0 },
    response: {
      products: [
        { id: 'prod-001', name: 'Product 1', price: 99.99 },
        { id: 'prod-002', name: 'Product 2', price: 199.99 },
        { id: 'prod-003', name: 'Product 3', price: 299.99 }
      ]
    },
    timestamp: new Date('2024-06-12T10:25:00Z'),
    status: 'SUCCESS',
    duration: 120,
    errors: [],
    metadata: { cached: false, pagination: { limit: 10, offset: 0, total: 150 } }
  },
  {
    operationName: 'UpdateUserProfile',
    query: 'mutation UpdateUserProfile($id: ID!, $name: String!) { updateUserProfile(id: $id, name: $name) { id name updatedAt } }',
    variables: { id: 'user-123', name: 'John Doe Updated' },
    response: {
      updateUserProfile: { 
        id: 'user-123', 
        name: 'John Doe Updated', 
        updatedAt: '2024-06-12T10:30:00Z' 
      }
    },
    timestamp: new Date('2024-06-12T10:30:00Z'),
    status: 'SUCCESS',
    duration: 180,
    errors: [],
    metadata: { cached: false, transactional: true }
  }
];

db.payloads.insertMany(samplePayloads);
console.log(`✓ Inserted ${samplePayloads.length} sample payloads`);

// Create operations collection for operation metadata
db.createCollection('operations');
console.log("✓ Created collection: operations");

const sampleOperations = [
  {
    id: 'op-001',
    name: 'GetUser',
    type: 'QUERY',
    totalExecutions: 1000,
    successCount: 990,
    errorCount: 10,
    avgDuration: 142,
    minDuration: 45,
    maxDuration: 500,
    lastExecuted: new Date('2024-06-12T10:30:00Z'),
    createdAt: new Date('2024-06-01T00:00:00Z')
  },
  {
    id: 'op-002',
    name: 'GetProduct',
    type: 'QUERY',
    totalExecutions: 500,
    successCount: 500,
    errorCount: 0,
    avgDuration: 195,
    minDuration: 100,
    maxDuration: 400,
    lastExecuted: new Date('2024-06-12T10:25:00Z'),
    createdAt: new Date('2024-06-01T00:00:00Z')
  },
  {
    id: 'op-003',
    name: 'CreateOrder',
    type: 'MUTATION',
    totalExecutions: 250,
    successCount: 240,
    errorCount: 10,
    avgDuration: 350,
    minDuration: 200,
    maxDuration: 800,
    lastExecuted: new Date('2024-06-12T10:15:00Z'),
    createdAt: new Date('2024-06-01T00:00:00Z')
  }
];

db.operations.insertMany(sampleOperations);
console.log(`✓ Inserted ${sampleOperations.length} sample operations`);

// Display collection statistics
console.log("\n=== Database Statistics ===\n");

const payloadCount = db.payloads.countDocuments();
console.log(`Payloads collection: ${payloadCount} documents`);

const operationCount = db.operations.countDocuments();
console.log(`Operations collection: ${operationCount} documents`);

const successPayloads = db.payloads.countDocuments({ status: 'SUCCESS' });
const errorPayloads = db.payloads.countDocuments({ status: 'ERROR' });
console.log(`Success payloads: ${successPayloads}`);
console.log(`Error payloads: ${errorPayloads}`);

const avgDuration = db.payloads.aggregate([
  { $match: { status: 'SUCCESS' } },
  { $group: { _id: null, avgDuration: { $avg: '$duration' } } }
]).toArray();

if (avgDuration.length > 0) {
  console.log(`Average success duration: ${avgDuration[0].avgDuration.toFixed(2)}ms`);
}

// List all collections
console.log("\n=== Collections ===\n");
db.getCollectionNames().forEach(collection => {
  console.log(`✓ ${collection}`);
});

console.log("\n=== Setup Complete ===\n");
console.log("MongoDB setup is ready for regression testing!");
