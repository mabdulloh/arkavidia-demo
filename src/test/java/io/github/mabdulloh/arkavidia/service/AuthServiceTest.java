package io.github.mabdulloh.arkavidia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.mabdulloh.arkavidia.dto.AuthRes;
import io.github.mabdulloh.arkavidia.dto.RegisterReq;
import io.github.mabdulloh.arkavidia.dto.SignupReq;
import io.github.mabdulloh.arkavidia.dto.UserRes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AuthServiceTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService();
    }

    @Test
    @DisplayName("Registers valid .ac.id email with pending status")
    void shouldRegisterValidCampusEmail() {
        UserRes result = authService.registerCampus(new RegisterReq("budi@itb.ac.id"));

        assertEquals("budi@itb.ac.id", result.email());
        assertEquals("pending", result.status());
    }

    @Test
    @DisplayName("Supports multi-level academic subdomains ending with .ac.id")
    void shouldAcceptAcademicSubdomainEmail() {
        UserRes result = authService.registerCampus(new RegisterReq("nim13522001@std.stei.itb.ac.id"));

        assertEquals("nim13522001@std.stei.itb.ac.id", result.email());
        assertEquals("pending", result.status());
    }

    @Test
    @DisplayName("Trims whitespace and lowercases email before registering")
    void shouldNormalizeEmailCaseAndWhitespace() {
        UserRes result = authService.registerCampus(new RegisterReq("  Siti.Aminah@UI.AC.ID  "));

        assertEquals("siti.aminah@ui.ac.id", result.email());
        assertEquals("pending", result.status());
    }

    @Test
    @DisplayName("Throws IllegalArgumentException when email domain is not .ac.id")
    void shouldRejectNonCampusDomain() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> authService.registerCampus(new RegisterReq("budi@gmail.com"))
        );

        assertEquals("Email harus menggunakan domain kampus (.ac.id)", ex.getMessage());
    }

    @Test
    @DisplayName("Throws IllegalArgumentException when .ac.id appears in local part instead of domain suffix")
    void shouldRejectSpoofedDomainSuffix() {
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.registerCampus(new RegisterReq("budi.ac.id@gmail.com"))
        );
    }

    @Test
    @DisplayName("Throws IllegalStateException on duplicate email regardless of casing")
    void shouldRejectDuplicateCampusEmailCaseInsensitively() {
        authService.registerCampus(new RegisterReq("andi@ugm.ac.id"));

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> authService.registerCampus(new RegisterReq("  ANDI@UGM.AC.ID "))
        );

        assertEquals("Email kampus sudah terdaftar", ex.getMessage());
    }

    @Test
    @DisplayName("Creates generic account with normalized email and active status")
    void shouldCreateGenericAccount() {
        AuthRes result = authService.createAccount(new SignupReq("  Guest@Example.COM "));

        assertEquals("guest@example.com", result.email());
        assertEquals("active", result.status());
    }

    @Test
    @DisplayName("Clears registered emails so previously registered address can register again")
    void shouldClearRegisteredEmails() {
        authService.registerCampus(new RegisterReq("rina@its.ac.id"));
        authService.clear();

        UserRes result = authService.registerCampus(new RegisterReq("rina@its.ac.id"));
        assertEquals("rina@its.ac.id", result.email());
        assertEquals("pending", result.status());
    }
}
