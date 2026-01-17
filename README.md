# LatencyLab 🚀

O **LatencyLab** é um projeto experimental desenvolvido para demonstrar e validar técnicas de otimização de performance em APIs Java, especificamente utilizando Spring Boot e Spring Data JPA.

Este projeto foi inspirado no artigo ["I Reduced Our API Response Time from 3s to 80ms With One Java Change"](https://medium.com/lets-code-future/i-reduced-our-api-response-time-from-3s-to-80ms-with-one-java-change-0f7938e28bb7), que explora como uma mudança simples na forma de recuperar dados do banco de dados pode transformar drasticamente a experiência do usuário.

## 🎯 Objetivo

O objetivo principal deste laboratório é comparar dois cenários comuns no desenvolvimento de APIs:
1.  **Cenário Ineficiente:** Recuperação de entidades JPA completas (`SELECT *`), resultando em alto consumo de memória e latência de rede.
2.  **Cenário Otimizado:** Uso de **Projeções (Projections)** ou **DTOs** para buscar apenas os campos estritamente necessários, reduzindo o tempo de resposta de segundos para milissegundos.

## 🛠️ Tecnologias Utilizadas

| Tecnologia | Descrição |
| :--- | :--- |
| **Java 17+** | Linguagem base para o desenvolvimento. |
| **Spring Boot** | Framework para criação da API REST. |
| **Spring Data JPA** | Abstração para persistência de dados. |
| **H2 / PostgreSQL** | Banco de dados para testes de carga. |
| **Docker** | Para containerização e fácil replicação do ambiente. |

## 📈 Resultados Esperados

A aplicação expõe endpoints comparativos para que você possa realizar seus próprios benchmarks (usando ferramentas como JMeter ou k6):

> "A diferença entre 3000ms e 80ms não é apenas velocidade; é a diferença entre um sistema que escala e um que colapsa sob pressão."

## 🚀 Como Executar

1. Clone o repositório:
   ```bash
   git clone https://github.com/dlv/LatencyLab.git
   ```
2. Execute a aplicação:
   ```bash
   ./mvnw spring-boot:run
   ```
3. Acesse os endpoints de teste em `http://localhost:8080/api/benchmark`.

---
Desenvolvido para fins de estudo e disseminação de boas práticas em engenharia de software.
