package vbdev.com.services;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;
import vbdev.com.domain.Booking;
import vbdev.com.domain.enums.BookingStatus;

@ApplicationScoped
public class BookingService {

    private final Map<Long, Booking> bookings = new HashMap<>();

    public BookingService() {
        bookings.put(1L, new Booking(1L, "Maria Silva", "Tesouros do Egito",
                LocalDate.now().plusMonths(2), LocalDate.now().plusMonths(2).plusDays(9), BookingStatus.CONFIRMED));
        bookings.put(2L, new Booking(2L, "João Santos", "Aventura Amazônia",
                LocalDate.now().plusDays(20), LocalDate.now().plusDays(26), BookingStatus.CONFIRMED));
        bookings.put(3L, new Booking(3L, "Ana Oliveira", "Europa Clássica",
                LocalDate.now().plusMonths(3), LocalDate.now().plusMonths(3).plusDays(11), BookingStatus.PENDING));
        bookings.put(4L, new Booking(4L, "Carlos Pereira", "Caribe All-Inclusive",
                LocalDate.now().plusMonths(1).plusDays(10), LocalDate.now().plusMonths(1).plusDays(17),
                BookingStatus.CONFIRMED));
        bookings.put(5L, new Booking(5L, "Fernanda Costa", "Patagônia e Terra do Fogo",
                LocalDate.now().plusMonths(4), LocalDate.now().plusMonths(4).plusDays(8), BookingStatus.CANCELLED));
        bookings.put(6L, new Booking(6L, "Rafael Almeida", "Japão Cultural",
                LocalDate.now().plusMonths(5), LocalDate.now().plusMonths(5).plusDays(10), BookingStatus.CONFIRMED));
        bookings.put(7L, new Booking(7L, "Juliana Lima", "Encantos do Nordeste",
                LocalDate.now().plusDays(15), LocalDate.now().plusDays(20), BookingStatus.PENDING));
        bookings.put(8L, new Booking(8L, "Lucas Ferreira", "Tesouros do Egito",
                LocalDate.now().plusMonths(3).plusDays(5), LocalDate.now().plusMonths(3).plusDays(14),
                BookingStatus.CANCELLED));
        bookings.put(9L, new Booking(9L, "Beatriz Rocha", "Caribe All-Inclusive",
                LocalDate.now().plusMonths(2).plusDays(12), LocalDate.now().plusMonths(2).plusDays(19),
                BookingStatus.CONFIRMED));
        bookings.put(10L, new Booking(10L, "Pedro Souza", "Aventura Amazônia",
                LocalDate.now().plusMonths(1), LocalDate.now().plusMonths(1).plusDays(6), BookingStatus.PENDING));
    }

    public Optional<Booking> getBookingDetails(long bookingId) {
        return Optional.ofNullable(bookings.get(bookingId));
    }

    public Optional<Booking> cancelBooking(long bookingId, String customerLastName) {
        if (bookings.containsKey(bookingId)) {
            Booking booking = bookings.get(bookingId);
            if (booking.customerName().endsWith(customerLastName)) {
                Booking cancelledBooking = new Booking(bookingId, booking.customerName(),
                        booking.destination(), booking.startDate(), booking.endDate(), BookingStatus.CANCELLED);
                bookings.put(bookingId, cancelledBooking);
                return Optional.of(cancelledBooking);
            }
        }
        return Optional.empty();
    }

}
