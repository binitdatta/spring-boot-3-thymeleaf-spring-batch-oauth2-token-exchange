package com.manh.controller;

import com.manh.model.TokenInfo;
import com.manh.service.TokenExchangeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class JobSchedulerController {

    private final TokenExchangeService tokenExchangeService;

    public JobSchedulerController(TokenExchangeService tokenExchangeService) {
        this.tokenExchangeService = tokenExchangeService;
    }

    @PostMapping("/schedule")
    public ResponseEntity<?> scheduleJob() {
        String exchangedToken = tokenExchangeService.getExchangedToken();

        // Placeholder: Use exchangedToken to trigger actual job logic
        return ResponseEntity.ok(Map.of("access_token", exchangedToken));
    }

    @PostMapping("/expanded")
    public ResponseEntity<TokenInfo> getExpandedtoken() {
        TokenInfo info = tokenExchangeService.getExchangedTokenDecoded();
        return ResponseEntity.ok(info);
    }
}

