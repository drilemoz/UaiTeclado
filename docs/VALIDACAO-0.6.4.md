# Validação 0.6.4 (167)

Base exclusiva: UaiTeclado-v0.6.3-source.zip (166). Quarta etapa do plano de evolução da escrita.

## Escopo
- 399 chaves novas e únicas (374 de três palavras, 25 de duas), 1.187 associações de contexto e candidato; total 886 chaves. Os 487 contextos anteriores estão preservados byte a byte como prefixo do arquivo. Não são 1.187 palavras distintas nem frequências observadas. Os índices e a política de autocorreção continuam os mesmos.
- Distribuição: 110 conversas e mensagens; 81 rotina, casa e deslocamento; 63 trabalho, estudo e serviços; 107 tecnologia, digitação e projetos; 38 alimentação, lazer e viagens. A expansão também pode alterar o fallback inferido e completamentos; não há avaliação de precisão em corpus real.
- Quatro novos métodos de teste Kotlin: previsão cotidiana e técnica; prefixos, acentos, caixa e fronteiras; evidência automática e modo pessoal. Contagens esperadas atualizadas em ContextWordsAssetTest e ContextAndAbiTest.

## Validação executada
- 71 testes Python, 12 subtestes, com pytest. Metadados sincronizados e verificados.
- 214 métodos Kotlin isolados, 1.604 asserções, zero falhas, com compilador JVM local e substitutos mínimos de JUnit. Abrange as 20 classes da rodada 0.6.3 e ContextExpansion064Test, ContextWordsAssetTest, LongContextPredictionTest, ContextAndAbiTest e EditorialBigramIndexTest. Não equivale à suíte Gradle.
- Integridade do ZIP e comparação com a base anterior; preservação de todos os caminhos originais.

## Pendências
- Compilação Gradle/Android, lint, SymSpellKt real, corpus externo, RAM, latência e testes no aparelho. Sem Gradle/SDK neste ambiente e sem log CI novo.
- Homologar relevância das previsões e qualidade linguística, inclusive fallback de contextos curtos; medir alterações de precisão e latência antes de ampliar o catálogo.
- Próxima etapa: 0.6.5 (168), precisão da digitação.
