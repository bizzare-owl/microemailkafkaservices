package org.bizzareowl.microemailkafkaservices.web;

import org.bizzareowl.microemailkafkaservices.config.SecurityConfig;
import org.bizzareowl.microemailkafkaservices.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SecuredEndpointTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    JwtService jwtService;

    @Test
    @WithAnonymousUser
    void trySecureEndpointShouldReturn403() throws Exception {
        mockMvc.perform(get("/secured")).andExpect(status().isForbidden());
    }

    @Test
    void trySecureEndpointWithJwtAuthShouldReturn200() throws Exception {
        mockMvc.perform(get("/secured").header("Authorization", "Bearer " + jwtService.generateToken("email").token())).andExpect(status().isOk());
    }

}
