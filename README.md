# Payments API - Loja de Celulares

API REST de pagamentos Pix para uma loja de celulares, feita para o desafio técnico de Desenvolvedor Back-end Júnior.

A API permite listar os celulares da loja, criar um pagamento Pix para um deles e acompanhar o status desse pagamento. A cobrança é criada no ambiente de testes (staging) do gateway **Juntos Se Faz**.

## Tecnologias

- Java 21
- Spring Boot 4.2 (Web MVC, Data JPA, Validation)
- PostgreSQL 17 (via Docker Compose)
- Flyway (migrations do banco)
- springdoc-openapi (Swagger UI)
- RestClient do Spring para chamar o gateway

## Arquitetura

O projeto é organizado por assunto, em camadas (controller → service → repository):

```
src/main/java/com/chrisbrandao/paymentsapi
├── celular/     entidade, repository, service, controller e DTO dos celulares
├── pagamento/   entidade, enums, repository, service, controller e DTOs dos pagamentos
├── gateway/     cliente HTTP da Juntos Se Faz e os DTOs de request/response
├── exception/   exceptions da aplicação e o tratamento global de erros
└── config/      configuração do Swagger
```

- Os controllers recebem e devolvem DTOs (records), não as entidades.
- As regras de negócio ficam nos services.
- A comunicação com o gateway fica isolada na classe `JuntosSeFazClient`.
- Os erros são tratados num lugar só (`GlobalExceptionHandler`) e sempre voltam no mesmo formato JSON.

## Como rodar

### Pré-requisitos

- Java 21
- Docker e Docker Compose
- Um token do sandbox da Juntos Se Faz

### 1. Configurar as variáveis de ambiente

Copie o arquivo de exemplo e coloque o seu token:

```bash
cp .env.example .env
```

No `.env`, preencha:

```
JUNTOS_SE_FAZ_TOKEN=seu_token_aqui
```

O `.env` não vai para o Git (está no `.gitignore`). As outras variáveis já têm valores padrão para rodar local:

| Variável | Padrão | Descrição |
|---|---|---|
| `JUNTOS_SE_FAZ_TOKEN` | (vazio) | Token Bearer do sandbox da Juntos Se Faz |
| `JUNTOS_SE_FAZ_BASE_URL` | `https://www.juntosefaz.com.br/gateway/api/v1` | URL base do gateway |
| `DB_URL` | `jdbc:postgresql://localhost:5432/payments` | URL do banco |
| `DB_USERNAME` | `postgres` | Usuário do banco |
| `DB_PASSWORD` | `postgres` | Senha do banco |

### 2. Subir o banco

```bash
docker compose up -d
```

Isso sobe um PostgreSQL 17 na porta 5432 com o banco `payments`.

### 3. Rodar a aplicação

Na raiz do projeto:

```bash
./mvnw spring-boot:run
```

No Windows: `mvnw.cmd spring-boot:run`

Ao iniciar, o Flyway cria as tabelas e cadastra 5 celulares de exemplo. A API sobe em `http://localhost:8080`.

## Swagger

Com a aplicação rodando, acesse:

**http://localhost:8080/swagger-ui.html**

Todos os endpoints podem ser testados por lá. O `POST /pagamentos` já vem com um JSON de exemplo preenchido.

## Endpoints

| Método | Rota | Descrição |
|---|---|---|
| GET | `/celulares` | Lista os celulares com preço e estoque |
| POST | `/pagamentos` | Cria um pagamento Pix |
| GET | `/pagamentos/{id}` | Busca um pagamento pelo id |
| POST | `/pagamentos/{id}/aprovar` | Aprova o pagamento no sandbox |
| POST | `/pagamentos/{id}/recusar` | Recusa o pagamento no sandbox |
| POST | `/pagamentos/{id}/expirar` | Expira o pagamento no sandbox |

### Exemplo de criação

```bash
curl -X POST http://localhost:8080/pagamentos \
  -H "Content-Type: application/json" \
  -d '{
    "celularId": "11111111-1111-1111-1111-111111111111",
    "quantidade": 1,
    "nomeCliente": "Cliente Teste",
    "emailCliente": "teste@email.com",
    "documentoCliente": "12345678909"
  }'
```

Resposta (201):

```json
{
  "id": "57f2cfde-935e-41d2-bdb0-7b298f22dc66",
  "celularId": "11111111-1111-1111-1111-111111111111",
  "quantidade": 1,
  "valor": 4999.00,
  "metodo": "PIX",
  "status": "PENDENTE",
  "nomeCliente": "Cliente Teste",
  "emailCliente": "teste@email.com",
  "idExterno": "payments_9613d6c7a2d24362",
  "codigoPix": "SIMULATED_PIX_NOT_PAYABLE_payments_9613d6c7a2d24362",
  "motivoFalha": null,
  "criadoEm": "2026-12-04T20:12:02.438493",
  "atualizadoEm": "2026-12-04T20:12:03.492522"
}
```

### Celulares de exemplo

Os celulares são criados pela migration `V3__inserir_celulares.sql` com ids fixos, para facilitar os testes:

