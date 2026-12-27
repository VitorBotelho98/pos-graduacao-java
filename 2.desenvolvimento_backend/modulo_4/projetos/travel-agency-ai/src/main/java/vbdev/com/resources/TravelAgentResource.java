package vbdev.com.resources;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import vbdev.com.ia.PackageExpert;

// Expõe os endpoints REST sob o caminho base /travel.
@Path("/travel")
public class TravelAgentResource {

    // Injeta o novo AI Service (PackageExpert) com SystemMessage, memória de conversa e RAG via PgVector,
    // substituindo o antigo TravelAgentAssistant que não possuía essas configurações.
    @Inject
    private PackageExpert expert;

    // Endpoint POST /travel que recebe a pergunta em texto puro e devolve a resposta do assistente.
    @POST
    @Consumes(MediaType.TEXT_PLAIN)
    @Produces(MediaType.TEXT_PLAIN)
    public String ask(String question) {
        // Passa um memoryId fixo ("session-1") para manter o contexto da conversa entre requisições,
        // junto com a pergunta enviada no corpo da requisição HTTP.
        return expert.chat("session-1", question);
    }

}
