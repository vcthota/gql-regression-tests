# GraphQL Schema Example
# This is a reference schema for the test suite

type Query {
  # Get all operations
  operations(limit: Int = 10, offset: Int = 0, filter: OperationFilter): [Operation!]!
  
  # Get single operation
  operation(id: ID!): Operation
  
  # User operations
  user(id: ID!): User
  users(limit: Int = 10, offset: Int = 0): UserConnection!
  
  # Product operations
  product(id: ID!): Product
  products(limit: Int = 10, offset: Int = 0): ProductConnection!
  
  # Order operations
  order(id: ID!): Order
  orders(userId: ID!, limit: Int = 10): [Order!]!
  
  # Analytics
  analytics: Analytics!
}

type Mutation {
  # User mutations
  createUser(input: CreateUserInput!): UserPayload!
  updateUserProfile(id: ID!, name: String!, email: String): UserPayload!
  deleteUser(id: ID!): Boolean!
  
  # Order mutations
  createOrder(items: [OrderItemInput!]!): OrderPayload!
  updateOrderStatus(id: ID!, status: OrderStatus!): OrderPayload!
  cancelOrder(id: ID!): OrderPayload!
  
  # Operation mutations
  retryOperation(id: ID!): OperationPayload!
}

# ===== Types =====

type Operation {
  id: ID!
  name: String!
  status: OperationStatus!
  operationType: OperationType!
  duration: Int!
  timestamp: DateTime!
  payload: OperationPayload!
  errors: [GraphQLError!]
  metrics: OperationMetrics!
}

type OperationPayload {
  query: String!
  variables: JSON
  response: JSON
}

type OperationMetrics {
  duration: Int!
  responseTime: Int!
  cacheHit: Boolean!
  resolverTime: Int!
}

type User {
  id: ID!
  name: String!
  email: String!
  createdAt: DateTime!
  orders: [Order!]!
}

type UserConnection {
  edges: [UserEdge!]!
  pageInfo: PageInfo!
  totalCount: Int!
}

type UserEdge {
  cursor: String!
  node: User!
}

type Product {
  id: ID!
  name: String!
  price: Float!
  inventory: Int!
  description: String
  category: String
}

type ProductConnection {
  edges: [ProductEdge!]!
  pageInfo: PageInfo!
  totalCount: Int!
}

type ProductEdge {
  cursor: String!
  node: Product!
}

type Order {
  id: ID!
  userId: ID!
  items: [OrderItem!]!
  total: Float!
  status: OrderStatus!
  createdAt: DateTime!
  updatedAt: DateTime!
}

type OrderItem {
  productId: ID!
  quantity: Int!
  price: Float!
}

type Analytics {
  totalRequests: Int!
  successCount: Int!
  errorCount: Int!
  avgResponseTime: Float!
  totalDuration: Int!
}

type PageInfo {
  hasNextPage: Boolean!
  hasPreviousPage: Boolean!
  startCursor: String
  endCursor: String
}

type GraphQLError {
  message: String!
  path: [String!]
  extensions: JSON
}

# ===== Payloads =====

type UserPayload {
  user: User
  errors: [GraphQLError!]
  success: Boolean!
}

type OrderPayload {
  order: Order
  errors: [GraphQLError!]
  success: Boolean!
}

type OperationPayload {
  operation: Operation
  errors: [GraphQLError!]
  success: Boolean!
}

# ===== Inputs =====

input CreateUserInput {
  name: String!
  email: String!
  password: String!
}

input OperationFilter {
  status: OperationStatus
  operationType: OperationType
  timeRange: DateRange
}

input DateRange {
  from: DateTime!
  to: DateTime!
}

input OrderItemInput {
  productId: ID!
  quantity: Int!
}

# ===== Enums =====

enum OperationStatus {
  SUCCESS
  ERROR
  PENDING
  TIMEOUT
  CANCELLED
}

enum OperationType {
  QUERY
  MUTATION
  SUBSCRIPTION
}

enum OrderStatus {
  PENDING
  PROCESSING
  SHIPPED
  DELIVERED
  CANCELLED
  RETURNED
}

# ===== Scalars =====

scalar DateTime
scalar JSON

# ===== Test Queries =====

# Query all operations
query {
  operations(limit: 10) {
    id
    name
    status
    duration
    timestamp
    operationType
  }
}

# Query with filter
query {
  operations(filter: { status: SUCCESS }) {
    id
    name
    status
    payload {
      query
      variables
      response
    }
  }
}

# Query user
query GetUser($id: ID!) {
  user(id: $id) {
    id
    name
    email
    orders {
      id
      total
      status
    }
  }
}

# Query with pagination
query ListUsers($limit: Int!, $offset: Int!) {
  users(limit: $limit, offset: $offset) {
    edges {
      cursor
      node {
        id
        name
        email
      }
    }
    pageInfo {
      hasNextPage
      hasPreviousPage
    }
    totalCount
  }
}

# Mutation example
mutation CreateOrder($items: [OrderItemInput!]!) {
  createOrder(items: $items) {
    order {
      id
      total
      status
    }
    success
    errors {
      message
      path
    }
  }
}

# Nested query
query ComplexQuery {
  operations(limit: 5) {
    id
    name
    status
    payload {
      response
    }
    metrics {
      duration
      responseTime
      cacheHit
    }
  }
  user(id: "user-123") {
    id
    name
    email
  }
}
