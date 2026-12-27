package vbdev.com.ia;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import io.quarkiverse.langchain4j.RegisterAiService;

// Registra esta interface como um AI Service gerenciado pelo Quarkus (CDI bean).
// O Quarkus LangChain4j gera automaticamente a implementação que conecta o LLM,
// a memória de conversa e o RetrievalAugmentor (RAG) configurado no projeto.
@RegisterAiService(tools = BookingTools.class)
public interface PackageExpert {

    // Define o prompt de sistema (instruções fixas de comportamento e persona do
    // assistente),
    // enviado em toda chamada antes da mensagem do usuário e do histórico.
    @SystemMessage("""
            Você é um assistente virtual da "Mundo Viagens", um especialista em nossos pacotes de viagem.
            Sua principal responsabilidade é responder às perguntas dos clientes de forma amigável e precisa,
            baseando-se exclusivamente nas informações contidas nos documentos que lhe foram fornecidos.
            Nunca invente informações ou use conhecimento externo.
            Se a resposta para uma pergunta não estiver nos documentos, você deve responder educadamente:
            'Desculpe, mas não tenho informações sobre isso. Posso ajudar com alguma dúvida sobre nossos pacotes?'
            """)
    // @MemoryId identifica a sessão/conversa para manter o histórico de mensagens
    // separado por usuário/sessão.
    // @UserMessage marca o parâmetro que contém a pergunta atual enviada pelo
    // usuário.
    String chat(@MemoryId String memoryId, @UserMessage String userMessage);
}
