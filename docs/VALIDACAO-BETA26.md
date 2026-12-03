# Validação beta.26 — Precisão da autocorreção

Base beta.25, código 83. Beta.26, código 84.

## Alterações
- 78 regras ortográficas extras nos assets; nenhum registro anterior removido. Regras determinísticas aparecem na barra de sugestões. As regras de opção, contexto estruturado e proteção do dicionário pessoal continuam no motor.
- Candidatos aproximados de exibição e evidência automática separados. Segunda busca de um erro próximo no worker somente quando o candidato visível já passa o limiar forte; guarda os dois melhores por frequência, bloqueia candidato oculto mais forte e aplica limiares existentes para concorrentes. Não busca fuzzy adicional no pressionar espaço. Formas conhecidas após remover acentos e palavras complementares são protegidas dessa busca; municípios também protegidos de substituição aprendida.
- Sem mudanças no layout, assinatura, distribuição ou workflow.

## Testes executados
161 métodos Kotlin/JVM selecionados com kotlinc e adaptador JUnit mínimo, sem falhas. Classes: AutomaticEvidenceTest (6 novos), SmartPunctuationTest, TypingControllerTest, AutoCorrectionTest, EditorTextRulesTest, EditorLanguagePolicyTest, ContextualCorrectionTest, PhraseCorrectionTest, AgreementCorrectionTest, SpellingPrecisionTest, CorrectionPrecisionTest, PortugueseRegressionTest, KeyboardLogicTest, SuggestionPipelineTest, BundledLexiconsTest, VocabularyLexiconTest, CityLexiconTest e HybridSpellingSearchTest. Testes de ranking em KeyboardLogicTest substituíram o exemplo teclaso por teclaro, para não testar um erro agora explicitamente sugerido. Frequências de verificação são sintéticas; não representam a distribuição real do corpus.

21 testes Python aprovados (3 auditoria VERO, 13 preparação APK, 5 municípios). Não houve Gradle/SDK Android, lint, CI, APK, teste em aparelho ou benchmark real. O worker pode realizar busca adicional, sem medição de memória/latência. Sugestões aproximadas ainda podem não chegar antes de uma finalização rápida, e palavras sem regras específicas dependem do corpus carregado. Próxima rodada: avaliar Hunspell, sem adicionar automaticamente outra biblioteca.
