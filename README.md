# LatencyLab 🚀

O **LatencyLab** é um projeto experimental desenvolvido para demonstrar e validar técnicas de otimização de performance em APIs Java, especificamente utilizando Spring Boot e Spring Data JPA.

Este projeto foi inspirado no artigo ["I Reduced Our API Response Time from 3s to 80ms With One Java Change"](https://medium.com/lets-code-future/i-reduced-our-api-response-time-from-3s-to-80ms-with-one-java-change-0f7938e28bb7), que explora como uma mudança simples na forma de recuperar dados do banco de dados pode transformar drasticamente a experiência do usuário.

## 🎯 Objetivo

O objetivo principal deste laboratório é comparar dois cenários comuns no desenvolvimento de APIs:

1. **Cenário Ineficiente:** Recuperação de entidades JPA completas (`SELECT *`), resultando em alto consumo de memória e latência de rede.
2. **Cenário Otimizado:** Uso de **Projeções (Projections)** para buscar apenas os campos estritamente necessários, reduzindo o tempo de resposta.

## 🛠️ Tecnologias Utilizadas

| Tecnologia | Descrição |
| :--- | :--- |
| **Java 21** | Linguagem base para o desenvolvimento. |
| **Spring Boot 4.0.1** | Framework para criação da API REST. |
| **Spring Data JPA** | Abstração para persistência de dados. |
| **H2** | Banco de dados em memória para o laboratório. |
| **Bean Validation** | Validação de parâmetros e payloads de entrada. |
| **springdoc OpenAPI 3.2.0** | Documentação interativa da API. |

## 🚀 Como Executar

Use o Maven do sistema (`mvn`). O wrapper `.mvnw` está apontando para um caminho local do Jenkins e não funciona fora desse ambiente.

```bash
mvn spring-boot:run
```

A aplicação inicia em `http://localhost:8081`. Para rodar os testes:

```bash
mvn test
```

### Docker

O `Dockerfile` usa multi-stage build com cache do Maven via BuildKit e runtime Distroless Java 21 executando como usuário non-root (`65532`):

```bash
docker buildx build --load -t latencylab:local .
docker run --rm -p 8081:8081 --memory=512m --cpus=1 latencylab:local
```

Ou com Docker Compose, usando somente o `Dockerfile`:

```bash
docker compose up --build
```

O `docker-compose.yml` sobe apenas o serviço `latencylab`, com filesystem somente leitura, `/tmp` em tmpfs, `cap_drop: ALL`, `no-new-privileges` e limites de 512 MB de memória e 1 CPU.

Para execução endurecida com filesystem somente leitura sem Compose:

```bash
docker run --rm --read-only \
  --tmpfs /tmp:rw,noexec,nosuid,size=64m \
  --cap-drop=ALL \
  --security-opt=no-new-privileges \
  -p 8081:8081 --memory=512m --cpus=1 \
  latencylab:local
```

A imagem não possui shell nem `curl`; use o healthcheck do orquestrador para validar a aplicação. A JVM é configurada com `MaxRAMPercentage=75` e `ExitOnOutOfMemoryError`.

## 📡 Contratos da API

Todos os endpoints são versionados em `/api/v1`. A documentação OpenAPI fica disponível em:

- `GET /v3/api-docs`
- `GET /v3/api-docs.yaml`
- `GET /swagger-ui.html`

### Benchmark de usuários

| Método | Endpoint | Descrição |
| :--- | :--- | :--- |
| `GET` | `/api/v1/benchmarks/users/full` | Carrega a entidade JPA completa antes de mapear para a resposta. |
| `GET` | `/api/v1/benchmarks/users/summary` | Usa projeção JPQL para buscar apenas `username` e `email`. |

Os endpoints de benchmark estão disponíveis apenas fora do profile `prod` (`@Profile("!prod")`). Eles são destinados a estudos locais e não possuem autenticação.

Parâmetros de paginação suportados pelos dois endpoints:

| Parâmetro | Padrão | Regras |
| :--- | :--- | :--- |
| `page` | `0` | Inteiro maior ou igual a zero. |
| `size` | `20` | Inteiro entre `1` e `100`. |

A ordenação é determinística por `id` crescente. A resposta paginada segue o formato:

```json
{
  "data": [
    {
      "username": "alice",
      "email": "alice@example.com"
    }
  ],
  "meta": {
    "page": 0,
    "size": 20,
    "total": 3,
    "totalPages": 1
  },
  "links": {
    "self": "/api/v1/benchmarks/users/full?page=0&size=20",
    "next": "/api/v1/benchmarks/users/full?page=1&size=20"
  }
}
```

`next` e `previous` são omitidos quando não existem.

### Cadastro de usuário

```http
POST /api/v1/users
Content-Type: application/json
```

Payload:

```json
{
  "username": "dave",
  "email": "dave@example.com",
  "bio": "Dave bio",
  "profilePictureUrl": "https://example.com/dave.png"
}
```

`username` e `email` são obrigatórios; `bio` e `profilePictureUrl` são opcionais. Retorna `201 Created` com o perfil criado e o header `Location` apontando para `/api/v1/users/{id}/profile`:

```json
{
  "id": 1,
  "username": "dave",
  "email": "dave@example.com",
  "bio": "Dave bio",
  "profilePictureUrl": "https://example.com/dave.png"
}
```

Payloads inválidos retornam `400 Bad Request` com `code` `validation_error` e os campos inválidos em `details`.

### Perfil de usuário

```http
GET /api/v1/users/{id}/profile
```

Retorna `200 OK` quando o usuário existe:

```json
{
  "id": 1,
  "username": "alice",
  "email": "alice@example.com",
  "bio": "Alice bio",
  "profilePictureUrl": "https://example.com/alice.png"
}
```

Retorna `404 Not Found` quando o usuário não existe.

### Erros

Erros seguem o padrão `application/problem+json` (RFC 9457), com propriedades estáveis `code` e `requestId`:

```json
{
  "title": "Usuário não encontrado",
  "status": 404,
  "detail": "Usuário 999 não encontrado.",
  "instance": "/api/v1/users/999/profile",
  "code": "user_not_found",
  "requestId": "4f2c1c8e-3d6b-4f0e-9f7a-2d0c3b8f9a11"
}
```

Erros de validação incluem `details` com `field`, `message` e `code`:

```json
{
  "title": "Erro de validação",
  "status": 400,
  "detail": "A validação da requisição falhou.",
  "instance": "/api/v1/benchmarks/users/full",
  "code": "validation_error",
  "requestId": "4f2c1c8e-3d6b-4f0e-9f7a-2d0c3b8f9a11",
  "details": [
    {
      "field": "size",
      "message": "deve ser menor ou igual a 100",
      "code": "Max"
    }
  ]
}
```

Códigos estáveis incluem `user_not_found`, `validation_error`, `invalid_parameter`, `not_found`, `method_not_allowed`, `unsupported_media_type` e `internal_error`. O header `X-Request-Id` é aceito ou gerado pela aplicação e retornado em todas as respostas.

> O banco H2 é criado em memória a cada inicialização e não possui dados de exemplo; os endpoints de listagem retornam uma coleção vazia até que usuários sejam cadastrados via `POST /api/v1/users`.

---

Desenvolvido para fins de estudo e disseminação de boas práticas em engenharia de software.
