package agri.tech.accessmanagementservice.controllers;

import lombok.Getter;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class TestApi {

    @GetMapping("/testData")
    @PreAuthorize("hasAuthority('SCOPE_USER')")
    public Map<String,String> testData(){
        return Map.of("message", "data found success");
    }
    @PostMapping(path = "/save")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public Map<String,String> saveDate(String data){
        return Map.of("savedData", data);
    }
}
