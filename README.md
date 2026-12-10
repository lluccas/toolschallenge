# Tools Challenge — API de Pagamentos

\<p align="center">   \*\*API REST para processamento e gerenciamento de transações de pagamento com cartão de crédito.\*\* \</p>

## Sobre o projeto

Este projeto consiste no desenvolvimento de uma API REST em Java para simular operações de pagamento com cartão de crédito, atendendo aos requisitos propostos no desafio técnico Java.

A solução permite realizar pagamentos, consultar transações e efetuar estornos, contemplando validações, regras de negócio, persistência de dados e tratamento centralizado de exceções.

O desenvolvimento foi orientado por princípios de orientação a objetos, separação de responsabilidades, baixo acoplamento e facilidade de manutenção e evolução.

Como decisão arquitetural, foi adotada a **Arquitetura Hexagonal (Ports and Adapters)**, permitindo isolar as regras de negócio dos detalhes de infraestrutura e das tecnologias externas.

## Funcionalidades

- [x] Criação de pagamentos.
- [x] Consulta de todas as transações.
- [x] Consulta de transação por identificador.
- [x] Estorno de pagamentos autorizados.
- [x] Geração de identificadores de autorização (NSU e código de autorização).
- [x] Validação dos dados recebidos pela API.
- [x] Validação das regras de negócio no domínio.
- [x] Impedimento de transações com identificadores duplicados.
- [x] Persistência utilizando Spring Data JPA.
- [x] Tratamento global e padronizado de exceções.
- [x] Testes unitários e de integração.

## Tecnologias e ferramentas

| Tecnologia        | Aplicação                              |
| ----------------- | -------------------------------------- |
| Java 17           | Linguagem principal                    |
| Spring Boot 4.2.0 | Framework para construção da aplicação |
| Spring Web MVC    | Desenvolvimento dos endpoints REST     |
| Spring Data JPA   | Abstração da camada de persistência    |
| Hibernate         | Mapeamento objeto-relacional (ORM)     |
| H2 Database       | Banco de dados em memória              |
| Bean Validation   | Validação dos dados de entrada         |
| Maven             | Gerenciamento de dependências e build  |
| JUnit 5           | Testes automatizados                   |
| Mockito           | Simulação de dependências nos testes   |
| MockMvc           | Testes dos endpoints HTTP              |

## Arquitetura e organização

O projeto utiliza **Arquitetura Hexagonal (Ports and Adapters)**, mantendo o domínio e as regras de negócio independentes dos mecanismos de entrada, persistência e integração.

A estrutura de pacotes foi organizada da seguinte maneira:

```text
br.com.toolschallenge
│
├── domain
│   ├── model
│   ├── enums
│   └── exception
│
├── application
│   ├── port
│   │   ├── in
│   │   └── out
│   └── service
│
├── adapters
│   ├── in
│   │   └── rest
│   │       ├── dto
│   │       └── controller
│   │
│   └── out
│       ├── legacy
│       └── persistence
│           └── jpa
│
└── infrastructure
    ├── config
    └── exception
```

### Responsabilidades das camadas

**Domain (Domínio)**

Contém os modelos, enums e regras de negócio da aplicação.

É responsável por garantir a integridade das transações, incluindo validações de valores, formas de pagamento e regras para realização de estornos.

**Application (Aplicação)**

Contém os casos de uso, as portas de entrada e saída e os serviços responsáveis pela orquestração das operações.

Define os contratos necessários para comunicação com os adaptadores, sem depender diretamente das tecnologias utilizadas na infraestrutura.

**Adapters (Adaptadores)**

Implementa os mecanismos de comunicação com o mundo externo.

- `in.rest`: disponibiliza os endpoints HTTP e realiza a conversão entre DTOs e objetos de domínio.
- `out.persistence.jpa`: implementa a persistência das transações utilizando Spring Data JPA.
- `out.legacy`: implementa a simulação de comunicação com um sistema legado de autorização de pagamentos.

**Infrastructure (Infraestrutura)**

Centraliza as configurações da aplicação e o tratamento global de exceções, incluindo a configuração das dependências entre os serviços e seus contratos.

### Fluxo de processamento

O fluxo de uma operação de pagamento segue a seguinte sequência:

```text
Cliente HTTP
    |
    v
PagamentoController
    |
    v
RealizarPagamentoUseCase
    |
    v
RealizarPagamentoService
    |
    +------> PaymentGatewayPort
    |              |
    |              v
    |       LegacyPaymentAdapter
    |              |
    |              v
    |       Autorização simulada
    |
    v
TransacaoRepositoryPort
    |
    v
TransacaoPersistenceAdapter
    |
    v
Spring Data JPA / Hibernate
    |
    v
Banco H2
```

Essa abordagem permite substituir ou evoluir os mecanismos de persistência e integração sem comprometer as regras centrais do domínio.

