package org.bizzareowl.microemailkafkaservices.web;

import lombok.RequiredArgsConstructor;
import org.bizzareowl.microemailkafkaservices.kafka.CodesForEmailsRequestSender;
import org.bizzareowl.microemailkafkaservices.requests.SignInRequest;
import org.bizzareowl.microemailkafkaservices.requests.SignUpRequest;
import org.bizzareowl.microemailkafkaservices.responses.SignInResponse;
import org.bizzareowl.microemailkafkaservices.responses.SignUpResponse;
import org.bizzareowl.microemailkafkaservices.security.CodesForEmailRepository;
import org.bizzareowl.microemailkafkaservices.security.JwtService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final JwtService jwtService;
    private final CodesForEmailRepository codesForEmailRepository;
    private final CodesForEmailsRequestSender codesForEmailsRequestSender;

    @PostMapping("/signup")
    public SignUpResponse signUp(@RequestBody SignUpRequest signUpRequest) {
        if (signUpRequest == null) {
            throw new IllegalArgumentException("SignUpRequest cannot be null");
        }

        codesForEmailsRequestSender.send(signUpRequest.email());

        return new SignUpResponse("Check your email for access code then enter code at sign in endpoint");
    }

    @PostMapping("/signin")
    public SignInResponse signIn(@RequestBody SignInRequest signInRequest) {
        if (signInRequest == null) {
            throw new IllegalArgumentException("SignInRequest cannot be null");
        }

        if (!codesForEmailRepository.containsCodeForEmail(signInRequest.email())) {
            throw new IllegalArgumentException("Invalid email address provided");
        }

        if (codesForEmailRepository.getCodeForEmail(signInRequest.email()).equals(signInRequest.code())) {
            codesForEmailRepository.removeCodeForEmail(signInRequest.email());
            return new SignInResponse(jwtService.generateToken(signInRequest.email()).token());
        }

        throw new IllegalArgumentException("Invalid code for email");
    }

}
