package org.bizzareowl.microemailkafkaservices.requests;

public record SignInRequest(String email, String code) { }
