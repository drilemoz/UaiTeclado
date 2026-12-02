# Validação beta.13

Base beta.12, versionCode 70. Nova beta.13, versionCode 71.

## Testes executados
- Kotlin/JVM com adaptador JUnit mínimo e editor simulado: 89 métodos aprovados, zero falhas, nas classes TypingControllerTest, PhraseMemoryTest, LatestSuggestionWorkerTest, SuggestionPipelineTest, AutoCorrectionTest, PersonalContextTest, PersonalFrequencyTest e LearnedCorrectionsTest. Quatro testes adicionados.
- `python3 -B scripts/test-auditar-vero.py`: 3 aprovados.
- `python3 -B scripts/test-preparar-apks.py`: 13 aprovados.

## Resultados e limites
- Teste de snapshot de expressões: três leituras. Finalização de palavra com ambos os aprendizados: quatro leituras, com verificação posterior. Cache restrito à operação; falha de edição também invalida.
- Índice de expressões preguiçoso por contexto, sem alterar limites ou ordenação. Janela de agrupamento 40 ms versus 12 ms, possível acréscimo de até 28 ms antes de solicitar sugestões.
- Não foram medidos tempos físicos de toque, latência, quadros, CPU ou memória no Android. Não há Gradle/SDK disponível, não houve compilação Android, lint, CI nem geração de APK. Som/vibração e persistência não foram alterados nesta rodada.

## Homologação
Testar digitação rápida no ChatGPT e em outro editor, espaço, acentos, apagar, seleção, expressões e aprendizado. Se persistirem travadas, comparar com som/vibração desativados temporariamente e com aprendizado/sugestões desativados isoladamente (sem apagar memória); investigar perfil de execução do IME. Confirmar CI e cinco APKs.
