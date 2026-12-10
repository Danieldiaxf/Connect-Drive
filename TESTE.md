## Cenários de teste da API

Os cenários abaixo descrevem os status e os corpos de resposta esperados pela API.
Toda resposta de erro usa o mesmo envelope JSON:

```json
{
  "codigo": "USUARIO_NAO_ENCONTRADO",
  "mensagem": "Usuário não encontrado para o ID informado.",
  "timestamp": "2026-12-01T18:30:00Z"
}
```

- **codigo**: identificador estável do tipo de erro, para o cliente tratar programaticamente.
- **mensagem**: texto seguro para exibição. Não inclui SQL, stack trace, nomes de tabelas/colunas nem os valores rejeitados.
- **timestamp**: instante UTC em ISO-8601.

Convenções de status:

- `GET` com sucesso: `200 OK` (listas vazias retornam `[]`).
- Cadastro de aluno: `204 No Content`; cadastro de instrutor: `200 OK`; exclusão de usuário: `204 No Content`.
- Login (`POST /auth/login`): `200 OK` com `id`, `nome` e `tipo`; credenciais inválidas: `401 Unauthorized`.
- Recurso inexistente em consulta individual: `404 Not Found` (nunca `202` com corpo `null`).

### Códigos de erro

| HTTP | codigo | Quando ocorre |
|---|---|---|
| 400 | `VALIDACAO_DADOS` | Campo obrigatório ausente, tamanho inválido, e-mail malformado ou preço com precisão inválida. |
| 400 | `REQUISICAO_INVALIDA` | JSON malformado, corpo ausente, enum/data incompatível no corpo. |
| 400 | `PARAMETRO_INVALIDO` | ID, nota ou enum incompatível no caminho da URL. |
| 401 | `CREDENCIAIS_INVALIDAS` | CPF inexistente ou senha incorreta no login. A mensagem é a mesma nos dois casos. |
| 404 | `USUARIO_NAO_ENCONTRADO` | Usuário, aluno ou instrutor inexistente em consulta individual; exclusão de usuário inexistente. |
| 404 | `ROTA_NAO_ENCONTRADA` | Rota/recurso inexistente. |
| 405 | `METODO_NAO_PERMITIDO` | Método HTTP não suportado para a rota (header `Allow` preservado). |
| 406 | `RESPOSTA_NAO_ACEITAVEL` | Formato de resposta não suportado. |
| 409 | `CONFLITO_DADOS` | CPF, e-mail, CNH ou matrícula duplicados; outras violações de integridade. |
| 413 | `REQUISICAO_MUITO_GRANDE` | Corpo acima do limite aceito pelo MVC. |
| 415 | `MIDIA_NAO_SUPORTADA` | `Content-Type` não suportado. |
| 500 | `ERRO_BANCO_DADOS` | Demais falhas de persistência. |
| 500 | `ERRO_INTERNO` | Falha inesperada / erro interno. |
| 503 | `BANCO_INDISPONIVEL` | Conexão/transação indisponível, timeout ou bloqueio no banco. |
| 503 | `SERVICO_INDISPONIVEL` | Indisponibilidade sinalizada pelo MVC. |

## Cenários manuais

### 1. Sucesso — consultar usuário por ID (`200 OK`)

- **Endpoint:** `/usuario/1`
- **Método HTTP:** `GET`
- **Dados enviados:** ID `1` no caminho da URL; a requisição não possui corpo.
- **Pré-condição:** existir um usuário com ID `1`.
- **Resposta esperada:** `200 OK`

```json
{
  "nome": "Usuario de Teste",
  "dataNasc": "1990-05-20",
  "sexo": "MASCULINO",
  "telefone": "61999990000",
  "cidade": "Brasilia",
  "uf": "DF",
  "fotoUrl": null
}
```

### 2. Sucesso — consultar aluno por matrícula (`200 OK`)

- **Endpoint:** `/aluno/matricula/{matricula}`
- **Método HTTP:** `GET`
- **Resposta esperada:** `200 OK` com os dados do aluno, incluindo `matricula` e `categoriaPretendido`.

### 3. Sucesso — listas vazias (`200 OK`)

- **`GET /aluno/categoria/E`** (categoria válida sem alunos) → `200 OK` e corpo `[]`.
- **`GET /instrutor/nota/9999`** (nota válida sem instrutores) → `200 OK` e corpo `[]`.

### 4. Erro — recurso inexistente (`404 USUARIO_NAO_ENCONTRADO`)

Qualquer rota de consulta individual abaixo retorna `404` quando o registro não existe:

- `GET /usuario/999999`
- `GET /usuario/CPF/00000000000`
- `GET /usuario/Email/ausente@example.com`
- `GET /aluno/matricula/ausente`
- `GET /instrutor/cnh/00000000000`
- `DELETE /usuario/999999`

```json
{
  "codigo": "USUARIO_NAO_ENCONTRADO",
  "mensagem": "Usuário não encontrado para o ID informado.",
  "timestamp": "2026-12-01T18:30:00Z"
}
```

