# Validação — 0.1.0-beta.46 (104)

Base: ZIP beta.45 (103). Etapa 2 de 11 da rodada ampliada de refatoração.

## Arquitetura

- `ImeSuggestionController`: estado de sugestões, evidência automática, ações explícitas, agendamento, entrega e invalidação centralizados em Kotlin sem API Android. O controlador opera na thread principal; somente a computação executa na fila de fundo existente. O serviço mantém a criação de Views, a integração Android, leitura do editor, montagem de `SuggestionRequest` e encerramento do executor.
- A janela fixa de 40 ms continua agrupando eventos sem adiar indefinidamente o primeiro refresh. O worker mantém no máximo uma solicitação executando e outra pendente. A época do cache impede aplicação de resultados de gerações antigas.
- `attach`/`detach` invalidam a fila e descartam referências da barra anterior. Desativar sugestões invalida a barra e o cache imediatamente. Campos privados e janela oculta bloqueiam entrega e escolha. A aceitação continua exigindo que o `TypingController` confirme o contexto atual do editor. Evidência automática não se confunde com opções personalizadas.
- `UaiImeService.kt`: 695 → 634 linhas. A extração aumenta o total de linhas do projeto, mas reduz a concentração de estado e permite testes isolados. Não há medição de ganho de latência ou RAM.

## Validação local

- 42 métodos Kotlin/JVM: 10 novos em `ImeSuggestionControllerTest`, mais os testes existentes de `LatestSuggestionWorkerTest`, `SuggestionPipelineTest`, `ImePreferencePolicyTest`, `ImeLifecycleTest` e `ImeLexiconLoaderTest`. Compilados com kotlinc 1.9.0 e adaptador mínimo de asserções JUnit; 0 falhas. Testes usam executores e agendamento controlados, incluindo 1.000 solicitações coalescidas.
- 37 testes Python executados diretamente nos seis scripts `test-*.py`; 0 falhas. `verificar-versao.py` aprovou a beta.46.
- Sem remoção de arquivos da base; manifesto, Gradle, workflow, assinatura, dependências e arquivos linguísticos preservados.

## Homologação necessária

1. Compilar e rodar testes Gradle/lint no CI; confirmar os cinco APKs release assinados e publicação normal.
2. Digitar rapidamente, trocar de aplicativo e de campo, ocultar/reabrir o teclado, mudar tema ou abrir painéis enquanto uma sugestão está em processamento.
3. Desativar e reativar sugestões durante uma sessão; verificar ausência de dados de campos privados, preservação da autocorreção independente e adição manual de palavras.
4. Confirmar sugestões contextuais de emoji, validação de aceitação, pontuação e latência no aparelho.

Android SDK e Gradle não disponíveis localmente; nenhum APK foi compilado nem homologado no aparelho.

Próxima etapa: beta.47, área de transferência e emojis. RC somente após homologação.
