# Validação beta.22

- 111 métodos Kotlin recompilados e executados com adaptador JUnit local: AutoCorrectionTest, CityLexiconTest, KeyboardLogicTest, PersonalDictionaryTest, SuggestionPipelineTest, VocabularyLexiconTest, BundledLexiconsTest, AgreementCorrectionTest, ContextGrammar57Test, ContextualCorrectionTest, CorrectionPrecisionTest, EditorialBigramIndexTest, PhraseCorrectionTest, PortugueseRegressionTest, SpellingPrecisionTest.
- 21 testes Python: auditoria do VERO (3), preparação de APKs (13), municípios (5).
- Comparação exata com a beta.21 das listas de nomes e palavras comuns, base editorial, municípios iniciais e tabelas de correção: todas preservadas em ordem. 915 entradas complementares únicas, 864 palavras base, 290 cidades iniciais, 225 linhas de correção.
- Novos testes: reutilização da carga sem abrir arquivos novamente, sugestões e proteção de nomes, preservação das tabelas de correções, rejeição de tabela inválida.
- Workflow não alterado. Os cinco APKs e Release normal permanecem configurados.
- Não houve compilação Android, lint, CI, geração de APK ou teste em aparelho. Não medimos tempo de carga nem latência de digitação real. A pausa inicial de recursos linguísticos é uma decisão para evitar correção/aprendizado antes de os dados estarem disponíveis. O corpus e os municípios nacionais continuam sendo gerados durante o CI, não baixados nesta sessão.