A `mensagem` varia conforme o recurso (ID, CPF, e-mail, matrícula ou CNH), mas nunca expõe dados internos.

### 5. Erro — campos obrigatórios ausentes (`400 VALIDACAO_DADOS`)

- **Endpoint:** `/aluno` ou `/instrutor`
- **Método HTTP:** `POST`
- **Dados enviados:** `{}`
- **Status esperado:** `400 Bad Request`

```json
{
  "codigo": "VALIDACAO_DADOS",
  "mensagem": "categoriaPretendida: é obrigatória; cidade: é obrigatória; cpf: é obrigatório; dataNasc: é obrigatória; email: é obrigatório; nome: é obrigatório; senha: é obrigatória; sexo: é obrigatório; telefone: é obrigatório; uf: é obrigatória",
  "timestamp": "2026-12-01T18:30:00Z"
}
```

A `mensagem` lista `campo: problema` separados por `;`. Os valores rejeitados nunca aparecem na resposta.

### 6. Erro — JSON/corpo inválido (`400 REQUISICAO_INVALIDA`)

- **Endpoint:** `/aluno` ou `/instrutor`
- **Método HTTP:** `POST`
- **Dados enviados (exemplos):** corpo vazio, `{`, `{"sexo":"INVALIDO"}`, `{"dataNasc":"ontem"}` ou `{"categoriaPretendida":"INVALIDA"}`
- **Status esperado:** `400 Bad Request`

```json
{
  "codigo": "REQUISICAO_INVALIDA",
  "mensagem": "JSON inválido, corpo ausente ou valor incompatível com o campo informado.",
  "timestamp": "2026-12-01T18:30:00Z"
}
```

### 7. Erro — parâmetro de URL inválido (`400 PARAMETRO_INVALIDO`)

- `GET /usuario/abc` (ID não numérico)
- `GET /instrutor/sexo/INVALIDO`
- `GET /instrutor/nota/abc`
- `GET /aluno/categoria/INVALIDA`

**Status esperado:** `400 Bad Request`

```json
{
  "codigo": "PARAMETRO_INVALIDO",
  "mensagem": "O parâmetro 'id' possui um formato inválido.",
  "timestamp": "2026-12-01T18:30:00Z"
}
```

### 8. Erro — duplicidade (`409 CONFLITO_DADOS`)

- **Cenário:** cadastrar dois alunos com o mesmo `cpf` ou o mesmo `email`, ou dois instrutores com a mesma `numCnh`.
- **Status esperado:** `409 Conflict`

```json
{
  "codigo": "CONFLITO_DADOS",
  "mensagem": "Os dados informados conflitam com um registro existente ou uma restrição do banco.",
  "timestamp": "2026-12-01T18:30:00Z"
}
```

A resposta não interpreta SQL nem indica qual coluna gerou o conflito. Em um cadastro de instrutor com CNH duplicada, o usuário parcial **não** é gravado (rollback).

### 9. Erro — Content-Type não suportado (`415 MIDIA_NAO_SUPORTADA`)

- **Endpoint:** `/aluno`
- **Método HTTP:** `POST`
- **Header:** `Content-Type: text/plain`
- **Status esperado:** `415 Unsupported Media Type`

```json
{
  "codigo": "MIDIA_NAO_SUPORTADA",
  "mensagem": "O tipo de conteúdo enviado não é suportado.",
  "timestamp": "2026-12-01T18:30:00Z"
}
```

### 10. Erro — rota inexistente (`404 ROTA_NAO_ENCONTRADA`)

- **Endpoint:** `/api-inexistente`
- **Método HTTP:** `GET`
- **Status esperado:** `404 Not Found`

```json
{
  "codigo": "ROTA_NAO_ENCONTRADA",
  "mensagem": "O recurso solicitado não foi encontrado.",
  "timestamp": "2026-12-01T18:30:00Z"
}
```

### 11. Erro — método não permitido (`405 METODO_NAO_PERMITIDO`)

- **Endpoint:** `/usuario/1`
- **Método HTTP:** `PATCH`
- **Status esperado:** `405 Method Not Allowed`
- **Header esperado:** `Allow` com os métodos suportados pela rota (ex.: `GET`, `DELETE`).

```json
{
  "codigo": "METODO_NAO_PERMITIDO",
  "mensagem": "O método HTTP não é permitido para este recurso.",
  "timestamp": "2026-12-01T18:30:00Z"
}
```

### 12. Erro — falha interna (`500 ERRO_INTERNO`)

- **Cenário:** o serviço lança uma exceção inesperada durante o cadastro.
- **Status esperado:** `500 Internal Server Error`

```json
{
  "codigo": "ERRO_INTERNO",
  "mensagem": "Erro interno do servidor.",
  "timestamp": "2026-12-01T18:30:00Z"
}
```

