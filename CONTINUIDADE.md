# Uai Teclados — continuidade do desenvolvimento

Base atual: **0.1.0-alpha.25**, versionCode 25. Esta é a última versão desta rodada, não uma versão estável. Continue o projeto anexado, não recrie o aplicativo. Incremente a versão em `version.properties` e `app/build.gradle.kts` a cada entrega. Forneça o ZIP completo de código-fonte.

## Diretrizes do usuário

- Priorizar precisão das sugestões, autocorreção em português brasileiro, fluidez, estabilidade e refatoração antes de novos recursos.
- Autocorreção de acentos e erros comuns habilitada por padrão; respeitar as opções e permitir desfazer com apagar. Preservar palavras ambíguas quando não houver contexto suficiente.
- Visual compacto, sem sobreposição à barra de navegação do Android; manter temas, atalhos opcionais e área de transferência ao lado da engrenagem.
- Histórico da área de transferência opcional, desativado por padrão, com captura enquanto o serviço estiver ativo mesmo com teclado fechado; textos recentes em memória por uma hora, fixados locais, ignorar conteúdo marcado como sensível.
- Atualizador integrado com download, pausa, retomada, progresso, validação do APK e instalação mediante confirmação do Android. Não desativar Play Protect; verificar assinatura e digest.
- Um workflow de release, SDK 36, minSdk 26, JDK 17, Gradle 8.13, AGP 8.13.2 e Kotlin 2.2.21. Publicar APKs separados arm64-v8a, armeabi-v7a, x86_64, x86 e universal diretamente no GitHub Releases. Manter o nome universal sem sufixo, a seleção automática de ABI e os quatro Secrets existentes de assinatura.
- Repositório configurado: `drilemoz/UaiTeclado`; applicationId `com.alsistemas.uaiteclados`. Não alterar assinatura nem identidade do pacote.

## Arquitetura atual

Um módulo Gradle, `app`. IME com Views nativas, configurações Compose/Material 3. Sem API externa para sugestões e correções.

- `UaiImeService.kt` (576 linhas): interface do teclado, ciclo de vida, eventos, integração com editor e clipboard. Principal ponto de refatoração restante.
- `TypingController.kt`, `AndroidEditorPort.kt`: edição, seleção, colagem, correção/desfazer e adaptação ao InputConnection.
- `KeyboardLogic.kt` (214 linhas): fachada, cache LRU, geração do cache, troca sincronizada do índice, composição de sugestões. Preservar a API pública e o protocolo de geração.
- `LexiconIndex.kt`, `WordForms.kt`, `SuggestionRanking.kt`, `SpellingSearch.kt`: dicionário, normalização, ranking, buscas ortográficas e proximidade QWERTY. Extraídos na alpha.25.
- `LatestSuggestionWorker.kt`: trabalhador de sugestões, uma consulta pendente, descarte de resultados obsoletos.
- `ContextWords.kt`, `EditorTextRules.kt`: regras de previsão contextual e pontuação/espaçamento. Base contextual com 297 combinações.
- `AutoCorrection.kt`, `ContextualCorrection.kt`, `AgreementCorrection.kt`, `PhraseCorrection.kt`, `CorrectionContext.kt`: autocorreção de grafia, acentuação, concordância e omissões selecionadas. Regras heurísticas locais, não revisão gramatical completa.
- `ClipboardHistory.kt`, `ClipboardLogic.kt`, `ClipboardCaptureRules.kt`: área de transferência.
- `MainActivity.kt`, `Prefs.kt`: configurações e preferências.
- `Updates.kt`, `UpdateTransfer.kt`, `ReleaseAssets.kt`, `TransferRules.kt`: atualização, transferência e seleção de variantes.

Dicionário FrequencyWords pt-BR fixado por commit e hash; o script `scripts/preparar-dicionario.py` importa a base no CI e incorpora `pt_br.tsv` ao APK. A base editorial de contingência permanece no código. O ZIP não inclui a base ampliada gerada. Não introduzir dependência de rede durante a digitação.

## Validação da alpha.25

- 99 métodos de teste Kotlin/JVM existentes passaram usando um adaptador JUnit local; não equivale a Gradle/Android real.
- 7.438 entradas da base editorial e variações comparadas entre alpha.24 e alpha.25, sem divergências em sugestões diretas e contextuais. Não é avaliação do corpus completo.
- 25 arquivos Kotlin de produção; 2.643 linhas físicas. KeyboardLogic: 509 → 214 linhas. UaiImeService: 576 linhas (já reduzido na alpha.24 de 669).
- O workflow permanece responsável pelo build, testes unitários oficiais, lint e validação dos cinco APKs. Não houve build Android nem teste no aparelho nesta entrega. Não afirmar que essas etapas passaram sem logs reais.

## Próxima rodada

1. Alpha.26: confirmar o build da alpha.25 e corrigir qualquer erro real de CI; revisar latência, memória e estabilidade em aparelho. Medir antes de alegar ganhos. Priorizar digitação rápida, acentos, desfazer, troca de aplicativos e clipboard com teclado fechado.
2. Separar renderização/layout e barra de ferramentas de `UaiImeService`, mantendo a lógica de edição em `TypingController`.
3. Dividir telas de configurações e revisar integração do atualizador, incluindo pausa/retomada e seleção de APKs.
4. Refinar a precisão da autocorreção com frases reais e falsos positivos; preservar campos privados e estruturados. Usar casos de teste explícitos e preservar a liberdade de digitação.
5. Só adicionar novos recursos quando o usuário pedir; não promover alpha a estável sem validação.

## Texto para abrir o próximo chat

> Continue o desenvolvimento do Uai Teclados a partir do ZIP alpha.25 anexado. Leia CONTINUIDADE.md, README.md e CHANGELOG.md e inspecione o código real antes de alterar. Vamos para a alpha.26, priorizando estabilidade, memória, latência e refatoração, mantendo a autocorreção, o clipboard, o atualizador, SDK 36, assinatura e cinco APKs. Se eu anexar logs, corrija primeiro os erros reais. Entregue o ZIP completo na versão incrementada e informe testes executados e pendências.
