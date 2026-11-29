package com.citypulse.backend;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.notNullValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.ActiveProfiles;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.citypulse.backend.entity.Reservation;
import com.citypulse.backend.entity.User;
import com.citypulse.backend.repository.ActivityRepository;
import com.citypulse.backend.repository.ReservationRepository;
import com.citypulse.backend.repository.UserRepository;
import com.citypulse.backend.service.JwtService;

@SpringBootTest(properties = {
    "jwt.secret=0123456789abcdef0123456789abcdef",
    "jwt.expiration-ms=3600000"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CityPulseIntegrationTests {
    @Autowired MockMvc mockMvc;
    @Autowired UserRepository users;
    @Autowired ReservationRepository reservations;
    @Autowired ActivityRepository activities;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired JwtService jwtService;
    @Autowired JwtEncoder jwtEncoder;

    @BeforeEach
    void setupDemoUser() {
        User demo = users.findByEmail("demo@citypulse.tn").orElseGet(User::new);
        demo.setFirstName("Inès");
        demo.setLastName("Ben Salem");
        demo.setEmail("demo@citypulse.tn");
        demo.setPassword(passwordEncoder.encode("demo123"));
        demo.setRole(User.Role.USER);
        users.save(demo);
    }

    private String bearer(User user) {
        return "Bearer " + jwtService.generateToken(user);
    }

    @Test
    void publicContentAndJwtLoginWork() throws Exception {
        mockMvc.perform(get("/api/categories")).andExpect(status().isOk());
        mockMvc.perform(get("/api/activities")).andExpect(status().isOk());

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"demo@citypulse.tn\",\"password\":\"demo123\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.accessToken", notNullValue()))
            .andExpect(jsonPath("$.tokenType").value("Bearer"))
            .andExpect(jsonPath("$.user.password").doesNotExist());

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"demo@citypulse.tn\",\"password\":\"wrong\"}"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void missingInvalidAndExpiredTokensAreRejected() throws Exception {
        mockMvc.perform(get("/api/reservations/me"))
            .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/reservations/me")
                .header("Authorization", "Bearer invalid-token"))
            .andExpect(status().isUnauthorized());

        Instant now = Instant.now();
        JwtClaimsSet expiredClaims = JwtClaimsSet.builder()
            .issuer("city-pulse")
            .subject("demo@citypulse.tn")
            .issuedAt(now.minusSeconds(7200))
            .expiresAt(now.minusSeconds(3600))
            .claim("roles", java.util.List.of("ROLE_USER"))
            .build();
        JwsHeader expiredHeader = JwsHeader.with(MacAlgorithm.HS256).keyId("city-pulse-key").build();
        String expired = jwtEncoder.encode(JwtEncoderParameters.from(expiredHeader, expiredClaims)).getTokenValue();

        mockMvc.perform(get("/api/reservations/me")
                .header("Authorization", "Bearer " + expired))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void profileAndPublicRegistrationAlwaysReturnUserRole() throws Exception {
        User demo = users.findByEmail("demo@citypulse.tn").orElseThrow();

        mockMvc.perform(get("/api/auth/me")
                .header("Authorization", bearer(demo)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value("demo@citypulse.tn"))
            .andExpect(jsonPath("$.password").doesNotExist());

        mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"firstName\":\"New\",\"lastName\":\"User\",\"email\":\"jwt.user@citypulse.tn\",\"password\":\"secret123\",\"role\":\"ADMIN\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.role").value("USER"))
            .andExpect(jsonPath("$.password").doesNotExist());

        assertThat(users.findByEmail("jwt.user@citypulse.tn").orElseThrow().getRole())
            .isEqualTo(User.Role.USER);
    }

    @Test
    void userAndAdminMutationAuthorizationIsEnforced() throws Exception {
        User demo = users.findByEmail("demo@citypulse.tn").orElseThrow();
        User admin = users.findByEmail("admin@citypulse.tn").orElseGet(() -> {
            User value = new User();
            value.setFirstName("Admin");
            value.setLastName("CityPulse");
            value.setEmail("admin@citypulse.tn");
            value.setPassword(passwordEncoder.encode("admin123"));
            value.setRole(User.Role.ADMIN);
            return users.save(value);
        });

        String activity = "{\"title\":\"Test activity\",\"description\":\"Test\",\"location\":\"Sousse\",\"address\":\"Test\",\"latitude\":35.8256,\"longitude\":10.6366,\"startDate\":\"2030-01-01T10:00:00\",\"endDate\":\"2030-01-01T13:00:00\",\"price\":10,\"capacity\":10,\"categoryId\":1}";

        mockMvc.perform(post("/api/activities")
                .header("Authorization", bearer(demo))
                .contentType(MediaType.APPLICATION_JSON).content(activity))
            .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/activities")
                .header("Authorization", bearer(admin))
                .contentType(MediaType.APPLICATION_JSON).content(activity))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/api/reservations")
                .header("Authorization", bearer(demo))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"activityId\":1,\"numberOfPlaces\":1}"))
            .andExpect(status().isCreated());
    }

    @Test
    void usersCannotReadOrCancelAnotherUsersReservation() throws Exception {
        User demo = users.findByEmail("demo@citypulse.tn").orElseThrow();
        User other = new User();
        other.setFirstName("Other");
        other.setLastName("User");
        other.setEmail("other.user@citypulse.tn");
        other.setPassword(passwordEncoder.encode("secret123"));
        other.setRole(User.Role.USER);
        users.save(other);

        Reservation reservation = new Reservation();
        reservation.setUser(other);
        reservation.setActivity(activities.findAll().stream().findFirst().orElseThrow());
        reservation.setNumberOfPlaces(1);
        reservation.setTotalPrice(java.math.BigDecimal.TEN);
        reservation.setReservationReference("CP-OTHER-TEST");
        reservation.setStatus(Reservation.Status.CONFIRMED);
        reservations.save(reservation);

        mockMvc.perform(get("/api/reservations/999999")
                .header("Authorization", bearer(demo)))
            .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/reservations/" + reservation.getId())
                .header("Authorization", bearer(demo)))
            .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/reservations/" + reservation.getId() + "/cancel")
                .header("Authorization", bearer(demo)))
            .andExpect(status().isForbidden());
    }
}
