# Validação — 0.1.0-beta.40 (98)

Base: ZIP beta.39. Nenhuma mudança de identidade, distribuição ou dependência.

## Executado localmente

- 96 métodos de teste Kotlin/JVM aprovados em AutoCorrectionTest, ContextualCorrectionTest, CorrectionPrecisionTest, PortugueseRegressionTest, AgreementCorrectionTest, PhraseCorrectionTest, SmartPunctuationTest e TypingControllerTest. Compilados com kotlinc, usando adaptador local mínimo das asserções e anotação JUnit; não é a execução Gradle/Android.
- Fixtures de regressão novas incluem 19 casos ortográficos/contextuais, casos de proteção de endereço, texto à direita, ajustes desativados e dicionário pessoal, e espaçamento dos quatro sinais. Editor simulado confirma cursor, remoção de espaço anterior e preservação do espaço explícito.
- 34 novas linhas ortográficas, sem duplicar chaves existentes na categoria.
- 37 testes Python dos scripts do projeto, verificação de identidade e versionamento e integridade ZIP.

## Pendências

- Executar CI GitHub Actions com testes Gradle, lint e compilação das cinco variantes de APK.
- Testar em aplicativos reais e campos de texto comum, especiais e privados: `corrije`, `adiciinar`, `sem duvida`, `em publico`, `vou la`, `ela duvida`, `eu publico`, links, e-mails, decimais e texto selecionado; verificar desfazer, ajustes desativados e capitalização depois de sinais.
- Comparar com beta.39 em digitação rápida; não há medição de precisão em corpus representativo nem latência real.
- Próxima etapa beta.41: dicionário pessoal e aprendizado. Não incluir Hunspell sem avaliação real.
