package com.niyojana;

import com.niyojana.engine.workflow.controller.HealthController;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class HealthControllerTests {

    @Test
    void testGetHealthReturnsUpStatus() {
        HealthController controller = new HealthController();
        ResponseEntity<Map<String, Object>> response = controller.getHealth();

        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());

        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals("UP", body.get("status"));
        assertEquals("NIYOJANA", body.get("application"));
        assertNotNull(body.get("framework"));
        assertNotNull(body.get("engines"));
    }
}
