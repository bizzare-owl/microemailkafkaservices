package org.bizzareowl.microemailkafkaservices.security;

import java.util.HashMap;
import java.util.Map;

public class CodesForEmailRepository {

    private final Map<String, String> emailToCodeMap = new HashMap<>();

    public void addCodeForEmail(String email, String code) {
        emailToCodeMap.put(email, code);
    }

    public void removeCodeForEmail(String email) {
        emailToCodeMap.remove(email);
    }

    public String getCodeForEmail(String email) {
        return emailToCodeMap.get(email);
    }

    public boolean containsCodeForEmail(String email) {
        return emailToCodeMap.containsKey(email);
    }

}
