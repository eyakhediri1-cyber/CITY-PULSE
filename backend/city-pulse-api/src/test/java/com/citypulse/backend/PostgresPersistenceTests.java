package com.citypulse.backend;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.citypulse.backend.entity.Activity;
import com.citypulse.backend.entity.Category;
import com.citypulse.backend.entity.Reservation;
import com.citypulse.backend.entity.User;
import com.citypulse.backend.repository.ActivityRepository;
import com.citypulse.backend.repository.CategoryRepository;
import com.citypulse.backend.repository.ReservationRepository;
import com.citypulse.backend.repository.UserRepository;

@Testcontainers(disabledWithoutDocker = true)
@ActiveProfiles("test")
@SpringBootTest(properties = {
    "jwt.secret=0123456789abcdef0123456789abcdef",
    "jwt.expiration-ms=3600000"
})
class PostgresPersistenceTests {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
        .withDatabaseName("citypulse_test")
        .withUsername("citypulse")
        .withPassword("citypulse_test");

    @DynamicPropertySource
    static void postgresProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
        registry.add("spring.jpa.database-platform", () -> "org.hibernate.dialect.PostgreSQLDialect");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
        registry.add("spring.flyway.enabled", () -> "true");
    }

    @Autowired UserRepository users;
    @Autowired CategoryRepository categories;
    @Autowired ActivityRepository activities;
    @Autowired ReservationRepository reservations;
    @Autowired PasswordEncoder passwordEncoder;

    @Test
    void persistsUserActivityReservationRelationsWithBcryptPasswordAndFlywaySchema() {
        User user = new User();
        user.setFirstName("Persisted");
        user.setLastName("User");
        user.setEmail("persisted.user@citypulse.tn");
        user.setPassword(passwordEncoder.encode("secret123"));
        user.setRole(User.Role.USER);
        users.saveAndFlush(user);

        assertThat(passwordEncoder.matches("secret123", user.getPassword())).isTrue();

        Category category = new Category("Postgres", "Test category", "PG");
        category = categories.saveAndFlush(category);

        Activity activity = new Activity();
        activity.setTitle("PostgreSQL persistence test");
        activity.setDescription("Verifies Flyway and JPA persistence");
        activity.setLocation("Sousse");
        activity.setAddress("Test address");
        activity.setLatitude(35.8256);
        activity.setLongitude(10.6366);
        activity.setStartDate(LocalDateTime.now().plusDays(1));
        activity.setEndDate(LocalDateTime.now().plusDays(1).plusHours(3));
        activity.setPrice(BigDecimal.valueOf(25));
        activity.setCapacity(10);
        activity.setAvailablePlaces(10);
        activity.setCategory(category);
        activity.setImageUrl("https://example.invalid/test.jpg");
        activity = activities.saveAndFlush(activity);

        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setActivity(activity);
        reservation.setNumberOfPlaces(2);
        reservation.setTotalPrice(BigDecimal.valueOf(50));
        reservation.setReservationReference("CP-POSTGRES-TEST");
        reservation.setStatus(Reservation.Status.CONFIRMED);
        reservation = reservations.saveAndFlush(reservation);

        assertThat(users.findByEmail("persisted.user@citypulse.tn")).isPresent();
        assertThat(activities.findById(activity.getId())).isPresent();
        assertThat(reservations.findById(reservation.getId()))
            .get()
            .extracting(Reservation::getUser)
            .extracting(User::getEmail)
            .isEqualTo("persisted.user@citypulse.tn");
    }
}
