package com.example.Webhook.model;


public class SubmissionRequest {
    private String finalQuery;

    // Constructor
    public SubmissionRequest(String finalQuery) {
        this.finalQuery = finalQuery;
    }

    // Getter
    public String getFinalQuery() {
        return finalQuery;
    }

    // Setter
    public void setFinalQuery(String finalQuery) {
        this.finalQuery = finalQuery;
    }
}
