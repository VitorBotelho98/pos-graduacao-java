---
tags:
  - java
  - fundamentos
  - build
  - maven
  - gradle
  - modulo_1
---

# Gerenciadores de dependências e Build Java

Aplicações Java reais dependem de dezenas de bibliotecas e precisam de um processo repetível para compilar, testar, empacotar e publicar. Este bloco cobre as duas ferramentas dominantes — **Maven** e **Gradle** — do ciclo de build básico à automação em CI/CD, qualidade, segurança e entrega em contêineres.

## Conteúdo

1. [[6.1 - Fundamentos de Build]] — ciclo de vida, dependências vs. build, coordenadas.
2. [[6.2 - Maven]] — `pom.xml`, escopos, ciclo de vida, plugins, profiles, multi-module e BOMs.
3. [[6.3 - Gradle]] — DSL Groovy/Kotlin, configurações, tasks, multi-project e version catalogs.
4. [[6.4 - Gerenciamento avançado de dependências]] — conflitos, exclusões, repositórios e análise da árvore.
5. [[6.5 - Build e automação]] — incremental, cache, wrapper, reprodutibilidade e CI/CD.
6. [[6.6 - Qualidade e segurança]] — testes, SonarQube, OWASP Dependency-Check e atualizações.
7. [[6.7 - Docker e publicação]] — JAR/WAR, imagens, repositórios de artefatos e versionamento.
8. [[6.8 - Maven vs Gradle e aplicação prática]] — comparação, Spring Boot com ambas e diagnóstico de falhas.

## Trilha sugerida

1. **Base**: 6.1, depois a ferramenta que o projeto usa (6.2 ou 6.3).
2. **Aprofundamento**: 6.4 resolve a maioria dos problemas reais com dependências.
3. **Operação**: 6.5 a 6.7 conectam o build ao pipeline de entrega.
4. **Decisão**: 6.8 consolida a comparação e o diagnóstico.

## Conexões com outros blocos

- Benchmarks de streams com JMH ([[5.8 - Boas práticas e otimização com Streams]]) dependem de configuração de build.
- Empacotamento e execução de aplicações relacionados à plataforma em [[01 - O que é java?]].
