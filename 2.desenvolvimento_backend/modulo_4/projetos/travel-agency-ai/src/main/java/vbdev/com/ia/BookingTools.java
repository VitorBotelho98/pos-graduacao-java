package vbdev.com.ia;

import java.util.List;
import java.util.stream.Collectors;

import dev.langchain4j.agent.tool.Tool;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import vbdev.com.domain.Booking;
import vbdev.com.domain.enums.Category;
import vbdev.com.services.BookingService;

@ApplicationScoped
public class BookingTools {

    @Inject
    BookingService bookingService;

    @Tool("Obtém os detalhes de uma reserva com base em seu número de identificação (bookingId)")
    public String getBookingDetails(long bookingId) {
        return bookingService.getBookingDetails(bookingId)
                .map(Booking::toString)
                .orElse("Reserva com o ID: %d não encontrada!".formatted(bookingId));
    }

    @Tool("""
            Cancela uma reserva existente com base no seu ID (bookingId). O usuário só poderá cancelar a própria reserva.
            """)
    public String cancelBooking(long bookingId) {
        return bookingService.cancelBooking(bookingId)
                .map(b -> "Reserva " + b.id() + " cancelada com sucesso!")
                .orElse("Não foi possível cancelar a reserva. Verifique se o ID está correto e se você tem permissão.");
    }

    @Tool("Lista os pacotes de viagem disponíveis para uma determinada categoria (ex: ADVENTURE, CULTURAL, BEACH e etc).")
    public String listPackegesByCategory(Category category) {
        List<Booking> bookings = bookingService.findPacBookings(category);
        if (bookings.isEmpty()) {
            return "Nenhuma reserva encontrada para a categoria: %s".formatted(category);
        }
        return bookings.stream()
                .map(Booking::toString)
                .collect(Collectors.joining(", "));
    }

}
