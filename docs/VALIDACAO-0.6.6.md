# Validação 0.6.6 (169)

Base exclusiva: UaiTeclado-v0.6.5-source.zip (168). Sexta etapa do plano de evolução da escrita.

## Escopo
- Ampliação localizada de AgreementCorrection: famílias de verbos no presente, novos pares nominais e flexões de adjetivos. Reutiliza o fluxo AutoCorrection, sem alterar sua política geral ou o layout. Novas regras verbais somente para sujeito explícito no início de frase; não substituem as regras anteriores. As regras nominais exigem determinante e, para adjetivos, substantivo plural conhecido de gênero compatível. São heurísticas editoriais, não um analisador sintático completo. Podem existir ambiguidades não cobertas.
- Quatro novos métodos em GrammarExpansion066Test: verbos, bloqueios de contexto, concordância nominal e configurações/desfazer. Incluídos também seis métodos preexistentes de ContextGrammar57Test na rodada isolada.

## Validação executada
- 71 testes Python e 12 subtestes aprovados (pytest).
- 228 métodos Kotlin isolados, 1.750 asserções, zero falhas, usando compilador JVM local e substitutos mínimos do JUnit. Mesmas classes da rodada 0.6.5 mais GrammarExpansion066Test e ContextGrammar57Test. Não equivale a Gradle/Android.
- Metadados sincronizados; comparação de arquivos da base e integridade do ZIP.

## Pendências
- Compilação Android/Gradle, lint, SymSpellKt real, corpus externo, RAM, latência e testes no aparelho; sem novo log CI. Não implementa correção geral de regência, subjuntivo, tempos adicionais, pontuação gramatical ou concordância de frases complexas. Não altera limitações anteriores de precisão por coordenadas ou recomposição de palavras separadas indevidamente.
- Próxima etapa: aprendizado adaptativo (0.6.7, 170).
