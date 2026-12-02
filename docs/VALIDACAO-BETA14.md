# Validação beta.14 — Persistência agrupada

## Testes executados

- 109 métodos Kotlin/JVM, 0 falhas, nas classes TypingControllerTest, PhraseMemoryTest, LatestSuggestionWorkerTest, SuggestionPipelineTest, AutoCorrectionTest, PersonalContextTest, PersonalFrequencyTest, LearnedCorrectionsTest, LearningWriteBatchTest, PersonalDictionaryTest e FeedbackRulesTest. Compilador Kotlin local e adaptador mínimo de JUnit; editor e agendamento simulados, sem Android. Não corresponde ao total da suíte Gradle.
- Seis testes novos do agrupador: 40 alterações em duas chaves → duas serializações e uma publicação; prazo fixo de 750 ms; estado recente e lotes sucessivos; limpeza seletiva e total; flush de ciclo de vida; escopo das notificações automáticas.
- 16 testes Python de distribuição aprovados (3 de auditoria de versão, 13 de preparação dos APKs).

## Pendências

- Compilação, testes Gradle com bibliotecas reais, lint, CI e cinco APKs assinados.
- Testar digitação rápida com aprendizado desligado/ligado, incluindo a frase recorrente do usuário. Conferir a persistência ao fechar o teclado, limpeza e exclusão sem reaparecimento de dados, e continuação da aprendizagem durante gravações automáticas.
- Investigar `getCursorCapsMode`, popups de ampliação e feedback sonoro/tátil em dispositivo, com medição de latência e comparação controlada. Ainda não há evidência da causa principal das travadas.

## Decisões e limites

- Janela fixa de 750 ms, sem atrasar a disponibilidade em RAM. A interface pode atualizar os contadores após publicação. Serialização em lote ainda na thread principal. Encerramento abrupto pode perder as alterações ainda não publicadas; `apply()` não garante gravação síncrona no disco.
- Exclusões manuais cancelam escritas pendentes da memória afetada e mantêm os controles de privacidade existentes. Não há novas permissões ou dependências.
