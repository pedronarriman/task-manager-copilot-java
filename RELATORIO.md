# Relatório da atividade

## Integrantes
- Pedro Henrique Narriman Lima Placido

## Prompts utilizados

1. **Parte 7.1:** leitura de AGENTS.md e copilot-instructions.md, sem alterar arquivos, para explicar a arquitetura.
2. **Parte 7.2:** pedido de plano para busca por título (case-insensitive) e filtro por status em `GET /api/tasks`, sem implementação.
3. **Parte 8.1:** implementação do backend em etapas: Repository, depois Service, depois Controller.
4. **Parte 9.4:** tratamento de status inválido, retornando 400 com JSON no formato ApiError, sem stack trace.
5. **Parte 10.1:** criação de testes no TaskServiceTest e de teste `@DataJpaTest` para o Repository.
6. **Parte 12.1:** filtros de título e status no frontend (index.html e app.js).
7. **Parte 14.2:** revisão com a Skill code-review. A primeira tentativa analisou o diff vazio; a segunda usou `git diff main...HEAD`.
8. **Parte 14.3a:** correção do `app.js` com AbortController, cancelando a requisição anterior ao mudar filtros.
9. **Parte 14.3b:** "Use a Skill testing. Em TaskRepositoryTest, adicione testes para `search(null, TaskStatus.PENDING)` e `search(null, null)`..."
10. **Parte 14.3c:** "Use a Skill testing. Crie TaskControllerTest com @WebMvcTest(TaskController.class) e MockMvc..."

## Plano proposto pelo Copilot
O plano tinha quatro etapas. Primeiro, a consulta JPQL com filtros opcionais no Repository, verificada por teste de Repository. Depois, Service e Controller, com testes unitários do Service e teste manual das URLs com título, status e os dois juntos. Em seguida, os filtros no HTML e no JavaScript, verificados no navegador. Por último, testes finais, `mvn test` e confirmação de que nenhuma dependência foi alterada.

## Alterações aceitas e rejeitadas

**Aceitas**
- Consulta JPQL com filtros opcionais no Repository, com busca case-insensitive por título e filtro por status (commit `1ddad70`).
- Normalização de título vazio ou em branco para `null` no Service (commit `1ddad70`).
- Parâmetros opcionais no Controller, delegando ao Service (commit `1ddad70`).
- Tratamento de status inválido no GlobalExceptionHandler, retornando 400 com ApiError (commit `1ddad70`).
- Filtros de título e status no frontend (commit `2e88843`).
- Restauração do teste original `shouldSearchWithNormalizedTitleAndStatus` no TaskServiceTest (commit `7165b88`).
- Correção do `app.js` com AbortController, cancelando a requisição anterior ao atualizar filtros (Parte 14.3a, commit `7ed59b9`).
- Testes de Repository para busca só por status e sem filtros (Parte 14.3b, commit `0dfb0bc`).
- Testes MockMvc do Controller para título, status e ambos, com verificação dos argumentos recebidos pelo Service (Parte 14.3c, commit `968d05e`).

**Rejeitadas ou ajustadas**
- Testes de Service criados pelo Copilot na Parte 8, sem pedido explícito. Foram aceitos porque cobrem a regra de negócio, mas registro como decisão. Um teste original foi substituído por outro no commit `b2db72c` e depois restaurado no commit `7165b88`.
- Teste automatizado de frontend (sugestão do code review): não aplicado, porque exigiria um runner JavaScript e uma nova dependência. O AGENTS.md exige justificar dependências novas.

## Evidências de testes
Saída do `mvn test` com o código final:

```text
Tests run: 4, Failures: 0, Errors: 0, Skipped: 0 -- TaskControllerTest
Tests run: 4, Failures: 0, Errors: 0, Skipped: 0 -- TaskRepositoryTest
Tests run: 10, Failures: 0, Errors: 0, Skipped: 0 -- TaskServiceTest
Tests run: 18, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
Total time: 16.309 s
```

## Erro investigado e causa raiz
- **Erro:** requisição `GET /api/tasks?status=FOO`, com um valor que não existe no enum `TaskStatus`.
- **Comportamento antes da correção:** O comportamento anterior não foi registrado antes da correção. A correção foi commitada em 1ddad70.
- **Comportamento depois da correção:** `HTTP/1.1 400`, com o corpo `{"timestamp":"...","status":400,"message":"Dados inválidos","errors":{"status":"Parâmetro inválido"}}`, sem stack trace.
- **Causa raiz:** o parâmetro `status` é do tipo `TaskStatus`, e o Spring só consegue convertê-lo para um valor do enum. Com "FOO", a conversão falha antes de o método do Controller ser chamado. Sem tratamento, a resposta não seguia o formato ApiError do projeto. O GlobalExceptionHandler passou a capturar essa exceção e devolver o ApiError com 400.
- **Observação sobre o histórico:** a correção está no commit `1ddad70`, de mensagem `feat`. O commit `1308eee`, de mensagem `fix`, adicionou o teste do Controller. O histórico não foi reescrito.

## Resultado do code review
- **Primeira tentativa:** a revisão analisou o diretório de trabalho limpo e não encontrou nada. Causa: o `git diff` padrão compara com o índice, e as alterações já estavam commitadas. A revisão foi refeita com `git diff main...HEAD`.
- **Achados da segunda revisão:**

| Achado | Severidade | Decisão | Situação |
|---|---|---|---|
| Respostas assíncronas fora de ordem em `app.js` | MEDIUM | Aceito | Corrigido (Parte 14.3a, commit `7ed59b9`) |
| Falta teste para `search(null, PENDING)` e `search(null, null)` no Repository | MEDIUM | Aceito | Corrigido (Parte 14.3b, commit `0dfb0bc`) |
| Falta teste MockMvc para filtros válidos | LOW | Aceito | Corrigido (Parte 14.3c, commit `968d05e`) |
| Falta teste automatizado do frontend | SUGGESTION | Adiado | Exige runner JavaScript e nova dependência |

- **Verificação geral do Copilot:** arquitetura Controller → Service → Repository mantida, sem segredos e sem alteração de dependências.

## Aprendizados
- O `git diff` sem argumentos compara com o índice. Depois de um commit, ele fica vazio. Por isso a primeira revisão não encontrou nada. Para revisar a branch inteira, use `git diff main...HEAD`.
- O pager do Git pode travar o terminal. `git --no-pager` resolve isso.
- Testes de Service (com Mockito) verificam a lógica e as chamadas ao Repository. Testes de Repository (com `@DataJpaTest`) verificam a consulta JPQL com banco H2 real, como os logs `Hibernate:` mostraram.
- Testes de Controller com `@WebMvcTest` verificam o binding dos parâmetros HTTP sem subir o banco.
- Uma resposta do Copilot pode estar errada ou incompleta. Por isso, conferir o histórico com `git log` e `git diff` é necessário antes de aceitar. Um exemplo: o número de testes que ele informou (15) não batia com o do Maven (18).
- Revisar o histórico do Git antes de aceitar uma resposta evitou que eu registrasse dados errados no relatório.