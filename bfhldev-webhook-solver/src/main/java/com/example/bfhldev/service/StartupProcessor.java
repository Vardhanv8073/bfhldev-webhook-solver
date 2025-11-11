package com.example.bfhldev.service;

import com.example.bfhldev.dto.GenerateWebhookRequest;
import com.example.bfhldev.dto.GenerateWebhookResponse;
import com.example.bfhldev.dto.TestWebhookRequest;
import com.example.bfhldev.model.SubmissionResult;
import com.example.bfhldev.repository.SubmissionResultRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;

@Component
public class StartupProcessor implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(StartupProcessor.class);

    private final WebClient webClient;
    private final SubmissionResultRepository repository;

    @Value("${bfhldev.generateWebhookUrl}")
    private String generateWebhookUrl;

    @Value("${bfhldev.testWebhookUrl}")
    private String testWebhookUrl;

    @Value("${person.name}")
    private String personName;

    @Value("${person.regno}")
    private String personRegNo;

    @Value("${person.email}")
    private String personEmail;

    public StartupProcessor(WebClient webClient, SubmissionResultRepository repository) {
        this.webClient = webClient;
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        logger.info("StartupProcessor: starting webhook generation flow...");

        GenerateWebhookRequest request = new GenerateWebhookRequest(personName, personRegNo, personEmail);

        logger.info("Sending generateWebhook request to {}", generateWebhookUrl);
        // POST to generateWebhook
        GenerateWebhookResponse response = webClient.post()
                .uri(generateWebhookUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(request), GenerateWebhookRequest.class)
                .retrieve()
                .bodyToMono(GenerateWebhookResponse.class)
                .block();

        if (response == null) {
            logger.error("generateWebhook returned null response. Aborting flow.");
            return;
        }

        String webhookUrl = response.getWebhook();
        String accessToken = response.getAccessToken();

        logger.info("Received webhookUrl: {}", webhookUrl);
        logger.info("Access Token: {}", accessToken);
        logger.debug("Received accessToken: {}", accessToken != null ? "[REDACTED]" : null);

        // Determine which question to use by last 2 digits of regNo
        String lastTwo = extractLastTwoDigits(personRegNo);
        boolean isOdd = isOdd(lastTwo);
        String chosen = isOdd ? "q1" : "q2";
        logger.info("RegNo '{}' -> lastTwo='{}' -> selecting {}", personRegNo, lastTwo, chosen);

        // Load final SQL from classpath
        String solutionPath = "solutions/" + chosen + ".sql";
        String finalQuery = loadResourceAsString(solutionPath);
        if (finalQuery == null) {
            logger.error("Could not load solution file: {}", solutionPath);
            finalQuery = "";
        }

        // Store in DB
        SubmissionResult saved = repository.save(new SubmissionResult(
                webhookUrl, accessToken, personRegNo, finalQuery, OffsetDateTime.now()
        ));
        logger.info("Saved SubmissionResult id={}", saved.getId());

        // Send finalQuery to testWebhook
        logger.info("Sending final query to testWebhook endpoint: {}", testWebhookUrl);
        TestWebhookRequest twReq = new TestWebhookRequest(finalQuery);

        webClient.post()
                .uri(testWebhookUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .headers(h -> {
                    // The challenge says use the accessToken as JWT in Authorization header.
                    // The API docs show Authorization: <accessToken>. If API expects 'Bearer <token>' change here.
                    if (accessToken != null) {
                        h.set("Authorization", accessToken);
                    }
                })
                .body(Mono.just(twReq), TestWebhookRequest.class)
                .retrieve()
                .bodyToMono(String.class)
                .doOnError(err -> logger.error("Failed to POST testWebhook: {}", err.getMessage()))
                .doOnSuccess(resp -> logger.info("testWebhook response: {}", resp))
                .block();

        logger.info("StartupProcessor done.");
    }

    private String loadResourceAsString(String path) {
        try {
            ClassPathResource cpr = new ClassPathResource(path);
            if (!cpr.exists()) return null;
            InputStream is = cpr.getInputStream();
            return StreamUtils.copyToString(is, StandardCharsets.UTF_8).trim();
        } catch (Exception e) {
            logger.error("Error loading resource {}: {}", path, e.getMessage());
            return null;
        }
    }

    private String extractLastTwoDigits(String regNo) {
        if (regNo == null) return "00";
        // Keep only digits and fetch last two digits if possible
        String digits = regNo.replaceAll("\\D+", "");
        if (digits.length() == 0) return "00";
        if (digits.length() == 1) return "0" + digits;
        return digits.substring(digits.length()-2);
    }

    private boolean isOdd(String lastTwoDigits) {
        try {
            int val = Integer.parseInt(lastTwoDigits);
            return val % 2 == 1;
        } catch (Exception e) {
            logger.warn("Unable to parse last two digits '{}', defaulting to odd=false", lastTwoDigits);
            return false;
        }
    }
}