| Id | Celular | Estoque |
|---|---|---|
| `11111111-1111-1111-1111-111111111111` | Samsung Galaxy S25 | 10 |
| `22222222-2222-2222-2222-222222222222` | Apple iPhone 17 | 5 |
| `33333333-3333-3333-3333-333333333333` | Motorola Moto G85 | 20 |
| `44444444-4444-4444-4444-444444444444` | Xiaomi Redmi Note 14 | 15 |
| `55555555-5555-5555-5555-555555555555` | Samsung Galaxy A56 | 0 (para testar falta de estoque) |

## Integração de pagamento

**Gateway escolhido: Juntos Se Faz** (ambiente staging).

- Base URL: `https://www.juntosefaz.com.br/gateway/api/v1`
- Autenticação: `Authorization: Bearer <token>`, com o token lido da variável `JUNTOS_SE_FAZ_TOKEN`
- Endpoints usados: `POST /payments`, `POST /payments/{id}/approve`, `POST /payments/{id}/decline` e `POST /payments/{id}/expire`

### Fluxo do pagamento

1. O cliente chama `POST /pagamentos` com o id do celular, a quantidade e os seus dados.
2. A API confere se o celular existe e se tem estoque.
3. O valor é calculado no servidor (preço x quantidade). O cliente nunca envia o valor.
4. O pagamento é salvo no banco como `PENDENTE`.
5. A API cria a cobrança Pix no gateway (`POST /payments`) e guarda o `id` e o `pix_code` que voltam (`idExterno` e `codigoPix`).
6. Se o gateway falhar (token inválido, fora do ar, timeout), o pagamento é salvo como `FALHOU` com o motivo em `motivoFalha`.
7. Depois, o resultado do Pix é simulado pelos endpoints `aprovar`, `recusar` ou `expirar`, que chamam a ação correspondente no gateway:
   - `aprovar` → `PAGO` e o estoque do celular é baixado
   - `recusar` → `FALHOU`
   - `expirar` → `EXPIRADO`

### Status

```
PENDENTE ──► PAGO
    ├──────► FALHOU
    └──────► EXPIRADO
```

Só um pagamento `PENDENTE` pode mudar de status. Tentar aprovar um pagamento que já está `PAGO`, por exemplo, retorna 409. Isso evita baixar o estoque duas vezes.

### Erros

Todos os erros voltam no mesmo formato:

```json
{
  "status": 404,
  "erro": "Não encontrado",
  "mensagem": "Pagamento não encontrado: 00000000-0000-0000-0000-000000000000",
  "detalhes": [],
  "timestamp": "2026-12-04T20:21:57.819798"
}
```

| Status | Quando |
|---|---|
| 400 | Campos inválidos, id inválido na URL ou JSON mal formatado |
| 404 | Celular ou pagamento não encontrado |
| 409 | Pagamento não está mais `PENDENTE` |
| 422 | Estoque insuficiente |
| 502 | Erro na comunicação com o gateway |

## Decisões e limitações

- **UUID como id**: os ids não são sequenciais, então não dá para adivinhar o id de outro pagamento.
- **`BigDecimal` para valores**: evita erro de arredondamento com dinheiro.
- **CPF não volta na resposta**: o documento do cliente é salvo, mas não é exposto pela API.
- **Estoque baixado só no `PAGO`**: na criação a API só confere se há estoque. Como consequência, dois pagamentos pendentes podem disputar a última unidade; o segundo a ser aprovado recebe 422.
- **Sem webhook**: no sandbox da Juntos Se Faz os webhooks são só um recurso simulado e não chamam a API de volta. Por isso o resultado do Pix é simulado pelos endpoints `aprovar`, `recusar` e `expirar`.
- **Sandbox sem persistência**: o gateway de teste não guarda dados, então o banco da aplicação é a fonte da verdade do status.
- **Ainda não feito**: autenticação na API, testes automatizados e deploy.

## Uso de inteligência artificial

Usei o **Claude (Anthropic)** como apoio durante o desenvolvimento:

- **Planejamento e modelagem**: discutir as entidades, os status do pagamento e onde baixar o estoque.
- **Gateway**: comparar as duas opções do desafio, entender a documentação da Juntos Se Faz e montar o cliente HTTP.
- **Código**: estruturei e montei o projeto passo a passo, pedindo à IA sugestões de código e melhorias para cada fluxo (celulares, pagamentos, integração com o gateway e tratamento de erros). Testei e validei cada parte no Swagger e no Postman antes de commitar, entendendo e debatendo as sugestões de melhorias.
- **Revisão**: revisar o código antes dos commits e escrever este README.

**Como validei**: rodei a aplicação localmente e testei todos os endpoints pelo Swagger e pelo Postman, incluindo os cenários de erro (dados inválidos, id inexistente, sem estoque, aprovar duas vezes) e o fluxo completo criar → aprovar → estoque baixado. Também conferi que o token não aparece em nenhum commit.

Entendo o código entregue e consigo explicar as decisões técnicas.

## Autor

Christophe Brandão — [GitHub](https://github.com/ChrisBrandao) · [LinkedIn](https://www.linkedin.com/in/christophe-brandao/)
