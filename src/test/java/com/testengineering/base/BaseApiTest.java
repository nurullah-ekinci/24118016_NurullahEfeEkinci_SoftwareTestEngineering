package com.testengineering.base;

import com.testengineering.clients.BookingClient;
import com.testengineering.config.ConfigManager;
import com.testengineering.models.Booking;
import com.testengineering.testdata.BookingDataFactory;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import org.hamcrest.Matcher;
import org.junit.jupiter.api.BeforeAll;

import java.util.Locale;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.lessThan;

/**
 * Base test class configuring shared Rest Assured specifications and reusable assertion helpers.
 */
public abstract class BaseApiTest {

    static {
        // Prevent Rest Assured's internal HTTPBuilder from hitting the Turkish 'i' -> 'İ' Status lookup bug.
        Locale.setDefault(Locale.US);
    }

    protected static BookingClient bookingClient;

    @BeforeAll
    static void setupRestAssured() {
        RequestSpecBuilder specBuilder = new RequestSpecBuilder()
                .setBaseUri(ConfigManager.getBaseUrl())
                .setContentType(ContentType.JSON)
                .addHeader("Accept", "application/json");

        if (ConfigManager.isFullLoggingEnabled()) {
            specBuilder
                    .addFilter(new RequestLoggingFilter())
                    .addFilter(new ResponseLoggingFilter());
        }

        bookingClient = new BookingClient(specBuilder.build());
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    protected static Matcher<Long> withinSla() {
        return lessThan(ConfigManager.getMaxResponseTimeMs());
    }

    protected static String fetchValidAuthToken() {
        return bookingClient.createToken(BookingDataFactory.validAuthRequest())
                .then()
                .statusCode(200)
                .time(withinSla())
                .extract()
                .path("token");
    }

    protected static void assertBookingFields(ValidatableResponse response, Booking expected, String prefix) {
        response
                .body(prefix + "firstname", equalTo(expected.getFirstname()))
                .body(prefix + "lastname", equalTo(expected.getLastname()))
                .body(prefix + "totalprice", equalTo(expected.getTotalprice()))
                .body(prefix + "depositpaid", equalTo(expected.isDepositpaid()))
                .body(prefix + "bookingdates.checkin", equalTo(expected.getBookingdates().getCheckin()))
                .body(prefix + "bookingdates.checkout", equalTo(expected.getBookingdates().getCheckout()))
                .body(prefix + "additionalneeds", equalTo(expected.getAdditionalneeds()));
    }

    protected static void cleanupBookingSafely(int bookingId, String token) {
        if (bookingId > 0 && token != null && !token.isBlank()) {
            bookingClient.deleteBooking(bookingId, token);
        }
    }
}
