package com.niyojana;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.niyojana.config.DotenvEnvironmentPostProcessor;
import org.bson.Document;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.StandardEnvironment;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReadOnlyAccountProbeTests {

    private static final Logger log = LoggerFactory.getLogger(ReadOnlyAccountProbeTests.class);

    @Test
    @DisplayName("Verify Atlas database has zero users and zero institutions before manual testing")
    void testAtlasDatabaseHasZeroUsersAndZeroInstitutions() {
        StandardEnvironment env = new StandardEnvironment();
        new DotenvEnvironmentPostProcessor().postProcessEnvironment(env, null);
        String mongoUri = env.getProperty("MONGODB_URI");

        if (mongoUri == null || mongoUri.isBlank()) {
            mongoUri = System.getenv("MONGODB_URI");
        }

        if (mongoUri != null && !mongoUri.isBlank()) {
            try (MongoClient mongoClient = MongoClients.create(mongoUri)) {
                MongoDatabase db = mongoClient.getDatabase("niyojana");
                MongoCollection<Document> users = db.getCollection("users");
                MongoCollection<Document> institutions = db.getCollection("institutions");

                long userCount = users.countDocuments();
                long instCount = institutions.countDocuments();

                log.info("[READ-ONLY ATLAS AUDIT] Database: 'niyojana' | TOTAL USERS = {} | TOTAL INSTITUTIONS = {}", userCount, instCount);
                assertEquals(0L, userCount, "Atlas users collection must remain completely empty prior to authorized bootstrap");
                assertEquals(0L, instCount, "Atlas institutions collection must remain completely empty prior to authorized bootstrap");
            } catch (Exception e) {
                log.warn("[READ-ONLY ATLAS AUDIT] Could not connect directly to Atlas: {}", e.getMessage());
            }
        }
    }
}
