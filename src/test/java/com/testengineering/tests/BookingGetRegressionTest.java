package com.testengineering.tests;

import com.testengineering.base.BaseApiTest;
import com.testengineering.models.Booking;
import com.testengineering.testdata.BookingDataFactory;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;

@Tag("regression")
@DisplayName("GET Booking Regression Tests")
class BookingGetRegressionTest extends BaseApiTest {

    @Test
    @Tag("smoke")
    @DisplayName("GET /booking - Returns non-empty booking ID list within SLA")
    void shouldReturnBookingIdList() {
        bookingClient.getAllBookingIds()
                .then()
                .statusCode(200)
                .body("$", not(empty()))
                .body("[0].bookingid", greaterThan(0))
                .time(withinSla());
    }

    @Test
    @DisplayName("GET /booking/{id} - Returns expected booking details for created record within SLA")
    void shouldReturnBookingDetailsById() {
        Booking expectedBooking = BookingDataFactory.defaultBooking();
        String token = fetchValidAuthToken();
        int createdBookingId = 0;

        try {
            createdBookingId = bookingClient.createBooking(expectedBooking)
                    .then()
                    .statusCode(200)
                    .time(withinSla())
                    .extract()
                    .path("bookingid");

            ValidatableResponse getResponse = bookingClient.getBookingById(createdBookingId)
                    .then()
                    .statusCode(200)
                    .time(withinSla());

            assertBookingFields(getResponse, expectedBooking, "");
        } finally {
            cleanupBookingSafely(createdBookingId, token);
        }
    }

    @Test
    @DisplayName("GET /booking?firstname&lastname - Filters booking IDs by guest name within SLA")
    void shouldFilterBookingsByGuestName() {
        Booking expectedBooking = BookingDataFactory.defaultBooking();
        String token = fetchValidAuthToken();
        int createdBookingId = 0;

        try {
            createdBookingId = bookingClient.createBooking(expectedBooking)
                    .then()
                    .statusCode(200)
                    .time(withinSla())
                    .extract()
                    .path("bookingid");

            bookingClient.getBookingIdsByName(expectedBooking.getFirstname(), expectedBooking.getLastname())
                    .then()
                    .statusCode(200)
                    .body("bookingid", hasItem(createdBookingId))
                    .time(withinSla());
        } finally {
            cleanupBookingSafely(createdBookingId, token);
        }
    }

    @Test
    @DisplayName("GET /booking/{id} - Non-existent booking ID returns 404 Not Found within SLA")
    void shouldReturnNotFoundForNonExistentBooking() {
        bookingClient.getBookingById(999_999_999)
                .then()
                .statusCode(404)
                .body(equalTo("Not Found"))
                .time(withinSla());
    }
}
