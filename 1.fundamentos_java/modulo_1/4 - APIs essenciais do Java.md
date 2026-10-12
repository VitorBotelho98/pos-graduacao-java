---
tags:
  - java
  - fundamentos
  - apis
  - modulo_1
---

# APIs essenciais do Java

Bloco com as APIs da biblioteca padrão que aparecem em praticamente todo projeto Java: tratamento explícito de ausência de valor, datas e horas, entrada e saída de dados, comunicação HTTP e utilitários transversais. O fio condutor é a **evolução**: em quase todos os casos há uma API legada e uma moderna que a substituiu, e as notas mostram as duas lado a lado.

## Conteúdo

1. [[4.1 - Optional]] — `Optional<T>` como tipo de retorno que explicita ausência.
2. [[4.2 - Date and Time API]] — `java.time` no lugar de `Date`/`Calendar`.
3. **Entrada e saída (4.3)** — três gerações de API para arquivos e dados:
   1. [[4.3.1 - Java IO]] — streams (`java.io`), a API original.
   2. [[4.3.2 - Java NIO]] — buffers, canais e I/O não bloqueante (`java.nio`).
   3. [[4.3.3 - Java NIO.2]] — `Path` e `Files`, a API recomendada hoje para arquivos (`java.nio.file`).
4. [[4.4 - Cliente HTTP moderno]] — `java.net.http.HttpClient` no lugar de `HttpURLConnection`.
5. [[4.5 - Outras APIs importantes]] — concorrência, regex, reflection e internacionalização.

## Mapa de substituições

| Necessidade | Legado | Moderno | Desde |
|---|---|---|---|
| Ausência de valor | `null` | `Optional` | Java 8 |
| Datas | `Date`, `Calendar`, `SimpleDateFormat` | `java.time` | Java 8 |
| Arquivos | `java.io.File` | `Path` / `Files` | Java 7 |
| HTTP | `HttpURLConnection` | `HttpClient` | Java 11 |
| Threads | `new Thread()` | `ExecutorService`, `CompletableFuture` | Java 5 / 8 |

## Conexões com outros blocos

- `Optional` é a base de `findFirst()`/`min()`/`max()` em [[5 - Streams]].
- Coleções referenciadas em 4.5 estão em [[3 - Estruturas de Dados]].
- `HttpClient` e `Files` costumam ser usados com as dependências gerenciadas em [[6 - Gerenciadores de dependências e Build Java]].
