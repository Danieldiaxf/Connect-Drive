# Tratamento de exceções — issue #30

## Fluxo

O Spring lê e valida a requisição. O controller chama o service e o repository.
Se uma exceção chega ao Spring MVC, `GlobalExceptionHandler` escolhe o status HTTP,
registra o erro e devolve `ErroResponseDTO` com `codigo`, `mensagem` e `timestamp` UTC.

Exemplo de consulta a um usuário inexistente:

```json
{
  "codigo": "USUARIO_NAO_ENCONTRADO",
  "mensagem": "Usuário não encontrado para o ID informado.",
  "timestamp": "2026-11-14T18:30:00Z"
}
```

## Mapeamento

| Cenário | Exceção / origem | HTTP | Código |
|---|---|---|---|
| Campos obrigatórios, tamanho, formato do e-mail e precisão do preço | `MethodArgumentNotValidException` | 400 | `VALIDACAO_DADOS` |
| JSON malformado, corpo ausente, enum/data incompatível no corpo | `HttpMessageNotReadableException` | 400 | `REQUISICAO_INVALIDA` |
| ID, nota ou enum incompatível na URL | `MethodArgumentTypeMismatchException` | 400 | `PARAMETRO_INVALIDO` |
| Usuário, aluno ou instrutor inexistente em consulta individual; exclusão de usuário inexistente | `UserNotFound` | 404 | `USUARIO_NAO_ENCONTRADO` |
| Rota/recurso inexistente | Exceções MVC de recurso ausente | 404 | `ROTA_NAO_ENCONTRADA` |
| Método HTTP incorreto | Exceção MVC de método não suportado | 405 | `METODO_NAO_PERMITIDO` |
| Formato de resposta não suportado | Exceção MVC de negociação de conteúdo | 406 | `RESPOSTA_NAO_ACEITAVEL` |
| Corpo excede o limite detectado pelo MVC | Exceção MVC com status 413 | 413 | `REQUISICAO_MUITO_GRANDE` |
| Content-Type não suportado | Exceção MVC de mídia não suportada | 415 | `MIDIA_NAO_SUPORTADA` |
| CPF, e-mail, CNH ou matrícula duplicados; outras violações de integridade | `DataIntegrityViolationException`, incluindo `DuplicateKeyException` | 409 | `CONFLITO_DADOS` |
| Conexão, abertura de transação ou falha transitória do banco, incluindo timeout e bloqueio | `DataAccessResourceFailureException`, `CannotCreateTransactionException`, `TransientDataAccessException` | 503 | `BANCO_INDISPONIVEL` |
| Outras falhas de persistência | Demais `DataAccessException` | 500 | `ERRO_BANCO_DADOS` |
| Indisponibilidade sinalizada pelo MVC | Exceção MVC com status 503 | 503 | `SERVICO_INDISPONIVEL` |
| Falha inesperada | Demais `Exception` | 500 | `ERRO_INTERNO` |

Outros erros reconhecidos pelo Spring MVC preservam seu status HTTP e recebem
`ERRO_HTTP` (4xx) ou `ERRO_INTERNO` (5xx). Headers relevantes, como `Allow` no 405,
são preservados. Listas sem resultados continuam retornando sucesso com `[]`.

Não classificamos toda `IllegalArgumentException` como 400: ela também pode indicar
um bug interno. Dados inválidos são identificados pelas exceções de leitura e validação.

## Mudanças nos arquivos existentes

- `pom.xml`: adiciona o starter de validação, sem mudar versões de Java/Spring.
- DTOs de cadastro: valida obrigatoriedade e limites do schema, além do formato do e-mail.
  Campos opcionais continuam opcionais. `anosExperiencia` passa de `int` para `Integer`
  com `@NotNull`, permitindo identificar a ausência do campo na validação.
- Controllers de aluno/instrutor: adiciona `@Valid` aos cadastros.
- Services: usa a `UserNotFound` já existente nas buscas individuais e exclusão.
  Mantém as assinaturas `Optional` para evitar refatoração dos controllers/mappers.
- `InstrutorService`: remove o catch genérico que descartava a causa da falha.
- `application.properties`: ativa logs JSON no console (`logstash`).
- Testes existentes: mantém a separação por controller adotada pela equipe e inclui
  os cenários de erro nos testes de aluno e instrutor. Ajusta a expectativa do
  service de instrutor para preservar a exceção original.

Na revisão de legibilidade, os DTOs passaram a ter uma anotação por linha e o
tratador foi dividido em métodos para identificar erros, montar mensagens de
validação e criar respostas. Os dois switches de código e mensagem foram unidos,
mantendo cada código junto da sua mensagem.

Foram removidos comentários redundantes da implementação da issue.
Permanecem dois comentários no tratador: um explica a preservação dos headers
HTTP e outro o uso do template da rota nos logs.

## Logs e mensagens

O tratador registra `codigo`, `status`, `metodo`, template da `rota` e classe da
`excecao`, além do timestamp automático do log. Erros 4xx usam WARN; erros 5xx usam
ERROR e incluem a causa técnica no log interno. A resposta não inclui SQL,
stack trace ou mensagem de exceção técnica. Mensagens de validação não incluem
os valores rejeitados, e o log do tratador usa `/usuario/CPF/{cpf}`, por exemplo,
em vez do CPF real. Os logs preexistentes dos services não foram reformulados.

