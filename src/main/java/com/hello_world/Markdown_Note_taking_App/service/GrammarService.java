package com.hello_world.Markdown_Note_taking_App.service;

import com.hello_world.Markdown_Note_taking_App.dto.GrammarCheckResult;
import com.hello_world.Markdown_Note_taking_App.dto.LanguageToolMatch;
import com.hello_world.Markdown_Note_taking_App.dto.LanguageToolResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Service
public class GrammarService {

    private final RestTemplate restTemplate;
    private final Environment env;
    private final String languageToolUrl;
    private final String languageCode;

    public GrammarService(
            RestTemplate restTemplate,
            Environment env) {
        this.restTemplate = restTemplate;
        this.env = env;
        this.languageToolUrl = env.getProperty("languagetool.url");
        this.languageCode = env.getProperty("languagetool.language");
    }

    public GrammarCheckResult check(String plainText) {
        if (plainText == null || plainText.isBlank()) {
            GrammarCheckResult result = new GrammarCheckResult();
            result.setIssues(List.of("Text is empty."));
            return result;
        }

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("text", plainText);
        body.add("language", languageCode);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        HttpEntity<MultiValueMap<String, String>> request =
                new HttpEntity<>(body, headers);

        ResponseEntity<LanguageToolResponse> response =
                restTemplate.postForEntity(
                        languageToolUrl,
                        request,
                        LanguageToolResponse.class
                );

        LanguageToolResponse lt = response.getBody();

        GrammarCheckResult result = new GrammarCheckResult();
        List<String> issues = new ArrayList<>();

        if (lt != null && lt.getMatches() != null) {
            for (LanguageToolMatch match : lt.getMatches()) {
                StringBuilder sb = new StringBuilder();
                sb.append(match.getMessage());
                if (match.getReplacements() != null && !match.getReplacements().isEmpty()) {
                    sb.append(" Suggestion: ")
                            .append(match.getReplacements().get(0).getValue());
                }
                issues.add(sb.toString());
            }
        }

        result.setIssues(issues);
        return result;
    }
}