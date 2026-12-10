# Connect Drive

Plataforma de intermediação digital entre **instrutores autônomos de direção** e **candidatos à CNH**.

O projeto nasce da flexibilização da obrigatoriedade das autoescolas no Brasil: instrutores devidamente licenciados passam a poder dar aulas de forma independente, mas não existe um canal confiável e especializado para que alunos os encontrem. Hoje a busca acontece por redes sociais e indicações informais, sem verificação profissional nem transparência de preço e qualificação. O Connect Drive propõe um ponto único para cadastro, busca, contato e avaliação.

Projeto desenvolvido por estudantes do **UniCEUB**.

## Sumário

- [Estado do projeto](#estado-do-projeto)
- [Equipe](#equipe)
- [Funcionalidades](#funcionalidades)
- [Requisitos](#requisitos)
- [Arquitetura](#arquitetura)
- [Diagrama de classes](#diagrama-de-classes)
- [Modelo de dados](#modelo-de-dados)
- [API REST](#api-rest)
- [Como executar](#como-executar)
- [Testes](#testes)
- [CI/CD](#cicd)
- [Estrutura do repositório](#estrutura-do-repositório)
- [Documentação adicional](#documentação-adicional)
- [Limitações conhecidas](#limitações-conhecidas)
- [Próximos passos](#próximos-passos)

## Estado do projeto

O projeto está em **desenvolvimento**. A fase de análise e modelagem (Documento de Visão, casos de uso, protótipo) está concluída, e a implementação cobre hoje o **cadastro e a consulta de alunos e instrutores** e o **login por CPF e senha** (`POST /auth/login` e tela de login em `/login`, com senha armazenada em hash BCrypt), com banco versionado por migrations e ambiente completo em Docker.

A proteção das demais rotas, a solicitação de contato, as avaliações e o chat ainda **não foram implementados**. A seção [Funcionalidades](#funcionalidades) mostra o status de cada caso de uso.

## Equipe

| Integrante |
|---|
| Daniel Alves Dias Fernandes |
| João Guilherme Souza |
| Miguel Ferreira |
| Gabriel Foletto Lorenzi |

## Funcionalidades

O escopo funcional foi definido em nove casos de uso, organizados em três módulos.

Legenda: ✅ implementado · 🟡 parcial · ⬜ não implementado

### Módulo Aluno

| Caso de uso | Descrição | Status |
|---|---|---|
| UC01 | Gerenciar o próprio perfil (cadastrar, consultar, alterar, excluir) | 🟡 Cadastro, consulta e exclusão existem. Alteração não. |
| UC02 | Buscar instrutores por filtros (nome, cidade, carro, categoria, sexo) | 🟡 A API expõe busca por CNH, sexo e nota. Os demais filtros existem só no repositório. |
| UC03 | Solicitar contato com instrutor (pendentes, aceitas, rejeitadas) | ⬜ |
| UC04 | Avaliar instrutor com nota de 1 a 5 (inserir, alterar, excluir, consultar) | ⬜ |

### Módulo Instrutor

| Caso de uso | Descrição | Status |
|---|---|---|
| UC05 | Gerenciar o perfil profissional (cadastrar, consultar, alterar, excluir) | 🟡 Cadastro e consulta existem. Falta upload de documentos, validação e alteração. |
| UC06 | Gerenciar solicitações recebidas (aprovar, rejeitar, consultar) | ⬜ |
| UC07 | Gerenciar a base de alunos vinculados | ⬜ |

### Módulo Geral

| Caso de uso | Descrição | Status |
|---|---|---|
| UC08 | Login por CPF e senha | 🟡 API (`POST /auth/login`) e tela de login (`/login`) prontas. Falta proteger as demais rotas. |
| UC09 | Chat entre aluno e instrutor, liberado só após a solicitação ser aprovada | ⬜ |

### Fora do escopo (decisão do projeto)

- Pagamento nativo: o acerto financeiro é feito diretamente entre aluno e instrutor.
- Funcionamento offline.
- Envio de vídeo e negociação de valores pelo chat.
- Versão mobile: a primeira versão é voltada para desktop.

## Requisitos

### Requisitos funcionais

Os requisitos funcionais correspondem aos casos de uso da seção anterior. As regras de negócio principais são:

- **RF01.** O aluno e o instrutor se cadastram informando nome, CPF, data de nascimento, sexo, e-mail, senha, telefone, cidade e UF.
- **RF02.** O sistema gera a matrícula do aluno automaticamente (11 caracteres hexadecimais).
- **RF03.** O instrutor informa número da CNH, categoria, carro, placa, preço por hora, anos de experiência e, opcionalmente, uma bio.
- **RF04.** O instrutor é cadastrado com status de verificação `PENDENTE` e nota média `0`. O perfil só deve ser ativado após a validação documental junto ao DETRAN.
- **RF05.** CPF, e-mail, matrícula e número da CNH são únicos.
- **RF06.** O aluno busca instrutores por nome, cidade, carro, categoria e sexo.
- **RF07.** O chat só é habilitado quando o instrutor aprova a solicitação de contato.
- **RF08.** As avaliações usam a escala de 1 a 5 estrelas.
- **RF09.** O usuário se autentica por CPF e senha. A senha é armazenada com hash BCrypt e nunca é devolvida pela API.

### Requisitos não funcionais

| Requisito | Meta definida | Situação |
|---|---|---|
| Arquitetura em camadas (MVC) | Separação entre apresentação, lógica de negócio e dados | ✅ Controller, Service, Repository, mais o frontend Angular |
| Banco de dados | Relacional, com integridade referencial | ✅ PostgreSQL com migrations Flyway |
| Latência de busca | Menor que 300 ms | Não medida |
| Latência de cadastro e edição | Menor que 1 s sob carga | Não medida |
| Disponibilidade | 99,5% em horário comercial, com backup diário | Não aplicável ainda |
| Cobertura de testes unitários | 70% | Não medida |
| Acessibilidade | WCAG 2.1 AA | Não avaliada |
| Armazenamento seguro de senha | Criptografia da senha | ✅ Hash BCrypt (`spring-security-crypto`). A migration `V3` converteu as senhas já existentes. |
| Autenticação | OAuth2 | 🟡 Login por CPF e senha, sem sessão nem token. OAuth2 não foi implementado. |
| Trilha de auditoria | Logs de auditoria imutáveis | ⬜ |
| LGPD | Retificação, eliminação e controle de acesso a dados pessoais | 🟡 Existe exclusão de usuário. O restante depende de autenticação. |

## Arquitetura

O backend segue a arquitetura em camadas do Spring, e o frontend é uma SPA Angular servida pelo próprio Spring Boot.

```mermaid
flowchart LR
    U[Navegador] -->|HTTP| F[Frontend Angular 17]
    F -->|REST /aluno /instrutor /usuario| C[Controller]
    C --> S[Service]
    S --> M[Mapper MapStruct]
    S --> R[Repository Spring Data JPA]
    R --> DB[(PostgreSQL)]
    FL[Flyway] -.migrations.-> DB
```

| Camada | Responsabilidade |
|---|---|
| `Controller` | Recebe as requisições HTTP e converte JSON em DTO |
| `Services` | Regras de negócio, como a geração da matrícula |
| `mapper` | Conversão entre DTO e entidade (MapStruct) |
| `repository` | Acesso a dados com Spring Data JPA |
| `entities` | Mapeamento JPA com herança `JOINED` |
| `dto` | Objetos de entrada (`req`) e saída (`resp`), implementados como `record` |

### Tecnologias

| Área | Tecnologia |
|---|---|
| Linguagem | Java 17 |
| Framework | Spring Boot 4.1.1 (Web MVC, Data JPA) |
| Mapeamento | MapStruct 1.6.3 e Lombok |
| Banco de dados | PostgreSQL 18 (Docker). H2 em memória para desenvolvimento local. |
| Migrations | Flyway |
| Frontend | Angular 17 (standalone components, Reactive Forms) |
| Build | Maven (wrapper incluso), empacotamento `war` |
| Segurança | Spring Security Crypto (BCrypt) para o hash de senhas |
| Testes | JUnit 5, Mockito e MockMvc |
| Infra | Docker e Docker Compose, pgAdmin |
| CI | GitHub Actions |

## Diagrama de classes

Modelo atual das entidades, conforme o código. `Usuario` é abstrata e usa herança `JOINED`: os dados comuns ficam em `usuarios`, e os específicos em `alunos` e `instrutores`.

```mermaid
classDiagram
    class Usuario {
        <<abstract>>
        -Long id
        -String nome
        -String cpf
        -LocalDate dataNasc
        -Sexo sexo
        -String email
        -String senha
        -String telefone
        -String cidade
        -String uf
        -String fotoUrl
        -LocalDateTime dataCadastro
        +calcularIdade() int
    }

    class Aluno {
        -String matricula
        -CategoriaPretendido categoriaPretendida
    }

    class Instrutor {
        -String numCnh
        -CategoriaCNH categoriaCnh
        -String carro
        -String placaCarro
        -BigDecimal precoHora
        -String bio
        -int anosExperiencia
        -StatusVerificacao statusVerificacao
        -double notaMedia
    }

    class Sexo {
        <<enumeration>>
        MASCULINO
        FEMININO
    }

    class CategoriaPretendido {
        <<enumeration>>
        A
        B
        C
        D
        E
    }

    class CategoriaCNH {
        <<enumeration>>
        A
        B
        C
        D
        E
    }

    class StatusVerificacao {
        <<enumeration>>
        PENDENTE
        VERIFICADO
        REJEITADO
    }

    Usuario <|-- Aluno
    Usuario <|-- Instrutor
    Usuario --> Sexo
    Aluno --> CategoriaPretendido
    Instrutor --> CategoriaCNH
    Instrutor --> StatusVerificacao
```

As classes **Solicitação de Contato**, **Avaliação**, **Chat** e **Mensagem**, previstas na modelagem, ainda não existem no código.

## Modelo de dados

Criado pelas migrations `V1__schema_inicial.sql` (tabelas), `V2__dados_iniciais.sql` (dados de exemplo) e `V3__hash_senhas.sql` (converte as senhas existentes para hash BCrypt, usando a extensão `pgcrypto` do PostgreSQL). O Hibernate roda com `ddl-auto=validate`, então o schema só muda por novas migrations.

| Tabela | Chave | Colunas principais |
|---|---|---|
| `usuarios` | `id` (identity) | nome, cpf (único), data_nascimento, sexo, email (único), senha (hash BCrypt de 60 caracteres), telefone, cidade, uf, foto_url, data_cadastro |
| `alunos` | `usuario_id` (FK `usuarios`) | matricula (única), categoria_pretendida |
| `instrutores` | `usuario_id` (FK `usuarios`) | numero_cnh (único), categoria_cnh, carro, placa_carro, preco_hora, bio, anos_experiencia, status_verificacao, nota_media |

## API REST

| Método | Rota | Descrição | Resposta de sucesso |
|---|---|---|---|
| `POST` | `/aluno` | Cadastra um aluno | `204` |
| `GET` | `/aluno/matricula/{matricula}` | Busca aluno pela matrícula | `200` |
| `GET` | `/aluno/categoria/{categoria}` | Lista alunos por categoria pretendida | `200` |
| `POST` | `/instrutor` | Cadastra um instrutor | `200` |
| `GET` | `/instrutor/cnh/{cnh}` | Busca instrutor pelo número da CNH | `200` |
| `GET` | `/instrutor/sexo/{sexo}` | Lista instrutores por sexo | `200` |
| `GET` | `/instrutor/nota/{nota}` | Lista instrutores por nota média | `200` |
| `GET` | `/usuario/{id}` | Busca usuário por ID | `200` |
| `GET` | `/usuario/CPF/{cpf}` | Busca usuário por CPF | `200` |
| `GET` | `/usuario/Email/{email}` | Busca usuário por e-mail | `200` |
| `DELETE` | `/usuario/{id}` | Exclui um usuário | `204` |
| `POST` | `/auth/login` | Autentica por CPF e senha | `200` |

Exemplo de cadastro de aluno:

```bash
curl -X POST http://localhost:8080/aluno \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Maria Silva",
    "cpf": "52998224725",
    "dataNasc": "2000-01-15",
    "sexo": "FEMININO",
    "email": "maria@example.com",
    "senha": "SenhaTeste123!",
    "telefone": "61999990000",
    "cidade": "Brasilia",
    "uf": "DF",
    "fotoUrl": null,
    "categoriaPretendida": "B"
  }'
```

### Login

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{ "cpf": "52998224725", "senha": "SenhaTeste123!" }'
```

| Situação | Resposta |
|---|---|
| CPF e senha corretos | `200` com `{ "id": 1, "nome": "Instrutor de Teste", "tipo": "INSTRUTOR" }` (o `tipo` é `ALUNO` ou `INSTRUTOR`) |
| CPF inexistente ou senha errada | `401` com `codigo` `CREDENCIAIS_INVALIDAS`. A mensagem é a mesma nos dois casos, para não revelar quais CPFs têm cadastro. |
| CPF ou senha vazios | `400` com `codigo` `VALIDACAO_DADOS` |

O usuário de exemplo acima vem da migration `V2` e serve apenas para uso local. A senha é limitada a 72 caracteres, limite do BCrypt.

O login confere a identidade, mas **não cria sessão nem token**: as demais rotas continuam públicas. Veja [Limitações conhecidas](#limitações-conhecidas).

Os cenários de teste da API estão descritos em [TESTE.md](TESTE.md).

## Como executar

### Pré-requisitos

- Docker e Docker Compose, para o ambiente completo.
- JDK 17 ou superior, para rodar sem Docker.
- Node.js e npm, para o frontend em modo de desenvolvimento.

### Com Docker (recomendado)

Na raiz do repositório:

```bash
docker compose up -d --build
```

| Serviço | Endereço | Observações |
|---|---|---|
| Aplicação (API e frontend) | http://localhost:8080 | |
| PostgreSQL | `localhost:5433` | Banco `connectdrive`, usuário `connectdrive`, senha `connectdrive` |
| pgAdmin | http://localhost:5050 | Login `connectdrive@connectdrive.com`, senha `connectdrive`. O servidor "Connect Drive" já vem configurado. Na primeira conexão, informe a senha do banco. |

Para parar:

```bash
docker compose down        # mantém os dados
docker compose down -v     # apaga também os volumes do banco e do pgAdmin
```

As credenciais acima servem apenas para uso local.

### Sem Docker (H2 em memória)

```bash
cd connect
./mvnw spring-boot:run        # no Windows: .\mvnw.cmd spring-boot:run
```

Sem variáveis de ambiente, a aplicação usa H2 em memória. O console do H2 fica em http://localhost:8080/h2-console, com URL `jdbc:h2:mem:connectdrive` e usuário `sa`.

### Frontend em modo de desenvolvimento

```bash
cd connect/src/main/webapp/WEB-INF/app
npm install
npm start
```

O Angular sobe em http://localhost:4200 e encaminha as chamadas `/aluno`, `/instrutor` e `/usuario` para `localhost:8080` (arquivo `proxy.conf.json`). A API precisa estar rodando.

### Variáveis de ambiente

| Variável | Padrão | Descrição |
|---|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:h2:mem:connectdrive` | URL JDBC |
| `SPRING_DATASOURCE_USERNAME` | `sa` | Usuário do banco |
| `SPRING_DATASOURCE_PASSWORD` | `123456` | Senha do banco |
| `SPRING_JPA_HIBERNATE_DDL_AUTO` | `validate` | Modo do Hibernate |
| `SPRING_JPA_SHOW_SQL` | `true` | Exibe o SQL no log |
| `SPRING_H2_CONSOLE_ENABLED` | `true` | Habilita o console do H2 |

## Testes

```bash
cd connect
./mvnw test
```

| Classe | O que cobre |
|---|---|
| `AlunoControllerTest` | Cadastro, consulta por matrícula, listagem por categoria e categoria inválida |
| `InstrutorControllerTest` | Cadastro, consulta por CNH, listagem por sexo e nota, e sexo inválido |
| `UsuarioControllerTest` | Consulta por ID, CPF e e-mail, e exclusão de usuário |
| `FrontendControllerTest` | Encaminhamento das rotas da SPA para `index.html` |
| `AlunoServiceTest` | Cadastro de aluno, geração de matrícula, gravação da senha com hash e falhas de mapeamento e persistência |
| `InstrutorServiceTest` | Cadastro de instrutor, gravação da senha com hash e tratamento de falhas |
| `AuthServiceTest` | Login de aluno e de instrutor, senha errada e CPF inexistente |
| `AuthControllerTest` | Login `200`, credenciais inválidas `401`, campos vazios `400` e corpo ausente `400` |
| `ConnectApplicationTests` | Carregamento do contexto Spring com PostgreSQL via Testcontainers (requer Docker) |

## CI/CD

O workflow `.github/workflows/ci.yml` roda em pull requests para `main` e `development`, e em pushes na `development`. Ele compila o projeto, executa os testes, gera e publica a imagem Docker e, em caso de falha em PR, comenta o final do log no próprio PR.

Fluxo de trabalho do time: cada funcionalidade nasce em uma branch própria, a partir da `development`, e entra por pull request.

## Estrutura do repositório

```
Connect-Drive/
├── connect/                          Aplicação Spring Boot
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/br/com/connectdrive/
│       │   │   ├── Controller/       Endpoints REST e rota do frontend
│       │   │   ├── Services/         Regras de negócio
│       │   │   ├── repository/       Acesso a dados
│       │   │   ├── mapper/           DTO <-> entidade
│       │   │   ├── entities/         Usuario, Aluno, Instrutor
│       │   │   ├── dto/              req e resp
│       │   │   ├── enums/
│       │   │   └── exceptions/
│       │   ├── resources/
│       │   │   ├── db/migration/     Migrations Flyway
│       │   │   └── static/           Build do frontend servido pelo Spring
│       │   └── webapp/WEB-INF/app/   Código-fonte Angular
│       └── test/                     Testes automatizados
├── pgadmin/servers.json              Servidor pré-configurado do pgAdmin
├── Dockerfile
├── docker-compose.yml
├── Fluxo.md                          Fluxos de criação de aluno e instrutor
├── TESTE.md                          Cenários de teste da API
└── DIAGRAMA.md                       Diagrama de classes da modelagem
```

## Documentação adicional

- [Fluxo.md](Fluxo.md): fluxos principal e alternativos do cadastro de aluno e de instrutor.
- [TESTE.md](TESTE.md): cenários de teste da API, com entradas e respostas esperadas.
- [DIAGRAMA.md](DIAGRAMA.md): diagrama de classes elaborado na fase de modelagem.

## Limitações conhecidas

- O login confere CPF e senha, mas não cria sessão nem token, e não há autorização por perfil: as demais rotas continuam públicas (por exemplo, `DELETE /usuario/{id}` não exige login).
- Não há limite de tentativas de login, recuperação ou troca de senha.
- A tela de login guarda o usuário só no navegador (`sessionStorage`), para exibição. O servidor não mantém sessão, e as telas de alunos e instrutores continuam acessíveis sem login.
- A validação de entrada cobre obrigatoriedade, tamanho, formato de e-mail e precisão do preço, mas não valida dígitos de CPF/CNH, UF, placa ou idade.
- O tratamento global de exceções está centralizado em `GlobalExceptionHandler`, mas não captura falhas que não chegam ao Spring MVC (inicialização, tarefas em background).
- O cadastro de instrutor não recebe documentos, e o status `PENDENTE` ainda não tem fluxo de verificação.
- Os códigos de sucesso ainda não são uniformes (`204` no cadastro de aluno, `200` no de instrutor e nas consultas).
- O formulário do frontend oferece a opção de sexo "Outro", que o backend ainda não aceita.

## Próximos passos

1. Validação de regras de negócio (dígitos de CPF/CNH, idade mínima, UF e placa).
2. Proteção das rotas por sessão ou token, com perfis de acesso (UC08).
3. Fluxo de verificação do instrutor e upload de documentos.
4. Busca de instrutores por todos os filtros previstos (UC02).
5. Solicitação de contato e sua aprovação (UC03 e UC06).
6. Avaliações (UC04), alimentando a nota média do instrutor.
7. Chat entre aluno e instrutor (UC09).
8. Testes end-to-end do frontend integrado ao backend.
