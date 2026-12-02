# UniBolos

Sistema de gerenciamento de encomendas para uma confeitaria, desenvolvido com Java e Spring Boot.

## Sobre o projeto

O UniBolos tem como objetivo centralizar e organizar o gerenciamento de encomendas de uma confeitaria, facilitando o acompanhamento dos pedidos, dos clientes, dos pagamentos e dos prazos de entrega.

A proposta é reduzir problemas causados pelo controle manual de informações, como divergências nos pedidos, atrasos na produção e dificuldade no acompanhamento dos pagamentos.

## Funcionalidades

- Cadastro e gerenciamento de clientes.
- Registro e acompanhamento de encomendas.
- Gerenciamento de funcionários.
- Registro e controle de pagamentos.
- Histórico de alterações de status das encomendas.

## Tecnologias utilizadas

- Java 21
- Spring Boot
- Spring Data JPA
- Spring Web
- PostgreSQL
- Flyway
- Maven

## Arquitetura

O UniBolos adotará uma **arquitetura monolítica em camadas, organizada por domínio (feature)**. A aplicação será executada como um único serviço Spring Boot, enquanto o código de cada área do negócio ficará agrupado por domínio, como clientes, encomendas, funcionários, pagamentos e histórico.

### Justificativa

Essa arquitetura atende ao fluxo integrado da confeitaria: uma encomenda depende de um cliente e de um funcionário e pode ter pagamentos e registros de histórico associados. Manter essas operações em uma única aplicação facilita a consistência dos dados e a comunicação entre as partes do sistema.

O escopo atual é relativamente direto, centrado no cadastro e acompanhamento dessas informações. Um monólito em camadas oferece separação clara de responsabilidades sem acrescentar o custo operacional de distribuir o sistema em vários serviços. A organização por domínio também ajuda uma equipe pequena, trabalhando em conjunto com Java e Spring Boot, a localizar e alterar o código de cada funcionalidade sem espalhar suas regras por todo o projeto.

### Organização do código

Cada domínio terá seus componentes agrupados em `internal/<dominio>`, separando as responsabilidades em pacotes:

```text
uniesp.unibolos
├── UnibolosApplication.java
└── internal
    ├── cliente
    │   ├── controller       # endpoints HTTP
    │   ├── service          # regras e casos de uso
    │   ├── repository       # acesso a dados com Spring Data JPA
    │   ├── dto              # dados de entrada e saída da API
    │   └── entity           # entidades e mapeamentos JPA
    ├── encomenda
    │   ├── controller
    │   ├── service
    │   ├── repository
    │   ├── dto
    │   └── entity
    ├── funcionario
    ├── pagamento
    └── historico
```

Os domínios menores podem começar apenas com os componentes de que precisam. As dependências seguem o fluxo da aplicação: controllers recebem requisições e chamam services; services aplicam as regras do negócio e usam repositories para persistir entities; DTOs definem os dados expostos pela API, evitando usar entidades JPA diretamente como contrato HTTP. Regras compartilhadas, como tratamento de erros, podem ficar em um pacote comum quando houver necessidade real.

O projeto já contém controllers, services, repositories, DTOs e entidades para os principais domínios, além de migrações de banco gerenciadas pelo Flyway.

## Modelo de dados

O diagrama abaixo representa a estrutura de entidades e seus relacionamentos no sistema.

![Diagrama de entidades do UniBolos](docs/diagrama_entidades.png)

## Como executar no Windows

Este fluxo considera que você vai baixar o projeto pelo GitHub e abri-lo no IntelliJ IDEA. O projeto já inclui o Maven Wrapper; não é necessário instalar o Maven separadamente.

Para testar a API pela interface, instale também o Insomnia.

### 1. Baixe o projeto pelo GitHub

Na página do repositório no GitHub, clique em **Code > Download ZIP**. Extraia o arquivo baixado. Também é possível clonar o repositório pela tela inicial do IntelliJ, em **Get from VCS**.

### 2. Abra a pasta correta no IntelliJ