A resposta não deve expor a mensagem da exceção, stack trace, SQL ou outros detalhes técnicos. Erros `5xx` são registrados no log do servidor (`ERROR`) com a causa técnica; erros `4xx` são registrados como `WARN`.

### 13. Erro — indisponibilidade do banco (`503 BANCO_INDISPONIVEL`)

Falhas de conexão/transação, timeout ou bloqueio do banco são mapeadas para `503 Service Unavailable` com `codigo` `BANCO_INDISPONIVEL`. Esse cenário não é reproduzido manualmente na suíte HTTP; é validado por simulação em `GlobalExceptionHandlerTest`.

### 14. Sucesso — login (`200 OK`)

- **Requisição:** `POST /auth/login`

```json
{ "cpf": "52998224725", "senha": "SenhaTeste123!" }
```

- **Status esperado:** `200 OK`

```json
{
  "id": 1,
  "nome": "Instrutor de Teste",
  "tipo": "INSTRUTOR"
}
```

A resposta não contém a senha nem o hash. O campo `tipo` é `ALUNO` ou `INSTRUTOR`. O usuário de exemplo vem da migration `V2`.

### 15. Erro — credenciais inválidas (`401 CREDENCIAIS_INVALIDAS`)

- **Cenário:** CPF existente com senha incorreta, ou CPF sem cadastro. A senha diferencia maiúsculas de minúsculas.
- **Status esperado:** `401 Unauthorized`

```json
{
  "codigo": "CREDENCIAIS_INVALIDAS",
  "mensagem": "CPF ou senha inválidos.",
  "timestamp": "2026-12-10T10:00:00Z"
}
```

Os dois casos retornam a mesma resposta, para não revelar quais CPFs têm cadastro.

### 16. Erro — login com campos vazios (`400 VALIDACAO_DADOS`)

- **Requisição:** `POST /auth/login` com `{ "cpf": "", "senha": "" }`
- **Status esperado:** `400 Bad Request`

```json
{
  "codigo": "VALIDACAO_DADOS",
  "mensagem": "cpf: Por favor, informe o seu CPF; senha: Por favor, informe a sua senha",
  "timestamp": "2026-12-10T10:00:00Z"
}
```

A senha também é limitada a 72 caracteres (limite do BCrypt), no login e no cadastro.

### 17. Conferência — senha gravada com hash

Depois de cadastrar um usuário, a coluna `senha` deve conter um hash BCrypt, e não o texto digitado:

```bash
docker compose exec postgres psql -U connectdrive -d connectdrive \
  -c "SELECT cpf, LEFT(senha, 7) AS inicio, LENGTH(senha) AS tamanho FROM usuarios;"
```

Resultado esperado em todas as linhas: `inicio` = `$2a$10$` e `tamanho` = `60`. Em seguida, o login com a senha original deve retornar `200`.

## Cobertura de testes automatizados

| Classe de teste | O que valida |
|---|---|
| `ConnectApplicationTests` | Carrega o contexto Spring com PostgreSQL via Testcontainers. |
| `AlunoControllerTest` | Cadastro `204`, consulta por matrícula `200`, matrícula ausente `404`, listagem por categoria `200`, categoria inválida `400`, JSON/categoria inválido `400`. |
| `InstrutorControllerTest` | Cadastro `200`, consultas por CNH/sexo/nota `200`, sexo inválido `400`, categoria CNH inválida `400`, falha interna `500` sem expor detalhes. |
| `UsuarioControllerTest` | Consultas por ID/CPF/e-mail `200`, exclusão `204`. |
| `FrontendControllerTest` | Página inicial `200`. |
| `GlobalExceptionHandlerTest` | Classificação das exceções (`404`/`405`/`406`/`413`/`503`, entre outras), preservação de headers e log estruturado sem dados sensíveis. |
| `TratamentoExcecoesIntegrationTest` | Fluxo HTTP real com PostgreSQL/Testcontainers: `404`, `400`, `409`, `415`, rota inexistente, listas vazias e rollback do cadastro de instrutor. |
| `UsuarioServiceTest` | `UserNotFound` em ID/CPF/e-mail, exclusão inexistente e encaminhamento ao mapper. |
| `AlunoServiceTest` | Geração de matrícula e cadastro; gravação da senha com hash; propagação de falhas de mapeamento/persistência. |
| `InstrutorServiceTest` | Cadastro; gravação da senha com hash; propagação da exceção original de mapeamento/persistência. |
| `AuthServiceTest` | Login de aluno e de instrutor, senha incorreta e CPF inexistente (sem consultar o codificador de senha). |
| `AuthControllerTest` | Login `200` sem expor a senha, credenciais inválidas `401`, campos vazios `400` e corpo ausente `400`, sem chamar o service. |

## Como executar os testes

```bash
cd connect
./mvnw test          # Linux/macOS
.\mvnw.cmd test      # Windows
```

Requer JDK 17 e Docker em execução (os testes de integração sobem um PostgreSQL 18 via Testcontainers).
