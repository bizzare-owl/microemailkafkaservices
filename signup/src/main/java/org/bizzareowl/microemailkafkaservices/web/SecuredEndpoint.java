package org.bizzareowl.microemailkafkaservices.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SecuredEndpoint {

    @GetMapping("/secured")
    public String securedEndpoint() {
        return "Hello World!";
    }

}
