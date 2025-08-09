package com.manh.service;

import com.manh.model.TokenInfo;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class TokenExchangeService {

    @Value("${keycloak.auth-server-url}")
    private String keycloakBase;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${keycloak.source-client.id}")
    private String sourceClientId;

    @Value("${keycloak.source-client.secret}")
    private String sourceClientSecret;

    @Value("${keycloak.target-client.id}")
    private String targetClientId;

    @Value("${keycloak.target-client.secret}")
    private String targetClientSecret;

    @Value("${keycloak.user.username}")
    private String username;

    @Value("${keycloak.user.password}")
    private String password;

    private final RestTemplate restTemplate = new RestTemplate();

    public String getExchangedToken() {
        String tokenEndpoint = keycloakBase + "/realms/" + realm + "/protocol/openid-connect/token";

        // Step 1: Get user access token via Password Grant
        MultiValueMap<String, String> passwordForm = new LinkedMultiValueMap<>();
        passwordForm.add("grant_type", "password");
        passwordForm.add("client_id", sourceClientId);
        passwordForm.add("client_secret", sourceClientSecret);
        passwordForm.add("username", username);
        passwordForm.add("password", password);
        passwordForm.add("audience", targetClientId); // optional if audience check is strict

        String userAccessToken;
        try {
            ResponseEntity<Map> tokenResponse = restTemplate.postForEntity(
                    tokenEndpoint, new HttpEntity<>(passwordForm, createHeaders()), Map.class);
            userAccessToken = (String) tokenResponse.getBody().get("access_token");
        } catch (Exception e) {
            throw new RuntimeException("Failed to get user access token", e);
        }

        // Step 2: Exchange token for target-client
        MultiValueMap<String, String> exchangeForm = new LinkedMultiValueMap<>();
        exchangeForm.add("grant_type", "urn:ietf:params:oauth:grant-type:token-exchange");
        exchangeForm.add("subject_token", userAccessToken);
        exchangeForm.add("subject_token_type", "urn:ietf:params:oauth:token-type:access_token");
        exchangeForm.add("requested_token_type", "urn:ietf:params:oauth:token-type:access_token");
        exchangeForm.add("client_id", targetClientId);
        exchangeForm.add("client_secret", targetClientSecret);

        try {
            ResponseEntity<Map> exchangeResponse = restTemplate.postForEntity(
                    tokenEndpoint, new HttpEntity<>(exchangeForm, createHeaders()), Map.class);
            return (String) exchangeResponse.getBody().get("access_token");
        } catch (Exception e) {
            throw new RuntimeException("Failed to exchange token", e);
        }
    }

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        return headers;
    }

    public TokenInfo getExchangedTokenDecoded() {
        String token = getExchangedToken(); // same method as earlier

        try {
            SignedJWT jwt = SignedJWT.parse(token);
            var claims = jwt.getJWTClaimsSet();

            TokenInfo info = new TokenInfo();
            info.setSubject(claims.getSubject());
            info.setIssuedAt(claims.getIssueTime().toString());
            info.setExpiresAt(claims.getExpirationTime().toString());
            info.setUsername((String) claims.getClaim("preferred_username"));
            info.setAudience(claims.getAudience());
            info.setRoles(((Map<String, Object>) claims.getClaim("realm_access")).get("roles") instanceof List
                    ? (List<String>) ((Map<String, Object>) claims.getClaim("realm_access")).get("roles")
                    : Collections.emptyList());

            return info;

        } catch (Exception e) {
            throw new RuntimeException("Failed to decode JWT", e);
        }
    }
}

