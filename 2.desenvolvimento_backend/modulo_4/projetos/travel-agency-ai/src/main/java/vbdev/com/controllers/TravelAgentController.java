package vbdev.com.controllers;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import vbdev.com.ia.PackageExpert;
import vbdev.com.security.SecurityContext;

// Expõe os endpoints REST sob o caminho base /travel.
@Path("/travel")
public class TravelAgentController {

    // Injeta o novo AI Service (PackageExpert) com SystemMessage, memória de
    // conversa e RAG via PgVector,
    // substituindo o antigo TravelAgentAssistant que não possuía essas
    // configurações.
    @Inject
    private PackageExpert expert;

    // Endpoint POST /travel que recebe a pergunta em texto puro e devolve a
    // resposta do assistente.
    @POST
    @Consumes(MediaType.TEXT_PLAIN)
    @Produces(MediaType.TEXT_PLAIN)
    public String ask(String question, @HeaderParam("X-User-Name") String userName) {
        if (userName != null && !userName.isBlank()) {
            try {
                SecurityContext.setCurrentUser(userName);
                return expert.chat(userName, question);
            } finally {
                SecurityContext.clear();
            }
        } else {
            return "Usuário precisa estar autenticado!";
        }
    }

}
