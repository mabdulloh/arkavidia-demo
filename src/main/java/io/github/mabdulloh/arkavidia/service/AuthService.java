package io.github.mabdulloh.arkavidia.service;

import io.github.mabdulloh.arkavidia.dto.AuthRes;
import io.github.mabdulloh.arkavidia.dto.RegisterReq;
import io.github.mabdulloh.arkavidia.dto.SignupReq;
import io.github.mabdulloh.arkavidia.dto.UserRes;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final Set<String> registeredEmails = ConcurrentHashMap.newKeySet();
    private static final String CAMPUS_EMAIL = ".ac.id";
    private static final String STATUS_PENDING = "pending";
    private static final String STATUS_ACTIVE = "active";

    public UserRes registerCampus(RegisterReq req) {
        String normalizedEmail = req.email().trim().toLowerCase();

        if (!normalizedEmail.endsWith(CAMPUS_EMAIL)) {
            throw new IllegalArgumentException("Email harus menggunakan domain kampus (.ac.id)");
        }

        if (!registeredEmails.add(normalizedEmail)) {
            throw new IllegalStateException("Email kampus sudah terdaftar");
        }

        return new UserRes(normalizedEmail, STATUS_PENDING);
    }

    public AuthRes createAccount(SignupReq req) {
        String normalizedEmail = req.email().trim().toLowerCase();
        registeredEmails.add(normalizedEmail);
        return new AuthRes(normalizedEmail, STATUS_ACTIVE);
    }

    public void clear() {
        registeredEmails.clear();
    }
}
