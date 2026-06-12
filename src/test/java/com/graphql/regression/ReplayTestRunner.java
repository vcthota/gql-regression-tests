package com.graphql.regression;

import com.graphql.regression.orchestrator.ReplayOrchestrator;
import org.junit.jupiter.api.Test;

public class ReplayTestRunner {

    @Test
    public void testReplayFromApollo() throws Exception {
        // Configuration
        String targetGraphqlUrl = System.getProperty("target.graphql.url", "http://localhost:4000/graphql");
        String mongoUri = System.getProperty("mongo.uri", "mongodb://localhost:27017");
        String mongoDb = System.getProperty("mongo.db", "graphql_operations");
        String mongoCollection = System.getProperty("mongo.collection", "payloads");
        String reportPath = System.getProperty("report.path", "target/replay-reports");

        // Create and execute orchestrator
        ReplayOrchestrator orchestrator = new ReplayOrchestrator(
            targetGraphqlUrl,
            mongoUri,
            mongoDb,
            mongoCollection,
            reportPath
        );

        orchestrator.executeReplay();
    }
}
