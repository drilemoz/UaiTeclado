# Validação 0.6.2 (165)

Base: UaiTeclado-v0.6.1-source.zip (164). Segunda etapa do plano de escrita.

- Comparação direta com o ZIP anterior: 864 entradas preservadas em ordem, 4.239 acrescentadas, 5.103 distintas (45.877 bytes). Validadas unicidade, NFC, caracteres aceitos pelo carregador, limite de comprimento, limite de linhas e ausência de novas entradas coincidentes com chaves de autocorreção explícitas.
- 71 testes Python aprovados (sete scripts). 170 métodos Kotlin isolados, 1.359 asserções, aprovados com compilador JVM local e substitutos mínimos de JUnit; não equivalem à suíte Gradle. Classes: EditorialExpansionTest, BundledLexiconsTest, KeyboardLogicTest, SpellingPrecisionTest, CorrectionPrecisionTest, AutoCorrectionTest, AgreementCorrectionTest, ContextualCorrectionTest, ContextualCorrection053Test, PhraseCorrectionTest, GlideWordsTest, SmartPunctuationTest, TypingControllerTest, VocabularyLexiconTest, CityLexiconTest, HybridSpellingSearchTest e PortugueseRegressionTest.
- Alteração deliberada de uma expectativa antiga: `casa` passa a sugerir `casas` e `casaco`, preservando a precedência da frequência medida. Novos casos verificam palavras conhecidas, completamento, deslize e preservação de homógrafos. Não foram alteradas regras do motor, tabelas de correções e contextos, nem dependências.
- O corpus de frequência gerado pelo CI não está no ZIP; a expansão pode se sobrepor a ele. Não é possível declarar aumento líquido do dicionário instalado nem precisão global. Não foi feita validação linguística exaustiva de cada entrada, benchmark de latência/RAM, compilação Android ou teste no aparelho. Não há log novo de CI.

## Homologação

Testar prefixos comuns e longos, plurais, formas de verbos, variantes acentuadas e sem acento, deslize, correções antigas e campos especiais. Conferir carregamento com corpus real, medir RAM e tempo de resposta antes de ampliar o número de candidatos. Executar workflow e verificar cinco APKs. Manter pendências da 0.6.1 e anteriores.
