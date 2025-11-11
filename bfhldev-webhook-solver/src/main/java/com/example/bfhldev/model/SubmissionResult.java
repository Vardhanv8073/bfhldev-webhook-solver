package com.example.bfhldev.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "submission_result")
public class SubmissionResult {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(length = 2048)
    private String webhookUrl;

    @Column(length = 2048)
    private String accessToken;

    private String regNo;

    @Column(length = 4096)
    private String finalQuery;

    private OffsetDateTime submittedAt;

    public SubmissionResult() {}

    public SubmissionResult(String webhookUrl, String accessToken, String regNo, String finalQuery, OffsetDateTime submittedAt) {
        this.webhookUrl = webhookUrl;
        this.accessToken = accessToken;
        this.regNo = regNo;
        this.finalQuery = finalQuery;
        this.submittedAt = submittedAt;
    }

    public Long getId() { return id; }
    public String getWebhookUrl() { return webhookUrl; }
    public String getAccessToken() { return accessToken; }
    public String getRegNo() { return regNo; }
    public String getFinalQuery() { return finalQuery; }
    public OffsetDateTime getSubmittedAt() { return submittedAt; }

    public void setId(Long id) { this.id = id; }
    public void setWebhookUrl(String webhookUrl) { this.webhookUrl = webhookUrl; }
    public void setAccessToken(String accessToken) { this.accessToken = accessToken; }
    public void setRegNo(String regNo) { this.regNo = regNo; }
    public void setFinalQuery(String finalQuery) { this.finalQuery = finalQuery; }
    public void setSubmittedAt(OffsetDateTime submittedAt) { this.submittedAt = submittedAt; }
}
