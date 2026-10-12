---
tags:
  - java
  - fundamentos
  - orientacao-a-objetos
  - modulo_1
---

# Princípios de Orientação a Objetos

Orientação a objetos é o modelo central da linguagem Java: o programa é organizado em objetos que combinam estado e comportamento, e a complexidade é gerida controlando **quem pode alterar o quê**. Este bloco cobre os quatro pilares que sustentam esse modelo e como eles se reforçam mutuamente.

## Conteúdo

1. [[2.1 - Introdução à Orientação a Objetos]] — o paradigma, por que existe e como Java o implementa.
2. [[2.2 - Abstração]] — expor o *o quê*, esconder o *como* (`interface`, `abstract`, métodos `default`).
3. [[2.3 - Encapsulamento]] — modificadores de acesso, invariantes e `record`.
4. [[2.4 - Herança]] — `extends`, ausência de herança múltipla de classes e `sealed`.
5. [[2.5 - Polimorfismo]] — sobrecarga, sobrescrita, dynamic dispatch e pattern matching.
6. [[2.6 - Integração dos Quatro Pilares]] — um exemplo único combinando todos.

## Como estudar

A ordem acima é a ordem de dependência conceitual: abstração define contratos, encapsulamento os protege, herança os especializa e polimorfismo os consome. O exemplo de integração (2.6) é o melhor ponto de revisão.

## Conexões com outros blocos

- Recursos de linguagem citados aqui (`record`, `sealed`, pattern matching) aparecem como parte da modernização do Java em [[1 - Por que Java?]].
- As classes concretas de coleções ([[3 - Estruturas de Dados]]) são aplicações diretas de interface + implementação.
