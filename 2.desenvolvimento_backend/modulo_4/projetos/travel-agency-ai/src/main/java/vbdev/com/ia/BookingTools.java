package vbdev.com.ia;

import dev.langchain4j.agent.tool.Tool;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import vbdev.com.domain.Booking;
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
            Cancela uma reserva existente.
            Para confirmar o cancelamento, é necessário fornecer o ID da reserva (bookingId)
            e o último nome do cliente (customerLastName) para confirmação do cancelamento.
            Retorna uma mensagem informando se o cancelamento foi realizado ou não.
            """)
    public String cancelBooking(long bookingId, String customerLastName) {
        return bookingService.cancelBooking(bookingId, customerLastName)
                .map(Booking::toString)
                .orElse("Reserva com o ID: %d e sobrenome: %s não encontrada!".formatted(bookingId, customerLastName));
    }

}
