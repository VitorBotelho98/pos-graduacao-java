package vbdev.com.domain;

import java.time.LocalDate;

import vbdev.com.domain.enums.BookingStatus;

public record Booking(
        Long id,
        String customerName,
        String destination,
        LocalDate startDate,
        LocalDate endDate,
        BookingStatus status) {
}
