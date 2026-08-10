package odontograme.rest;

import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@CrossOrigin
@RestController
public class HealthController {

    private static final Logger log = LoggerFactory.getLogger(HealthController.class);

    @Autowired
    private MongoTemplate mongoTemplate;

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> status = new HashMap<>();
        status.put("status", "UP");

        try {
            // Check MongoDB connectivity
            Document ping = mongoTemplate.executeCommand("{ping: 1}");
            if (ping.containsKey("ok") && ((Number) ping.get("ok")).doubleValue() == 1.0) {
                status.put("database", "UP");
                return ResponseEntity.ok(status);
            }
            log.warn("MongoDB ping did not report success: {}", ping.toJson());
            return down(status, "MongoDB ping did not report success");
        } catch (Exception e) {
            log.error("Health check failed: MongoDB is unreachable", e);
            return down(status, "MongoDB is unreachable");
        }
    }

    private ResponseEntity<Map<String, Object>> down(Map<String, Object> status, String reason) {
        status.put("database", "DOWN");
        status.put("status", "DOWN");
        status.put("reason", reason);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(status);
    }
}