No IntelliJ, escolha **File > Open** e selecione a pasta extraída que contém `pom.xml` e `mvnw.cmd` — normalmente `unibolos-main`, se você baixou o ZIP do GitHub. Se o IntelliJ perguntar, confirme que confia no projeto e aceite a importação do Maven.

Confira a configuração em **File > Project Structure > Project**: o SDK do projeto deve ser o JDK 21. Se o JDK já estiver configurado no IntelliJ, basta selecioná-lo para este projeto. Aguarde o Maven terminar de carregar as dependências; na primeira vez, é necessário acesso à internet.

### 3. Configure o arquivo `.env`

O `.env` não é baixado pelo GitHub porque contém configurações locais. No painel **Project** do IntelliJ, localize `.env.example`, copie-o e renomeie a cópia para `.env`. Se preferir, use o terminal integrado do IntelliJ, aberto na raiz do projeto:

```powershell
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
```

Abra `.env` no IntelliJ e confira os valores abaixo. Troque a senha de exemplo por uma senha local e salve o arquivo:

```dotenv
POSTGRES_DB=unibolos
POSTGRES_USER=unibolos
POSTGRES_PASSWORD=coloque_uma_senha_local
```

O mesmo arquivo é usado pelo Docker Compose e pela aplicação Spring Boot. Não compartilhe nem envie `.env` para o Git.

### 4. Inicie o PostgreSQL

Instale e abra o **Docker Desktop** com suporte a contêineres Linux. No terminal integrado do IntelliJ, confirme que a pasta atual é a raiz do projeto e execute:

```powershell
docker compose up -d postgres
docker compose ps
```

Espere o serviço `postgres` ficar com estado `healthy`. Se ele não iniciar, consulte os logs no mesmo terminal:

```powershell
docker compose logs postgres
```

O banco fica disponível somente na máquina local, na porta `5432`. Se essa porta já estiver ocupada, feche o outro serviço que a usa antes de continuar.

### 5. Inicie a aplicação

No painel **Project**, abra `src/main/java/uniesp/unibolos/UnibolosApplication.java` e clique no ícone verde ao lado do método `main` (ou use **Run 'UnibolosApplication'**). Se o IntelliJ pedir para criar uma configuração, confirme. Confira se o **Working directory** da configuração aponta para a raiz do projeto, onde está o `.env`.

Na primeira inicialização, o Flyway executa as migrações do banco. Quando o console do IntelliJ indicar que a aplicação iniciou, a API estará em `http://localhost:8080`.

### 6. Teste a API pelo Insomnia

No Insomnia, crie uma coleção chamada `UniBolos Local`. Para cada request abaixo, selecione o método indicado, informe a URL e, quando houver JSON, escolha **Body > JSON**. Use os IDs retornados nas etapas anteriores.

1. Confirme que a API responde: `GET http://localhost:8080/clientes`. Esperado: **200 OK** com uma página de clientes.

2. Cadastre um cliente: `POST http://localhost:8080/clientes`.

```json
{
  "nome": "Cliente Insomnia",
  "cpf": "529.982.247-25",
  "telefone": "85987654321",
  "email": "cliente.insomnia@example.com",
  "endereco": "Rua de Teste, 123, Fortaleza - CE"
}
```

Esperado: **201 Created**. O corpo não inclui o ID do cliente; faça `GET http://localhost:8080/clientes`, encontre o cliente pelo email e copie o campo `id`.

3. Cadastre um funcionário: `POST http://localhost:8080/funcionarios`.

```json
{
  "nome": "Funcionário Insomnia",
  "cargo": "Atendente",
  "email": "funcionario.insomnia@example.com",
  "telefone": "85987654322"
}
```

Esperado: **201 Created**. Copie `id_funcionario` da resposta.

4. Crie uma encomenda: `POST http://localhost:8080/encomendas`. Substitua os dois valores `1` pelos IDs obtidos nas etapas anteriores.

```json
{
  "id_cliente": 1,
  "id_funcionario": 1,
  "descricao": "Bolo de teste pelo Insomnia",
  "quantidade": 1,
  "valorTotal": 250.00,
  "dataEntrega": "2099-12-31",
  "observacoes": "Pedido criado durante o teste"
}
```

