package com.manh.controller;

import com.manh.model.TokenInfo;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Controller
public class TokenExchangeController {

    @Value("${keycloak.token-uri}")
    private String tokenUri;

    @Value("${keycloak.source-client.id}")
    private String sourceClientId;

    @Value("${keycloak.source-client.secret}")
    private String sourceClientSecret;

    @Value("${keycloak.target-client.id}")
    private String targetClientId;

    @Value("${keycloak.target-client.secret}")
    private String targetClientSecret;

    private final RestTemplate restTemplate = new RestTemplate();

    // Redirect to login if not authenticated
    @GetMapping("/")
    public String home() {
        return "redirect:/login";  // Always redirect to the login form
    }

    @GetMapping("/login")
    public String showForm() {
        return "login-form";
    }

    @PostMapping("/exchangetoken")
    public String exchangeToken(@RequestParam String username,
                                @RequestParam String password,
                                Model model) {

        // Step 1: Get token for user
        MultiValueMap<String, String> passwordForm = new LinkedMultiValueMap<>();
        passwordForm.add("grant_type", "password");
        passwordForm.add("client_id", sourceClientId);
        passwordForm.add("client_secret", sourceClientSecret);
        passwordForm.add("username", username);
        passwordForm.add("password", password);
        passwordForm.add("audience", targetClientId);

        ResponseEntity<Map> tokenResponse = restTemplate.postForEntity(
                tokenUri, new HttpEntity<>(passwordForm, createHeaders()), Map.class);
        String userToken = (String) tokenResponse.getBody().get("access_token");

        // Step 2: Exchange token
        MultiValueMap<String, String> exchangeForm = new LinkedMultiValueMap<>();
        exchangeForm.add("grant_type", "urn:ietf:params:oauth:grant-type:token-exchange");
        exchangeForm.add("subject_token", userToken);
        exchangeForm.add("subject_token_type", "urn:ietf:params:oauth:token-type:access_token");
        exchangeForm.add("requested_token_type", "urn:ietf:params:oauth:token-type:access_token");
        exchangeForm.add("client_id", targetClientId);
        exchangeForm.add("client_secret", targetClientSecret);

        ResponseEntity<Map> exchangeResponse = restTemplate.postForEntity(
                tokenUri, new HttpEntity<>(exchangeForm, createHeaders()), Map.class);

        String exchangedToken = (String) exchangeResponse.getBody().get("access_token");

        // Step 3: Use exchanged token to call the batch job API
        HttpHeaders batchHeaders = new HttpHeaders();
        batchHeaders.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        batchHeaders.setBearerAuth(exchangedToken); // 🔐 Auth header

        MultiValueMap<String, String> batchParams = new LinkedMultiValueMap<>();
        batchParams.add("query", "SELECT * FROM customer");
        batchParams.add("outputPath", "/Users/bdatta/Documents/KEYCLOAK_UPGRADE/TokenExchange/spring-boot-3-mysql-data-into-pdf-batch-job-with-api");

        HttpEntity<MultiValueMap<String, String>> batchRequest = new HttpEntity<>(batchParams, batchHeaders);

        ResponseEntity<String> batchResponse = restTemplate.postForEntity(
                "http://localhost:9087/batch/run", batchRequest, String.class);

        model.addAttribute("batchResult", batchResponse.getBody());

        // Step 4: Decode token and show info
        TokenInfo info = decodeJwt(exchangedToken);
        model.addAttribute("info", info);

        return "result";
    }


    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        return headers;
    }

    private TokenInfo decodeJwt(String token) {
        try {
            SignedJWT jwt = SignedJWT.parse(token);
            JWTClaimsSet claims = jwt.getJWTClaimsSet();

            TokenInfo info = new TokenInfo();
            info.setSubject(claims.getSubject());
            info.setUsername((String) claims.getClaim("preferred_username"));
            info.setIssuedAt(claims.getIssueTime().toString());
            info.setExpiresAt(claims.getExpirationTime().toString());
            info.setAudience(claims.getAudience());

            Object roles = ((Map<String, Object>) claims.getClaim("realm_access")).get("roles");
            info.setRoles(roles instanceof List ? (List<String>) roles : Collections.emptyList());
            return info;
        } catch (Exception e) {
            throw new RuntimeException("Failed to decode token", e);
        }
    }
}

