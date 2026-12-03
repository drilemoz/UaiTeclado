# Validação beta.34 — economia Gemini

Base: UaiTeclado-v0.1.0-beta.33-source.zip. Versão 0.1.0-beta.34, versionCode 92.

## Executado

- 74 métodos Kotlin/JVM recompilados e executados com kotlinc e adaptador JUnit mínimo: WritingRulesTest, WritingTransactionTest, WritingPanelRulesTest, WritingAlternativesTest, KeyboardToolbarStateTest, KeyboardGeometryTest, QuickWritingRulesTest e GeminiEconomyTest. Nove novos casos cobrem identidade, isolamento por configuração, expiração, LRU, limpeza, Refazer, rejeição de resultados inválidos, alternativas e política/limites de geração.
- 26 testes Python dos quatro scripts test-*.py aprovados.
- Nenhuma alteração no SDK, assinatura, workflow, pacote ou dependências.

## Pendente

Não há SDK/Gradle Android neste ambiente. Build, lint, CI, geração APK, integração HTTP real e teste no aparelho não executados. Medir usageMetadata (promptTokenCount, candidatesTokenCount, thoughtsTokenCount, totalTokenCount) com a mesma amostra antes/depois; o limite de saída é teto, não cobrança fixa. Verificar suporte real de thinkingLevel MINIMAL em 3.1/3.5 Flash-Lite e thinkingBudget 0 em 2.5 Flash/Flash-Lite, conforme documentação do Google (https://ai.google.dev/gemini-api/docs/thinking). Validar qualidade e truncamento em texto longo, expansão e instrução personalizada. Não repetir automaticamente chamadas falhas. Confirmar que cache hit não envia HTTP, Refazer envia, mudança de campo e ocultação limpam cache, preferência desativada não reutiliza, e nenhuma entrada incompatível é aplicada. TTL de 120 segundos para reutilização, com remoção de expirados na próxima consulta/inserção; não é garantia de sobrescrita física de memória. Verificar cancelamento durante a leitura da configuração e durante solicitação, resultado igual e desfazer. Próxima beta.35: consolidação e estabilidade.
