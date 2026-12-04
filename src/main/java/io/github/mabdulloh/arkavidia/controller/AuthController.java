package io.github.mabdulloh.arkavidia.controller;

import io.github.mabdulloh.arkavidia.dto.AuthRes;
import io.github.mabdulloh.arkavidia.dto.RegisterReq;
import io.github.mabdulloh.arkavidia.dto.SignupReq;
import io.github.mabdulloh.arkavidia.dto.UserRes;
import io.github.mabdulloh.arkavidia.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/api/v1/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("OK");
    }

    @PostMapping("/api/v1/register")
    public ResponseEntity<UserRes> register(@Valid @RequestBody RegisterReq req) {
        return ResponseEntity.status(201).body(authService.registerCampus(req));
    }

    @PostMapping("/api/v1/auth/signup")
    public ResponseEntity<AuthRes> signup(@Valid @RequestBody SignupReq req) {
        return ResponseEntity.ok(authService.createAccount(req));
    }
}
