package org.bizzareowl.microemailkafkaservices.security;

import javax.crypto.SecretKey;

public record SecretKeyUnsafeVault(SecretKey secretKey) { }
