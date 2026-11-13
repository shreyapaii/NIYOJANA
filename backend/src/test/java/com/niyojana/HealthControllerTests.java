package com.niyojana;

import com.niyojana.engine.workflow.controller.HealthController;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class HealthControllerTests {

    @Test
    void testGetHealthReflectsEngineAndDbStatus() {
        HealthController controller = new HealthController();
        ResponseEntity<Map<String, Object>> response = controller.getHealth();

        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());

        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals("NIYOJANA", body.get("application"));
        assertEquals("1.0.0", body.get("version"));
        assertNotNull(body.get("javaVersion"));
        assertNotNull(body.get("framework"));

        // Without MongoTemplate mock, it should report DISCONNECTED and DEGRADED
        assertEquals("DISCONNECTED", body.get("mongoStatus"));
        assertEquals("DEGRADED", body.get("status"));

        @SuppressWarnings("unchecked")
        Map<String, String> engines = (Map<String, String>) body.get("engines");
        assertNotNull(engines);
        assertTrue(engines.get("engine4_data_management").contains("UNAVAILABLE"),
                "Engine 4 must report UNAVAILABLE when database is disconnected");
        assertTrue(engines.get("engine2_web_workflow").contains("OPERATIONAL"),
                "Engine 2 must report OPERATIONAL");
    }
}
