function() {
    var config = {
        // Original GraphQL Router (for traditional tests)
        baseUrl: 'http://localhost:8080',
        
        // Target GraphQL endpoint for replay
        targetGraphqlUrl: 'http://localhost:4000/graphql',
        
        // Apollo Platform API
        apolloApiUrl: 'http://apollo.graphql.com/listoperations',
        
        // MongoDB configuration
        mongoUri: 'mongodb://localhost:27017',
        mongoDb: 'graphql_operations',
        mongoCollection: 'payloads',
        
        // Report path
        reportPath: 'target/replay-reports',
        
        // Timeouts
        timeout: 5000
    };

    // Environment-specific configuration
    if (karate.env === 'staging') {
        config.baseUrl = 'https://staging-graphql-router.example.com';
        config.targetGraphqlUrl = 'https://staging-graphql.example.com/graphql';
        config.mongoUri = 'mongodb://staging-mongo:27017';
    } else if (karate.env === 'production') {
        config.baseUrl = 'https://graphql-router.example.com';
        config.targetGraphqlUrl = 'https://graphql.example.com/graphql';
        config.mongoUri = 'mongodb://prod-mongo:27017';
    }

    karate.configure('connectTimeout', config.timeout);
    karate.configure('readTimeout', config.timeout);

    return config;
}