## Verificação

Execute `./mvnw test` (Linux/macOS) ou `.\mvnw.cmd test` (Windows), com um JDK
compatível configurado em `JAVA_HOME` e o Docker em execução. O Testcontainers
inicia bancos PostgreSQL temporários e isolados para os testes de integração.

- `AlunoControllerTest` e `InstrutorControllerTest`: sucesso de cadastro, enum
  inválido, registro ausente e falha interna, além das consultas cobertas pela equipe.
- `GlobalExceptionHandlerTest`: classificação de exceções, resposta segura,
  headers HTTP e contexto estruturado do log.
- `TratamentoExcecoesIntegrationTest`: controllers, services, JPA e Flyway reais,
  usando PostgreSQL 18 via Testcontainers, conforme o padrão da equipe. Aplica as
  migrations V1 e V2 e usa uma CNH distinta dos dados iniciais. Verifica validação, consultas
  ausentes, parâmetros inválidos, conflitos reais de CPF/e-mail/CNH, rollback de
  cadastro de instrutor e preservação de respostas de sucesso.
- `UsuarioServiceTest`: lançamento de `UserNotFound`, exclusão e encaminhamento ao mapper.
- Testes de aluno/instrutor: preservação das exceções originais e comportamento de cadastro.

Resultado confirmado após integrar a `development` em 29/11/2026: **69 testes,
0 falhas, 0 erros, 0 ignorados**, executando `clean test` com Maven 3.9.16 e
JDK 23.0.2, compilando com `release 17` conforme o POM. O log desta execução está
em `target/merge-testes.log` (não versionado). Não foi feita uma execução adicional
em uma JVM 17, build do Angular nem deploy.

## Limites do mapeamento

- Não existem clientes de serviços externos no backend atual. Erros de integração
  devem ser mapeados quando houver uma integração e seu contrato real de falhas.
- O advice trata exceções que chegam ao Spring MVC. Falhas de inicialização,
  do servidor antes do MVC, de tarefas em background e respostas já enviadas
  não podem ser convertidas por ele. Não captura `Throwable`/erros fatais da JVM.
- Em uma negociação 406, a entrega do corpo JSON depende de o cliente aceitar JSON.
- Conflitos recebem uma mensagem segura comum: não interpretamos SQL específico
  do fornecedor para adivinhar qual campo causou a violação.
- Testes reais de persistência usam PostgreSQL em containers temporários.
  Indisponibilidade/timeouts são simulados nos testes do tratador.
- Não adiciona regras de negócio ainda não definidas pela equipe, como idade mínima,
  verificação de dígitos de CPF/CNH, preço mínimo ou faixa de notas.

## Roteiro para apresentação

A issue #30 organiza o que acontece quando uma operação falha. Um exemplo para
explicar ao professor:

1. O cliente solicita `GET /usuario/999999` e esse ID não existe.
2. O repository devolve um Optional vazio.
3. O service lança `UserNotFound` com uma mensagem contextualizada.
4. O `GlobalExceptionHandler`, identificado por `@RestControllerAdvice`, trata a
   exceção sem precisar repetir try/catch nos controllers.
5. O cliente recebe HTTP 404 e um JSON com código, mensagem e timestamp.
6. O servidor registra o contexto da falha para investigação.

Nos cadastros, `@Valid` aciona as restrições dos DTOs antes de chamar o service.
`@NotBlank` rejeita texto vazio, `@NotNull` rejeita campos ausentes, `@Size` limita
o comprimento, `@Email` verifica o formato e `@Digits` limita a precisão do preço.
Essas validações não verificam os dígitos do CPF nem definem regras como idade mínima.

O banco continua responsável pelas restrições de unicidade. Se um CPF ou e-mail
for duplicado, a API responde 409. Falhas de acesso ao banco respondem 503 nas
categorias mapeadas; demais erros de persistência e falhas inesperadas respondem
500, com uma mensagem segura para o cliente.

Os testes verificam tanto a classificação de exceções simuladas quanto o fluxo
HTTP com services, JPA e PostgreSQL reais. Eles também verificam que uma falha no cadastro
do instrutor não deixa apenas a parte de usuário gravada no banco.

Uma forma curta de apresentar a entrega:

> O objetivo foi transformar falhas diferentes em respostas previsíveis. A API
> valida a entrada, identifica registros ausentes e conflitos no banco, devolve
> um JSON padronizado e registra detalhes no servidor. Os testes cobrem respostas
> de erro e preservação dos cadastros e consultas que já funcionavam.

## Referências técnicas

- [Issue #30](https://github.com/Danieldiaxf/Connect-Drive/issues/30)
- [Spring MVC: ResponseEntityExceptionHandler](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/web/servlet/mvc/method/annotation/ResponseEntityExceptionHandler.html)
- [Spring Boot: validação](https://docs.spring.io/spring-boot/reference/io/validation.html)
- [Spring Boot: logs estruturados](https://docs.spring.io/spring-boot/reference/features/logging.html)