## Regras de negócio

### Transações

Cada transação possui um identificador único, utilizado para consultas e operações de estorno.

Não são permitidas transações com o mesmo identificador.

### Valores

- O valor da transação deve ser obrigatório.
- O valor deve ser maior que zero.
- O estabelecimento e a data/hora devem ser informados ou definidos durante a criação da transação.

### Formas de pagamento

A aplicação contempla três modalidades:

| Modalidade          | Regra                                 |
| ------------------- | ------------------------------------- |
| `AVISTA`            | Pagamento em uma parcela              |
| `PARCELADO LOJA`    | Parcelamento em duas ou mais parcelas |
| `PARCELADO EMISSOR` | Parcelamento em duas ou mais parcelas |

### Status das transações

| Status       | Descrição                                  |
| ------------ | ------------------------------------------ |
| `AUTORIZADO` | Pagamento autorizado pelo gateway simulado |
| `NEGADO`     | Pagamento não autorizado                   |
| `CANCELADO`  | Pagamento estornado                        |

O estorno é permitido somente para transações autorizadas.

Uma transação já cancelada não pode ser estornada novamente.

## Integração com sistema legado

Para representar um cenário de integração com sistemas corporativos, foi desenvolvido o adaptador `LegacyPaymentAdapter`.

Ele implementa a porta `PaymentGatewayPort` e simula a autorização de pagamentos, gerando:

- NSU (Número Sequencial Único).
- Código de autorização.
- Status da transação.

O adaptador representa conceitualmente a integração com um sistema legado, como uma aplicação baseada em Java EE e executada em um servidor de aplicações.

**Importante:** a implementação atual é uma simulação local. Não existe comunicação efetiva com bancos, adquirentes ou sistemas financeiros externos. O gateway simulado autoriza as transações recebidas.

## Persistência de dados

A persistência foi implementada utilizando:

- Spring Data JPA.
- Hibernate.
- Banco de dados H2 em memória.

A escolha do H2 permite executar e avaliar a aplicação sem a necessidade de instalar ou configurar um banco de dados externo.

As entidades são responsáveis pelo mapeamento objeto-relacional, enquanto o adaptador de persistência realiza a conversão entre as entidades JPA e os modelos do domínio.

A persistência é mantida durante a execução da aplicação. Como o banco é em memória, os dados são perdidos quando a aplicação é encerrada.

## API REST

**URL base:**

```text
http://localhost:8080/api/pagamentos
```

### Endpoints disponíveis

| Método | Endpoint                       | Descrição                     | Resposta de sucesso |
| ------ | ------------------------------ | ----------------------------- | ------------------- |
| POST   | `/api/pagamentos`              | Criar pagamento               | 201 Created         |
| GET    | `/api/pagamentos`              | Consultar todos os pagamentos | 200 OK              |
| GET    | `/api/pagamentos/{id}`         | Consultar pagamento por ID    | 200 OK              |
| POST   | `/api/pagamentos/{id}/estorno` | Estornar pagamento            | 200 OK              |

### 1. Criar pagamento

**Requisição**

```http
POST /api/pagamentos
Content-Type: application/json
```

```json
{
  "cartao": "**** **** **** 1234",
  "id": "TESTE-001",
  "valor": 150.00,
  "estabelecimento": "LOJA EXEMPLO",
  "tipo": "AVISTA",
  "parcelas": 1
}
```

**Resposta — 201 Created**

```json
{
  "cartao": "**** **** **** 1234",
  "id": "TESTE-001",
  "descricao": {
    "valor": 150.00,
    "dataHora": "2026-12-09T20:30:00",
    "estabelecimento": "LOJA EXEMPLO",
    "nsu": "A1B2C3D4E5F6",
    "codigoAutorizacao": "A1B2C3",
    "status": "AUTORIZADO"
  },
  "formaPagamento": {
    "tipo": "AVISTA",
    "parcelas": 1
  }
}
```

*Observação: os códigos de NSU e autorização são gerados dinamicamente. Os valores apresentados são ilustrativos.*

### 2. Consultar todos os pagamentos

**Requisição**

```http
GET /api/pagamentos
```

Retorna a lista de transações persistidas.

**Resposta — 200 OK**

```json
[
  {
    "cartao": "**** **** **** 1234",
    "id": "TESTE-001",
    "descricao": {
      "valor": 150.00,
      "dataHora": "2026-12-09T20:30:00",
      "estabelecimento": "LOJA EXEMPLO",
      "nsu": "A1B2C3D4E5F6",
      "codigoAutorizacao": "A1B2C3",
      "status": "AUTORIZADO"
    },
    "formaPagamento": {
      "tipo": "AVISTA",
      "parcelas": 1
    }
  }
]
```

