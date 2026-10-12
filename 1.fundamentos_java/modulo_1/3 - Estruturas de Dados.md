---
tags:
  - java
  - fundamentos
  - colecoes
  - estruturas-de-dados
  - modulo_1
---

# Estruturas de Dados

O Java Collections Framework (`java.util`) fornece interfaces e implementações prontas para as estruturas de dados mais comuns. O ponto de design central é **programar para a interface** (`List`, `Set`, `Map`...) e escolher a implementação conforme o padrão de acesso — aplicação direta de [[2.2 - Abstração]] e [[2.5 - Polimorfismo]].

## Conteúdo

1. [[3.1 - Introdução às Coleções em Java]] — hierarquia geral e critérios de escolha.
2. [[3.2 - Interface List e suas implementações]] — sequências ordenadas com duplicados (`ArrayList`, `LinkedList`).
3. [[3.3 - Interface Set e suas implementações]] — conjuntos sem duplicados (`HashSet`, `LinkedHashSet`, `TreeSet`).
4. [[3.4 - Interface Map e suas implementações]] — associação chave → valor (`HashMap`, `LinkedHashMap`, `TreeMap`).
5. [[3.5 - Interface Queue e suas implementações]] — filas FIFO e por prioridade.
6. [[3.6 - Interface Deque e suas implementações]] — filas de duas pontas e pilhas.

## Escolha rápida

| Preciso de... | Use |
|---|---|
| Lista com acesso por índice | `ArrayList` |
| Sem duplicados | `HashSet` (ou `TreeSet` se precisar de ordem) |
| Buscar por chave | `HashMap` |
| Processar em ordem de chegada | `ArrayDeque` / `Queue` |
| Processar por prioridade | `PriorityQueue` |

## Conexões com outros blocos

- Coleções concorrentes (`BlockingQueue`, `ConcurrentHashMap`) em [[4.5 - Outras APIs importantes]].
- Processamento declarativo de coleções com [[5 - Streams]].
