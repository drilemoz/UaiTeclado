# Validação beta.28 — Previsão contextual

Base beta.27, código 85; beta.28, código 86.

## Alterações
- 100 contextos editoriais de três palavras, selecionados manualmente; total 444 chaves distintas. Nenhum contexto antigo alterado ou removido.
- O extrator de contexto usa a mesma janela existente, até três palavras consecutivas, sem atravessar pontuação, quebra de linha ou palavra longa descartada. Contextos truncados mantêm a proteção existente.
- Ordem de busca: contexto de três palavras, duas, uma, fallback inferido anterior. Com prefixo, combina as alternativas explícitas nessa ordem e filtra pelo prefixo; conserva acentuação e precedência das correções explícitas. Sem ampliar evidência automática por regras de previsão.
- Sem mudança no toque, layout, aprendizado pessoal, rede, dependências, assinatura ou publicação.

## Testes realmente executados
- 183 métodos Kotlin/JVM recompilados a partir das fontes desta versão com kotlinc, adaptador mínimo JUnit e assets reais de produção. 22 classes: AutomaticEvidenceTest SmartPunctuationTest TypingControllerTest AutoCorrectionTest EditorTextRulesTest EditorLanguagePolicyTest ContextualCorrectionTest PhraseCorrectionTest AgreementCorrectionTest SpellingPrecisionTest CorrectionPrecisionTest PortugueseRegressionTest KeyboardLogicTest SuggestionPipelineTest BundledLexiconsTest VocabularyLexiconTest CityLexiconTest HybridSpellingSearchTest ContextAndAbiTest EditorialBigramIndexTest PersonalContextTest LongContextPredictionTest. Cinco métodos novos em LongContextPredictionTest, além de atualização da contagem fixa em ContextAndAbiTest.
- 26 testes Python (3 auditoria VERO, 5 avaliação Hunspell, 13 preparação APK, 5 municípios).
- Comparação dos arquivos ZIP com beta.27: preservação dos arquivos originais, workflow idêntico byte a byte, 344 contextos originais inalterados e 100 chaves novas sem duplicatas.

## Limitações
Não houve compilação Gradle/Android, lint, CI, geração de APK, teste em dispositivo ou medição real de tempo/memória. A previsão é editorial e não equivale a um modelo de linguagem estatístico. A melhoria de toque relatada pelo usuário é da rodada anterior, não uma homologação desta versão. O VERO oficial continua pendente; Hunspell permanece fora do APK. Próxima etapa: desempenho e precisão.