### 3. Consultar pagamento por ID

**Requisição**

```http
GET /api/pagamentos/TESTE-001
```

Retorna os detalhes da transação correspondente ao identificador informado.

**Resposta — 200 OK**

Retorna o objeto da transação no mesmo formato apresentado na criação do pagamento.

### 4. Estornar pagamento

**Requisição**

```http
POST /api/pagamentos/TESTE-001/estorno
```

Realiza o cancelamento de uma transação previamente autorizada.

**Resposta — 200 OK**

Retorna os dados da transação atualizados com o status:

```json
{
  "cartao": "**** **** **** 1234",
  "id": "TESTE-001",
  "descricao": {
    "valor": 150.00,
    "dataHora": "2026-12-09T20:30:00",
    "estabelecimento": "LOJA EXEMPLO",
    "nsu": "A1B2C3D4E5F6",
    "codigoAutorizacao": "A1B2C3",
    "status": "CANCELADO"
  },
  "formaPagamento": {
    "tipo": "AVISTA",
    "parcelas": 1
  }
}
```

## Tratamento de erros e códigos HTTP

A aplicação utiliza um tratamento global de exceções por meio de `GlobalExceptionHandler`, centralizando a conversão de erros em respostas HTTP.

| Código HTTP               | Situação                                       |
| ------------------------- | ---------------------------------------------- |
| 200 OK                    | Consulta ou estorno realizado com sucesso      |
| 201 Created               | Pagamento criado                               |
| 400 Bad Request           | Dados inválidos ou requisição malformada       |
| 404 Not Found             | Transação não encontrada                       |
| 409 Conflict              | Conflito de negócio ou identificador duplicado |
| 500 Internal Server Error | Erro interno inesperado                        |

### Exemplo de resposta de erro

```json
{
  "timestamp": "2026-12-09T20:30:00",
  "status": 404,
  "error": "Not Found",
  "mensagem": "Transação não encontrada: TESTE-999"
}
```

As respostas de erro são padronizadas, evitando a exposição de detalhes internos da aplicação.

## Testes automatizados

A aplicação possui testes distribuídos entre as principais camadas, buscando validar tanto as regras de negócio quanto o comportamento dos componentes de integração.

### Cobertura dos testes

**Domínio**

- Criação e validação de transações.
- Validação das formas de pagamento.
- Autorização, negação e cancelamento.
- Regras de estorno.

**Aplicação**

- Execução do caso de uso de pagamento.
- Prevenção de identificadores duplicados.
- Consulta de transações.
- Tratamento de transações inexistentes.
- Regras de estorno.

**Adaptadores**

- Simulação da autorização de pagamentos.
- Persistência e recuperação de transações utilizando JPA.
- Testes dos endpoints REST.
- Validação de requisições e respostas HTTP.
- Cenários de sucesso e falha.

### Executar os testes

Na raiz do projeto, execute:

```bash
mvn clean test
```

O Maven compila o projeto e executa a suíte automatizada de testes.

## Como executar o projeto

### Pré-requisitos

- JDK 17.
- Maven.

### 1. Clonar o repositório

```bash
git clone <URL_DO_REPOSITORIO>
```

### 2. Acessar a pasta do projeto

```bash
cd toolschallenge
```

### 3. Executar os testes

```bash
mvn clean test
```

### 4. Iniciar a aplicação

```bash
mvn spring-boot:run
```

Após a inicialização, a API estará disponível em:

```text
http://localhost:8080
```

Não é necessária configuração de banco de dados externo.

## Decisões técnicas

Durante o desenvolvimento, foram adotadas algumas decisões para priorizar organização, clareza e facilidade de evolução:

- **Arquitetura Hexagonal:** isolamento das regras de negócio em relação aos mecanismos externos.
- **Injeção de dependências:** utilização de configuração centralizada para conectar serviços e portas.
- **DTOs:** separação entre os contratos HTTP e os modelos internos do domínio.
- **Encapsulamento:** proteção das alterações de estado das entidades de domínio por meio de métodos específicos.
- **Tratamento global de exceções:** padronização das respostas de erro.
- **Persistência desacoplada:** utilização de uma porta de repositório e um adaptador JPA.
- **Testes automatizados:** validação dos principais cenários de negócio e integração.

## Considerações finais

O projeto foi desenvolvido com foco na aplicação prática de conceitos utilizados no desenvolvimento de sistemas corporativos, contemplando organização arquitetural, regras de negócio, integração entre camadas, persistência e testes automatizados.

A solução também demonstra como uma aplicação pode manter seu domínio independente de tecnologias específicas, facilitando futuras evoluções, como a substituição do banco de dados, integração com um gateway real de pagamentos ou conexão com sistemas legados.

---

**Projeto desenvolvido para fins de avaliação técnica — Tools Java Challenge.**
