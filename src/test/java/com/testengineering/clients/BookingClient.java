package com.testengineering.clients;

import com.testengineering.models.AuthRequest;
import com.testengineering.models.Booking;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * API client encapsulating all HTTP operations for Restful-Booker endpoints.
 * Keeps endpoint paths, headers, and serialization separate from test assertions.
 */
public class BookingClient {

    private static final String PING_ENDPOINT = "/ping";
    private static final String AUTH_ENDPOINT = "/auth";
    private static final String BOOKING_ENDPOINT = "/booking";
    private static final String BOOKING_BY_ID_ENDPOINT = "/booking/{id}";

    private final RequestSpecification requestSpec;

    public BookingClient(RequestSpecification requestSpec) {
        this.requestSpec = requestSpec;
    }

    public Response healthCheck() {
        return given()
                .spec(requestSpec)
                .when()
                .get(PING_ENDPOINT);
    }

    public Response createToken(AuthRequest authRequest) {
        return given()
                .spec(requestSpec)
                .body(authRequest)
                .when()
                .post(AUTH_ENDPOINT);
    }

    public Response getAllBookingIds() {
        return given()
                .spec(requestSpec)
                .when()
                .get(BOOKING_ENDPOINT);
    }

    public Response getBookingIdsByName(String firstname, String lastname) {
        return given()
                .spec(requestSpec)
                .queryParam("firstname", firstname)
                .queryParam("lastname", lastname)
                .when()
                .get(BOOKING_ENDPOINT);
    }

    public Response getBookingById(int bookingId) {
        return given()
                .spec(requestSpec)
                .pathParam("id", bookingId)
                .when()
                .get(BOOKING_BY_ID_ENDPOINT);
    }

    public Response createBooking(Booking booking) {
        return given()
                .spec(requestSpec)
                .body(booking)
                .when()
                .post(BOOKING_ENDPOINT);
    }

    public Response updateBooking(int bookingId, Booking booking, String token) {
        return given()
                .spec(requestSpec)
                .pathParam("id", bookingId)
                .header("Cookie", "token=" + token)
                .body(booking)
                .when()
                .put(BOOKING_BY_ID_ENDPOINT);
    }

    public Response updateBookingWithoutAuth(int bookingId, Booking booking) {
        return given()
                .spec(requestSpec)
                .pathParam("id", bookingId)
                .body(booking)
                .when()
                .put(BOOKING_BY_ID_ENDPOINT);
    }

    public Response partialUpdateBooking(int bookingId, Map<String, Object> fields, String token) {
        return given()
                .spec(requestSpec)
                .pathParam("id", bookingId)
                .header("Cookie", "token=" + token)
                .body(fields)
                .when()
                .patch(BOOKING_BY_ID_ENDPOINT);
    }

    public Response deleteBooking(int bookingId, String token) {
        return given()
                .spec(requestSpec)
                .pathParam("id", bookingId)
                .header("Cookie", "token=" + token)
                .when()
                .delete(BOOKING_BY_ID_ENDPOINT);
    }
}
