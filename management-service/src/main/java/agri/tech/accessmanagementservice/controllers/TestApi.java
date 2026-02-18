package agri.tech.accessmanagementservice.controllers;

import agri.tech.accessmanagementservice.utils.ApiResponse;
import agri.tech.accessmanagementservice.utils.ResponseHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/test")
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Test", description = "Test endpoints to verify authentication and authorization")
public class TestApi {

    @GetMapping("/data")
    @PreAuthorize("hasAuthority('SCOPE_USER')")
    @Operation(summary = "Get test data", description = "Requires USER authority")
    public ResponseEntity<ApiResponse<Map<String, String>>> testData() {
        return ResponseHandler.success(Map.of("message", "data found success"), "Data retrieved");
    }

    @PostMapping("/save")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    @Operation(summary = "Save test data", description = "Requires ADMIN authority")
    public ResponseEntity<ApiResponse<Map<String, String>>> saveData(@RequestParam String data) {
        return ResponseHandler.success(Map.of("savedData", data), "Data saved");
    }
}
