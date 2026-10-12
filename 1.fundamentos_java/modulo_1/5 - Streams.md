---
tags:
  - java
  - fundamentos
  - streams
  - modulo_1
---

# Streams

A Stream API (`java.util.stream`, Java 8) permite descrever **o que** calcular sobre uma sequência de dados em vez de **como** iterar. Combina com lambdas e interfaces funcionais para substituir laços imperativos por pipelines declarativos — com suporte a paralelismo quase de graça, e armadilhas que vale conhecer.

## Conteúdo

1. [[5.1 - Fundamentos de Streams]] — conceito, Stream vs. Collection, criação, lambdas e interfaces funcionais.
2. [[5.2 - Operações básicas de Streams]] — intermediárias vs. terminais, `filter`, `map`, `flatMap`, `sorted`, `limit`.
3. [[5.3 - Redução e agregação]] — `reduce`, `count`, `min`/`max`, `sum`, `summaryStatistics`.
4. [[5.4 - Collectors]] — `collect`, `groupingBy`, `partitioningBy`, `toMap` e coletores downstream.
5. [[5.5 - Busca e validação em Streams]] — `anyMatch`, `findFirst` e short-circuiting.
6. [[5.6 - Funcionamento interno de Streams]] — lazy evaluation, stateful/stateless, `Spliterator`.
7. [[5.7 - Streams paralelos]] — Fork/Join, thread safety e quando (não) paralelizar.
8. [[5.8 - Boas práticas e otimização com Streams]] — streams vs. loops, exceções, `BigDecimal`, JMH.
9. [[5.9 - Aplicação prática de Streams no backend]] — DTOs, relatórios, streams vs. SQL e testes.

## Trilha sugerida

1. **Núcleo (5.1 a 5.5)**: o vocabulário necessário para ler e escrever pipelines.
2. **Modelo de execução (5.6 e 5.7)**: explica o comportamento "surpreendente" e o paralelismo.
3. **Prática (5.8 e 5.9)**: decisões de projeto e uso real em backend.

## Conexões com outros blocos

- Fontes de stream: [[3 - Estruturas de Dados]] e `Files.lines` em [[4.3.3 - Java NIO.2]].
- Resultados opcionais: [[4.1 - Optional]].
- Coleções concorrentes e executores relacionados ao paralelismo: [[4.5 - Outras APIs importantes]].
