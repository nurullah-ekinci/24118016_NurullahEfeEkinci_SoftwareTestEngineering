package com.testengineering.tests;

import com.testengineering.base.BaseApiTest;
import com.testengineering.models.Booking;
import com.testengineering.models.BookingResponse;
import com.testengineering.testdata.BookingDataFactory;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("regression")
@DisplayName("POST / PUT / PATCH / DELETE Booking Lifecycle Regression Tests")
class BookingLifecycleRegressionTest extends BaseApiTest {

    @Test
    @Tag("smoke")
    @DisplayName("POST /booking - Creates booking with JSON request body and verifies all fields within SLA")
    void shouldCreateBookingWithJsonRequestBody() {
        Booking requestPayload = BookingDataFactory.defaultBooking();
        String token = fetchValidAuthToken();
        int createdBookingId = 0;

        try {
            ValidatableResponse response = bookingClient.createBooking(requestPayload)
                    .then()
                    .statusCode(200)
                    .body("bookingid", greaterThan(0))
                    .time(withinSla());

            assertBookingFields(response, requestPayload, "booking.");

            BookingResponse created = response.extract().as(BookingResponse.class);
            assertTrue(created.getBookingid() > 0);
            assertNotNull(created.getBooking());
            assertEquals(requestPayload.getFirstname(), created.getBooking().getFirstname());
            createdBookingId = created.getBookingid();
        } finally {
            cleanupBookingSafely(createdBookingId, token);
        }
    }

    @Test
    @DisplayName("E2E CRUD - POST -> GET -> PUT -> PATCH -> DELETE -> GET(404) regression flow within SLA")
    void shouldCompleteFullBookingCrudLifecycle() {
        String token = fetchValidAuthToken();
        Booking initialBooking = BookingDataFactory.defaultBooking();
        Booking updatedBooking = BookingDataFactory.updatedBooking();
        Map<String, Object> partialFields = BookingDataFactory.partialUpdatePayload();
        int bookingId = 0;

        try {
            // 1. CREATE (POST)
            ValidatableResponse createResponse = bookingClient.createBooking(initialBooking)
                    .then()
                    .statusCode(200)
                    .body("bookingid", greaterThan(0))
                    .time(withinSla());
            assertBookingFields(createResponse, initialBooking, "booking.");
            bookingId = createResponse.extract().path("bookingid");

            // 2. READ (GET)
            ValidatableResponse getResponse = bookingClient.getBookingById(bookingId)
                    .then()
                    .statusCode(200)
                    .time(withinSla());
            assertBookingFields(getResponse, initialBooking, "");

            // 3. FULL UPDATE (PUT)
            ValidatableResponse putResponse = bookingClient.updateBooking(bookingId, updatedBooking, token)
                    .then()
                    .statusCode(200)
                    .time(withinSla());
            assertBookingFields(putResponse, updatedBooking, "");

            // 4. PARTIAL UPDATE (PATCH)
            bookingClient.partialUpdateBooking(bookingId, partialFields, token)
                    .then()
                    .statusCode(200)
                    .body("totalprice", equalTo(1990))
                    .body("additionalneeds", equalTo("Late Checkout"))
                    .body("firstname", equalTo(updatedBooking.getFirstname()))
                    .time(withinSla());

            // 5. DELETE
            bookingClient.deleteBooking(bookingId, token)
                    .then()
                    .statusCode(201)
                    .body(equalTo("Created"))
                    .time(withinSla());

            // 6. VERIFY DELETION (GET -> 404)
            bookingClient.getBookingById(bookingId)
                    .then()
                    .statusCode(404)
                    .body(equalTo("Not Found"))
                    .time(withinSla());

            bookingId = 0;
        } finally {
            cleanupBookingSafely(bookingId, token);
        }
    }

    @Test
    @DisplayName("PUT /booking/{id} - Rejects update without authentication token (403 Forbidden) within SLA")
    void shouldRejectUnauthorizedBookingUpdate() {
        Booking initialBooking = BookingDataFactory.defaultBooking();
        Booking updatedBooking = BookingDataFactory.updatedBooking();
        String token = fetchValidAuthToken();
        int createdBookingId = 0;

        try {
            createdBookingId = bookingClient.createBooking(initialBooking)
                    .then()
                    .statusCode(200)
                    .time(withinSla())
                    .extract()
                    .path("bookingid");

            bookingClient.updateBookingWithoutAuth(createdBookingId, updatedBooking)
                    .then()
                    .statusCode(403)
                    .body(equalTo("Forbidden"))
                    .time(withinSla());
        } finally {
            cleanupBookingSafely(createdBookingId, token);
        }
    }
}
