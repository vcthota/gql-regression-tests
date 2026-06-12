package com.graphql.regression;

import com.intuit.karate.junit5.Karate;

public class TestRunner {

    @Karate.Test
    Karate testAll() {
        return Karate.run().relativeTo(getClass());
    }

    @Karate.Test
    Karate testOperations() {
        return Karate.run("classpath:features/operations.feature").relativeTo(getClass());
    }

    @Karate.Test
    Karate testPayloadVerification() {
        return Karate.run("classpath:features/payload-verification.feature").relativeTo(getClass());
    }

    @Karate.Test
    Karate testPerformance() {
        return Karate.run("classpath:features/performance.feature").relativeTo(getClass());
    }

    @Karate.Test
    Karate testReplayFromApollo() {
        return Karate.run("classpath:features/replay-from-apollo.feature").relativeTo(getClass());
    }
}
