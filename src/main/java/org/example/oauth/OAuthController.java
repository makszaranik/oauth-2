package org.example.oauth;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

import static org.springframework.http.MediaType.APPLICATION_JSON;


@Slf4j
@RestController
@RequestMapping("oauth")
public class OAuthController {

    private final String clientId = "Ov23li7iovjTNpWTdVnU";
    private final String clientSecret = "8e7e124a6d12722f9d32f092313cd6341cc1cf5d";
    private final String redirectUri = "http://localhost:8080/oauth/login/callback";
    private final String state = "random_string";
    private final String codeExchange = "https://github.com/login/oauth/access_token";
    private final RestClient restClient = RestClient.create();

    @GetMapping("login")
    public ResponseEntity<Void> login() {
        UriComponents gitHubAuthUri = UriComponentsBuilder
                .fromUriString("https://github.com/login/oauth/authorize")
                .queryParam("client_id", clientId)
                .queryParam("redirect_uri", redirectUri)
                .queryParam("state", state)
                .queryParam("response_type", "code")
                .queryParam("scope", "repo, user")
                .build();

        log.debug("Github Auth URI: {}", gitHubAuthUri);
        HttpHeaders headers = new HttpHeaders();
        headers.setLocation(gitHubAuthUri.toUri());
        return ResponseEntity.status(HttpStatus.MOVED_PERMANENTLY)
                .headers(headers)
                .build();

    }

    @GetMapping("login/callback")
    public String callback(@RequestParam("code") String code,
                           @RequestParam("state") String stateReceived) {
        log.debug("Github Auth code received: {}", code);

        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("client_id", clientId);
        formData.add("client_secret", clientSecret);
        formData.add("code", code);
        formData.add("redirect_uri", redirectUri);

        String response = restClient.post()
                .uri(codeExchange)
                .body(formData)
                .retrieve()
                .body(String.class);

        log.debug("Github Auth accept response: {}", response);

        return response;
    }




}