Esperado: **201 Created**, com status inicial `SOLICITADA`. Copie `id_encomenda` da resposta. Nas URLs abaixo, substitua `{id_encomenda}` pelo número, sem as chaves. Use-o para consultar `GET http://localhost:8080/encomendas/{id_encomenda}` e o histórico em `GET http://localhost:8080/encomendas/{id_encomenda}/historico`.

5. Registre um pagamento: `POST http://localhost:8080/pagamentos`.

```json
{
  "id_encomenda": 1,
  "valor": 100.00,
  "formaPagamento": "PIX"
}
```

Substitua o valor de `id_encomenda` pelo ID criado. Esperado: **201 Created**. Copie `id_pagamento` da resposta e consulte o resumo em `GET http://localhost:8080/pagamentos/encomendas/{id_encomenda}`; o pagamento deve aparecer como `PARCIAL`.

6. Teste uma transição de status: `PATCH http://localhost:8080/encomendas/{id_encomenda}/status`.

```json
{
  "id_funcionario": 1,
  "status": "ORCAMENTO_ENVIADO",
  "motivo": "Teste pelo Insomnia"
}
```

Substitua `id_funcionario` pelo ID do funcionário criado. Esperado: **200 OK**. As próximas transições permitidas são `CONFIRMADA`, `EM_PRODUCAO` e `ENTREGUE`, nessa ordem. Uma transição inválida deve retornar **422 Unprocessable Content**.

Para cobrir as outras operações, adicione também estes requests à coleção:

- `GET http://localhost:8080/encomendas?idCliente={id_cliente}` para filtrar encomendas; `GET http://localhost:8080/encomendas/atrasadas` para consultar atrasadas.
- `PUT http://localhost:8080/encomendas/{id_encomenda}` para editar. Envie um JSON com `id_funcionario`, `descricao`, `quantidade`, `valorTotal`, `dataEntrega`, `observacoes` e, opcionalmente, `motivo`. Use os IDs reais nos caminhos e corpos.
- `GET http://localhost:8080/pagamentos`, `GET http://localhost:8080/pagamentos/{id_pagamento}` e `GET http://localhost:8080/pagamentos/encomenda/{id_encomenda}` para consultar pagamentos.
- `PUT http://localhost:8080/pagamentos/{id_pagamento}` com `{"valor": 120.00, "formaPagamento": "DINHEIRO"}` para corrigir um pagamento. `PATCH http://localhost:8080/pagamentos/{id_pagamento}/estorno` para estorná-lo; consulte novamente o resumo da encomenda para conferir o saldo.
- Crie uma segunda encomenda e use `PATCH http://localhost:8080/encomendas/{id_encomenda}/cancelar` com `{"id_funcionario": 1, "motivo": "Cancelamento de teste"}`. Esperado: **200 OK** com status `CANCELADA`.

Para testar validações, tente cadastrar um cliente com `nome` vazio; esperado: **400 Bad Request**. Para testar duplicidade, repita um cadastro usando um email já existente; esperado: **409 Conflict**.

Os cadastros feitos durante os testes ficam no banco local. Use email, telefone e CPF diferentes se repetir o passo de cadastro. A aplicação oferece uma API REST; ela não inclui uma interface web.

### 7. Execute os testes automatizados (opcional)

Mantenha o PostgreSQL iniciado. No painel **Project**, clique com o botão direito em uma classe de teste em `src/test/java` e escolha **Run**. Para executar a suíte inteira, use o terminal integrado do IntelliJ, na raiz do projeto:

```powershell
.\mvnw.cmd test
```

O teste de carregamento da aplicação também conecta ao PostgreSQL local, então mantenha o banco ativo durante a execução.

### 8. Encerre os serviços

Para parar a aplicação, clique no botão vermelho **Stop** na janela **Run**. Para parar o PostgreSQL sem apagar os dados, execute no terminal integrado:

```powershell
docker compose down
```

O banco usa um volume persistente e os dados continuam disponíveis quando você iniciar o PostgreSQL novamente. Evite `docker compose down --volumes`: esse comando apaga o volume e os dados locais do banco.


## Status do projeto

Em desenvolvimento.
