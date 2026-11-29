package com.claimsplatform.user;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.claimsplatform.contract.domain.ContractType;
import com.claimsplatform.support.AbstractIntegrationTest;
import com.claimsplatform.user.domain.AppUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

class AdminUserIT extends AbstractIntegrationTest {

    private AppUser admin;

    @BeforeEach
    void setUp() {
        admin = fixtures.admin();
    }

    @Test
    void createdAccountCanSignIn() throws Exception {
        mockMvc.perform(post("/api/admin/users")
                        .header(HttpHeaders.AUTHORIZATION, fixtures.bearer(admin))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "Lucie.Martin@horizon-assurances.example", "firstName": "Lucie",
                                 "lastName": "Martin", "role": "CLAIMS_HANDLER", "password": "Bienvenue-2026"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("lucie.martin@horizon-assurances.example"))
                .andExpect(jsonPath("$.enabled").value(true));

        mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        "{\"email\": \"lucie.martin@horizon-assurances.example\", \"password\": \"Bienvenue-2026\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.role").value("CLAIMS_HANDLER"));
    }

    @Test
    void duplicateEmailIsRejected() throws Exception {
        var existing = fixtures.handler();

        mockMvc.perform(post("/api/admin/users")
                        .header(HttpHeaders.AUTHORIZATION, fixtures.bearer(admin))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "%s", "firstName": "Jean", "lastName": "Dupont",
                                 "role": "CLAIMS_HANDLER", "password": "Bienvenue-2026"}
                                """.formatted(existing.getEmail().toUpperCase())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EMAIL_ALREADY_USED"));
    }

    @Test
    void weakInitialPasswordIsRejected() throws Exception {
        mockMvc.perform(post("/api/admin/users")
                        .header(HttpHeaders.AUTHORIZATION, fixtures.bearer(admin))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "paul.bernard@example.com", "firstName": "Paul", "lastName": "Bernard",
                                 "role": "POLICYHOLDER", "password": "motdepasse"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.violations[0].field").value("password"));
    }

    @Test
    void disabledAccountCanNoLongerSignIn() throws Exception {
        var handler = fixtures.handler();

        mockMvc.perform(put("/api/admin/users/{id}", handler.getId())
                        .header(HttpHeaders.AUTHORIZATION, fixtures.bearer(admin))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(update(handler, "CLAIMS_HANDLER", false)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").value(false));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"%s\", \"password\": \"Correct-Horse-42\"}"
                                .formatted(handler.getEmail())))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void administratorCannotLockThemselvesOut() throws Exception {
        mockMvc.perform(put("/api/admin/users/{id}", admin.getId())
                        .header(HttpHeaders.AUTHORIZATION, fixtures.bearer(admin))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(update(admin, "ADMIN", false)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("SELF_LOCKOUT"));
    }

    @Test
    void contractHolderKeepsThePolicyholderRole() throws Exception {
        var holder = fixtures.policyholder();
        fixtures.contract(holder, ContractType.HOME);

        mockMvc.perform(put("/api/admin/users/{id}", holder.getId())
                        .header(HttpHeaders.AUTHORIZATION, fixtures.bearer(admin))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(update(holder, "CLAIMS_HANDLER", true)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("CONTRACT_HOLDER_ROLE_LOCKED"));
    }

    @Test
    void searchFiltersByRoleAndText() throws Exception {
        fixtures.handler();
        fixtures.policyholder();

        mockMvc.perform(get("/api/admin/users")
                        .param("role", "POLICYHOLDER")
                        .header(HttpHeaders.AUTHORIZATION, fixtures.bearer(admin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].role").value("POLICYHOLDER"))
                .andExpect(jsonPath("$.content[0].passwordHash").doesNotExist());
    }

    private static String update(AppUser user, String role, boolean enabled) {
        return """
                {"firstName": "%s", "lastName": "%s", "role": "%s", "enabled": %s}
                """.formatted(user.getFirstName(), user.getLastName(), role, enabled);
    }
}
