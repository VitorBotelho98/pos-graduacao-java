---
aliases:
  - Por que Java?
tags:
  - java
  - fundamentos
  - modulo_1
---

# Por que Java?

Depois de entender **o que** é Java (ver [[01 - O que é java?]]), a pergunta que importa para uma decisão de arquitetura ou de carreira é outra: **por que escolher Java hoje**, num mercado com Go, Kotlin, Rust, TypeScript e Python competindo pelo mesmo espaço?

A resposta não é nostalgia de "linguagem estabelecida" — é que Java resolveu, ao longo dos últimos ~10 anos, boa parte das críticas que a comunidade fazia a ela (verbosidade, lentidão de startup, cadência lenta de evolução).

## 1.1 A Modernização do Java

Até o Java 8 (2014), a crítica mais comum à linguagem era a **verbosidade**: escrever uma classe imutável simples exigia dezenas de linhas de getters, setters, `equals`, `hashCode` e `toString`. A partir da mudança de cadência de releases (ver 1.6, abaixo), o **Project Amber** passou a entregar, release a release, features focadas diretamente em reduzir boilerplate e aumentar a expressividade — sem abrir mão de tipagem estática nem de compatibilidade retroativa.

### Da verbosidade à concisão: exemplos lado a lado

**Inferência de tipo local (`var`) — Java 10, [JEP 286](https://openjdk.org/jeps/286)**

```java
// Antes (Java ≤ 9)
Map<String, List<Pedido>> pedidosPorCliente = new HashMap<String, List<Pedido>>();

// Depois (Java 10+)
var pedidosPorCliente = new HashMap<String, List<Pedido>>();
```

`var` infere o tipo em tempo de compilação a partir do lado direito — não é tipagem dinâmica, é açúcar sintático sobre tipagem estática. O tipo continua fixo; só a declaração fica mais enxuta.

**Classes de dados imutáveis (`record`) — Java 16, [JEP 395](https://openjdk.org/jeps/395)**

```java
// Antes: uma classe imutável "manual"
public final class Ponto {
    private final int x;
    private final int y;

    public Ponto(int x, int y) { this.x = x; this.y = y; }
    public int getX() { return x; }
    public int getY() { return y; }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Ponto p)) return false;
        return x == p.x && y == p.y;
    }

    @Override
    public int hashCode() { return Objects.hash(x, y); }

    @Override
    public String toString() { return "Ponto[x=" + x + ", y=" + y + "]"; }
}

// Depois (Java 16+): construtor, acessores, equals/hashCode/toString gerados
public record Ponto(int x, int y) {}
```

Ver detalhamento em [[2.3 - Encapsulamento|Encapsulamento]].

**`switch` statement → `switch` expression — Java 14, [JEP 361](https://openjdk.org/jeps/361)**

```java
// Antes: switch statement, sujeito a fall-through acidental
int dias;
switch (mes) {
    case 4: case 6: case 9: case 11:
        dias = 30;
        break;
    case 2:
        dias = 28;
        break;
    default:
        dias = 31;
}

// Depois: switch expression com arrow, sem fall-through, exaustivo
int dias = switch (mes) {
    case 4, 6, 9, 11 -> 30;
    case 2 -> 28;
    default -> 31;
};
```

**Pattern matching para `instanceof` e `switch` — Java 16 ([JEP 394](https://openjdk.org/jeps/394)) e Java 21 ([JEP 441](https://openjdk.org/jeps/441))**

Aprofundado em [[2.5 - Polimorfismo|Polimorfismo]], mas o ganho de concisão é o mesmo espírito: eliminar casts redundantes depois de uma checagem de tipo.

**Texto multilinha (text blocks) — Java 15, [JEP 378](https://openjdk.org/jeps/378)**

```java
// Antes
String json = "{\n" +
              "  \"nome\": \"Java\",\n" +
              "  \"ano\": 1995\n" +
              "}";

// Depois
String json = """
    {
      "nome": "Java",
      "ano": 1995
    }
    """;
```

Essas mudanças não são cosméticas: cada uma remove uma fonte conhecida de bugs (fall-through de `switch`, cast manual após `instanceof`, concatenação de strings para montar JSON/SQL) sem introduzir um paradigma novo — o time do Project Amber priorizou deliberadamente **evolução incremental e compatível**, ao custo de mover mais devagar do que linguagens sem o mesmo compromisso de não quebrar código legado (ver 1.5, abaixo).

## 1.2 Versatilidade: Um Único Core, Diversas Plataformas

O modelo bytecode + JVM (ver [[01 - O que é java?]]) foi desenhado para desacoplar **onde o código roda** de **onde o código foi compilado**. Esse desacoplamento é o que permite ao mesmo core da linguagem (sintaxe, especificação — [JLS](https://docs.oracle.com/javase/specs/jls/se21/html/index.html)) sustentar domínios de aplicação radicalmente diferentes:

- **Backend / aplicações corporativas** — APIs REST, microsserviços, sistemas financeiros, via Spring/Spring Boot, Quarkus, Micronaut, WildFly, Payara (ver 1.4, abaixo).
- **Big Data e infraestrutura distribuída** — Apache Kafka (streaming), Hadoop/Spark (processamento distribuído), Elasticsearch (busca), Cassandra (banco distribuído). Escolhem a JVM não por herança histórica, mas porque o GC e o JIT entregam previsibilidade operacional em cargas de longa duração — algo que interpretadores puros não oferecem no mesmo nível.
- **Android** — historicamente 100% Java (hoje convivendo com Kotlin, preferido pelo Google desde 2019). O Android Runtime (ART) não é a JVM padrão — compila AOT para código nativo no dispositivo em vez de bytecode interpretado/JIT-compilado — mas herda a mesma linguagem e boa parte da API `java.*`.
- **Aplicações desktop** — menos comum como escolha para projetos novos, mas ainda relevante via Swing/JavaFX. Prova de conceito prática: **IntelliJ IDEA e Eclipse são, elas mesmas, aplicações Java** rodando sobre uma JVM.
- **Sistemas embarcados e cartões inteligentes** — o nicho *original* da linguagem (projeto Green, 1991). Java Card ainda roda em SIM cards e cartões bancários com chip.
- **Cloud-native e binários nativos** — com o **GraalVM**, o mesmo código Java pode ser compilado **ahead-of-time (AOT)** para um binário nativo executável, sem JVM embarcada, com startup em milissegundos e footprint de memória reduzido — características historicamente associadas a Go ou Rust:

```bash
# Compilação AOT com GraalVM native-image
native-image -jar minha-aplicacao.jar

# Resultado: um executável nativo, sem necessidade de JVM instalada
./minha-aplicacao
```

Frameworks como Quarkus e Spring Boot 3 são desenhados desde o design para suportar esse modo de compilação. A versatilidade real não está em "rodar em qualquer SO" — está em o **mesmo modelo de linguagem e o mesmo ecossistema de bibliotecas** atenderem casos de uso com requisitos de performance e footprint completamente distintos, sem fork de linguagem.

## 1.3 Velocidade: Derrubando Mitos

O mito de "Java é lento" vem de duas fontes históricas legítimas, mas hoje datadas: o overhead de startup da JVM nos anos 90 e a percepção de que "interpretado" é sinônimo de lento. O modelo de execução atual é bem mais sofisticado:

1. **Interpretação inicial**: a JVM começa executando bytecode instrução por instrução, via interpretador — rápido para iniciar, mais lento em regime permanente.
2. **Tiered Compilation (C1 + C2)**: a HotSpot JVM monitora quais métodos são "quentes" (executados com muita frequência) e os compila progressivamente — primeiro com o compilador C1 (otimizações rápidas e leves), depois com o C2 (otimizações agressivas, para código que realmente compensa otimizar).
3. **Warmup**: esse processo tem custo — nos primeiros segundos/minutos de execução, uma aplicação Java roda mais devagar do que rodará em regime permanente. É o principal motivo pelo qual benchmarks "de guerrilha" (rodar uma vez e medir) sub-representam a performance real de Java.
4. **AOT como alternativa ao warmup**: com GraalVM native-image (ver 1.2, acima), o código é compilado antes da execução — elimina o warmup ao custo de abrir mão de parte das otimizações que só são possíveis observando o comportamento real em runtime (profile-guided optimization).
5. **Coletores de lixo modernos**: G1 (padrão desde Java 9), ZGC e Shenandoah (ambos com pausas sub-milissegundo, mesmo em heaps de centenas de GB) mudaram completamente o quadro de "GC pausa o mundo e trava a aplicação" que motivou boa parte da má fama antiga.
6. **Virtual Threads (Project Loom) — Java 21, [JEP 444](https://openjdk.org/jeps/444)**: para cargas I/O-bound (o caso mais comum em backend), threads virtuais permitem milhões de threads concorrentes com fração do custo de memória/contexto das threads de SO tradicionais, aumentando throughput sem reescrever o modelo de programação (código síncrono continua síncrono).

O ponto central: comparar Java com uma linguagem compilada nativamente (C/C++/Rust) num microbenchmark de startup é medir a coisa errada — em cargas de longa duração e alta concorrência, o JIT com profile-guided optimization frequentemente supera código AOT genérico, porque otimiza para o comportamento *real* observado, não para um caso médio hipotético.

## 1.4 Integração com Ecossistemas Modernos

Java não vive isolado do movimento cloud-native — pelo contrário, boa parte do ferramental que sustenta esse movimento é escrito em Java ou pensado para rodar bem sobre a JVM:

- **Frameworks cloud-native**: Spring Boot, Quarkus e Micronaut oferecem inicialização rápida, injeção de dependência e observabilidade nativa (métricas, health checks) prontas para Kubernetes.
- **Containers enxutos**: `jlink` (desde Java 9) permite gerar uma imagem de runtime customizada, contendo só os módulos da JVM que a aplicação realmente usa — reduzindo drasticamente o tamanho de imagens Docker comparado a embarcar um JRE completo.
- **Streaming e mensageria**: integração de primeira classe com Kafka, RabbitMQ, e programação reativa via Project Reactor / RxJava para back-pressure e processamento assíncrono.
- **Interoperabilidade com outras linguagens JVM**: Kotlin, Scala e Groovy compartilham o mesmo bytecode e podem chamar bibliotecas Java diretamente — um time pode migrar incrementalmente sem reescrever todo o ecossistema de dependências.
- **CI/CD e build**: Maven e Gradle têm suporte maduro em toda plataforma de CI (GitHub Actions, GitLab CI, Jenkins), com cache de dependências e builds reprodutíveis bem estabelecidos.

## 1.5 Força da Comunidade e do Mercado

Diferente de linguagens controladas por uma única empresa, a evolução do Java passa pelo **JCP (Java Community Process)** — JSRs e JEPs são discutidos e implementados com participação de múltiplos vendors, não só a Oracle:

- **Múltiplos vendors de JDK**: Oracle JDK, Eclipse Temurin/Adoptium, Amazon Corretto, Azul Zulu, Red Hat build of OpenJDK — todos implementam a mesma especificação ([JLS](https://docs.oracle.com/javase/specs/jls/se21/html/index.html) e [JVM Spec](https://docs.oracle.com/javase/specs/jvms/se21/html/index.html)), com diferenças de suporte, licenciamento e otimizações específicas (ex.: Azul Zulu com o coletor C4 de baixíssima latência).
- **Ecossistema open source maduro**: Apache Software Foundation, Spring, Eclipse Foundation — grande parte da infraestrutura crítica do mercado (bancos, seguradoras, bolsas de valores) roda sobre bibliotecas Java mantidas há décadas.
- **Mercado de trabalho**: Java permanece consistentemente entre as linguagens mais demandadas em vagas de backend corporativo, sustentado pelo volume de sistemas legados em produção que ainda recebem manutenção e evolução ativa.
- **Compatibilidade retroativa como ativo de mercado**: o compromisso histórico de nunca quebrar código antigo (ver [[01 - O que é java?]]) é, do ponto de vista de negócio, um fator de redução de risco — migrar entre versões LTS raramente exige reescrita, o que reduz o custo total de propriedade em comparação com ecossistemas mais voláteis.

## 1.6 Evolução Constante

Desde o Java 9 (2017), a Oracle adotou um **ciclo de release a cada 6 meses**, com versões **LTS (Long-Term Support)** a cada poucos ciclos (Java 8, 11, 17, 21, 25...). Isso trocou o modelo antigo — poucas releases grandes e imprevisíveis no tempo — por um modelo previsível, onde features chegam incrementalmente via **preview features** (podem mudar antes de finalizar) antes de serem confirmadas.

A evolução da linguagem hoje é conduzida por projetos de longo prazo dentro do OpenJDK, cada um endereçando uma limitação estrutural diferente:

1. **Project Amber** — sintaxe e produtividade (`var`, records, switch expressions, pattern matching, text blocks). Ver 1.1, acima.
2. **Project Loom** — concorrência leve. Entregou **Virtual Threads** como feature final em Java 21 ([JEP 444](https://openjdk.org/jeps/444)), resolvendo o custo de threads de SO sem introduzir um modelo de programação assíncrono (callbacks/futures) como Node.js ou async/await de outras linguagens.
3. **Project Panama** — interoperabilidade nativa. Entregou a **Foreign Function & Memory API** como feature final em Java 22 ([JEP 454](https://openjdk.org/jeps/454)), permitindo chamar código nativo (C) sem JNI, com melhor performance e segurança de memória.
4. **Project Valhalla** — ainda em desenvolvimento; introduz **value types** (classes que se comportam como primitivos em memória, sem overhead de referência/boxing), o que deve mudar significativamente a performance de estruturas de dados numéricas intensivas quando finalizado.

| Projeto | Problema que ataca | Marco mais recente |
|---|---|---|
| Amber | Verbosidade de sintaxe | Pattern matching for switch (JEP 441, Java 21) |
| Loom | Custo de concorrência com threads de SO | Virtual Threads (JEP 444, Java 21) |
| Panama | Interop nativa via JNI é lenta e insegura | Foreign Function & Memory API (JEP 454, Java 22) |
| Valhalla | Overhead de objetos/boxing em dados primitivos | Em desenvolvimento |

O ponto central: a linguagem não parou de evoluir depois do Java 8 — ela apenas passou a evoluir de forma **incremental, previsível e retrocompatível**, o que é uma escolha de design deliberada do JCP, não falta de inovação.

## Referências oficiais

- [Oracle — Java SE Documentation](https://docs.oracle.com/en/java/javase/)
- [OpenJDK — JEPs](https://openjdk.org/jeps/0)
- [OpenJDK — Project Amber](https://openjdk.org/projects/amber/)
- [OpenJDK — Project Loom](https://openjdk.org/projects/loom/)
- [OpenJDK — Project Panama](https://openjdk.org/projects/panama/)
- [OpenJDK — Project Valhalla](https://openjdk.org/projects/valhalla/)
- [GraalVM — Native Image](https://www.graalvm.org/latest/reference-manual/native-image/)
