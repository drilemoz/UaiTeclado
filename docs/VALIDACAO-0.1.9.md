# Validação 0.1.9 (127)

Base: 0.1.8 (126). Acrescentadas 21 chaves editoriais (465 no total), mantendo as 444 anteriores. Aprendizado contextual forte: cinco observações do par, com proteção de correções e vocabulário pessoal; não muda o mecanismo de autocorreção nem o armazenamento. A previsão editorial usa até três palavras; o aprendizado pessoal continua usando pares.

51 testes Python aprovados, versão validada. Dez verificações Kotlin/JVM isoladas aprovadas com WordForms, PersonalContext, EditorialBigramIndex e ContextWords reais, e substitutos mínimos para KeyboardLogic.SuggestionContext e CorrectionLexicon. Testes JUnit adicionados e contagens de catálogo atualizadas; suíte Gradle não executada. Build Android e homologação em dispositivo pendentes. Sem resultado conhecido da compilação anterior.

Homologar sugestões após “vou viajar de”, “preciso trocar a”, prefixos com acentos e aprendizagem de pares após três e cinco observações. Conferir proteção de campos privados, correções e dicionário pessoal. Medir latência no aparelho antes de afirmar ganho de desempenho.
