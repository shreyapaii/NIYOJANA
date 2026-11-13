package com.niyojana.engine.workflow.controller;

import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Engine 2: Web Interaction & Workflow Engine
 * Health Check Controller for environment, runtime, and engine status verification
 */
@RestController
@RequestMapping("/api/v1/health")
public class HealthController {

    @Value("${app.name:NIYOJANA}")
    private String appName = "NIYOJANA";

    @Value("${app.version:1.0.0}")
    private String appVersion = "1.0.0";

    @Autowired(required = false)
    private MongoTemplate mongoTemplate;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getHealth() {
        Map<String, Object> health = new LinkedHashMap<>();

        // 1. Probe MongoDB connectivity safely
        String mongoStatus = "DISCONNECTED";
        String mongoDetail = "MongoTemplate not configured";
        boolean isMongoConnected = false;

        if (mongoTemplate != null) {
            try {
                Document pingResult = mongoTemplate.getDb().runCommand(new Document("ping", 1));
                if (pingResult.containsKey("ok")) {
                    mongoStatus = "CONNECTED";
                    mongoDetail = "Active connection to database: " + mongoTemplate.getDb().getName();
                    isMongoConnected = true;
                }
            } catch (Exception e) {
                mongoStatus = "DISCONNECTED";
                mongoDetail = "Database offline (" + e.getClass().getSimpleName() + ")";
                isMongoConnected = false;
            }
        }

        // Overall status is DEGRADED if database is unreachable, UP when fully connected
        health.put("status", isMongoConnected ? "UP" : "DEGRADED");
        health.put("application", appName);
        health.put("version", appVersion);
        health.put("javaVersion", System.getProperty("java.version"));
        health.put("framework", "Spring Boot 3.3.5");
        health.put("timestamp", Instant.now().toString());

        // Database status details
        Map<String, String> dbInfo = new LinkedHashMap<>();
        dbInfo.put("status", mongoStatus);
        dbInfo.put("detail", mongoDetail);
        health.put("database", dbInfo);
        health.put("mongoStatus", mongoStatus);

        // Architecture Engine Status
        Map<String, String> engines = new LinkedHashMap<>();
        engines.put("engine1_academic_scheduling", "STANDBY (Algorithm & Validation Engine)");
        engines.put("engine2_web_workflow", "OPERATIONAL (REST API & Workflow Engine)");
        engines.put("engine3_execution_coordination", "STANDBY (Concurrency & Timeout Engine)");
        
        // Engine 4 reflects true database availability
        if (isMongoConnected) {
            engines.put("engine4_data_management", "OPERATIONAL (MongoDB Connected)");
        } else {
            engines.put("engine4_data_management", "UNAVAILABLE (MongoDB Disconnected - Persistence Offline)");
        }
        health.put("engines", engines);

        return ResponseEntity.ok(health);
    }
}
