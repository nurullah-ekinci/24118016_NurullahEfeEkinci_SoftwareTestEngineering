package com.testengineering.tests;

import com.testengineering.base.BaseApiTest;
import com.testengineering.testdata.BookingDataFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.not;

@Tag("regression")
@DisplayName("Health Check & Authentication Regression Tests")
class HealthAndAuthRegressionTest extends BaseApiTest {

    @Test
    @Tag("smoke")
    @DisplayName("GET /ping - Service health check returns 201 and 'Created' within SLA")
    void shouldReturnHealthyStatusOnPing() {
        bookingClient.healthCheck()
                .then()
                .statusCode(201)
                .body(equalTo("Created"))
                .time(withinSla());
    }

    @Test
    @Tag("smoke")
    @DisplayName("POST /auth - Valid credentials return non-empty auth token within SLA")
    void shouldGenerateTokenForValidCredentials() {
        bookingClient.createToken(BookingDataFactory.validAuthRequest())
                .then()
                .statusCode(200)
                .body("token", not(emptyOrNullString()))
                .body("token.length()", greaterThan(5))
                .time(withinSla());
    }

    @Test
    @DisplayName("POST /auth - Invalid credentials return 'Bad credentials' reason within SLA")
    void shouldRejectInvalidCredentials() {
        bookingClient.createToken(BookingDataFactory.invalidAuthRequest())
                .then()
                .statusCode(200)
                .body("reason", equalTo("Bad credentials"))
                .time(withinSla());
    }
}
