package com.testengineering.testdata;

import com.testengineering.config.ConfigManager;
import com.testengineering.models.AuthRequest;
import com.testengineering.models.Booking;
import com.testengineering.models.BookingDates;

import java.util.HashMap;
import java.util.Map;

/**
 * Factory for deterministic, reusable test payloads.
 */
public final class BookingDataFactory {

    private BookingDataFactory() {
    }

    public static AuthRequest validAuthRequest() {
        return new AuthRequest(ConfigManager.getAuthUsername(), ConfigManager.getAuthPassword());
    }

    public static AuthRequest invalidAuthRequest() {
        return new AuthRequest("invalidUser", "wrongPassword");
    }

    public static Booking defaultBooking() {
        return new Booking(
                "Ahmet",
                "Yilmaz",
                1250,
                true,
                new BookingDates("2026-06-10", "2026-06-15"),
                "Breakfast"
        );
    }

    public static Booking updatedBooking() {
        return new Booking(
                "Ahmet",
                "Kaya",
                1750,
                false,
                new BookingDates("2026-07-01", "2026-07-06"),
                "Airport Shuttle & Dinner"
        );
    }

    public static Map<String, Object> partialUpdatePayload() {
        Map<String, Object> payload = new HashMap<>();
        payload.put("totalprice", 1990);
        payload.put("additionalneeds", "Late Checkout");
        return payload;
    }
}
