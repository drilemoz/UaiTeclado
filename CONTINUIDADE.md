# Uai Teclados — continuidade do desenvolvimento

Base atual: **0.1.0-alpha.27**, versionCode 27. Esta é uma versão de desenvolvimento, não uma versão estável. Continue o projeto anexado, não recrie o aplicativo. Incremente a versão em `version.properties` e `app/build.gradle.kts` a cada entrega. Forneça o ZIP completo de código-fonte.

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

- `UaiImeService.kt` (372 linhas): ciclo de vida, eventos, integração com editor e listener de clipboard, seleção de página e estado de caixa. `KeyboardViews.kt`, `KeyboardToolbar.kt`, `SuggestionStrip.kt`, `KeyboardPages.kt` e `ClipboardPanel.kt` concentram estilo, toolbar, sugestões, páginas/gestos/popups e painel/expiração visual. O listener não depende da existência do painel.
- `TypingController.kt`, `AndroidEditorPort.kt`: edição, seleção, colagem, correção/desfazer e adaptação ao InputConnection.
- `KeyboardLogic.kt` (218 linhas): fachada, cache LRU, geração do cache, troca sincronizada do índice, composição de sugestões. Preservar a API pública e o protocolo de geração.
- `LexiconIndex.kt`, `WordForms.kt`, `SuggestionRanking.kt`, `SpellingSearch.kt`: dicionário, normalização, ranking, buscas ortográficas e proximidade QWERTY. Extraídos na alpha.25.
- `LatestSuggestionWorker.kt`: trabalhador de sugestões, uma consulta pendente, uma entrega pendente na UI e descarte de resultados obsoletos. `LexiconLoadGate.kt`: coordenação de carga única do dicionário por processo.
- `ContextWords.kt`, `EditorTextRules.kt`: regras de previsão contextual e pontuação/espaçamento. Base contextual com 297 combinações.
- `AutoCorrection.kt`, `ContextualCorrection.kt`, `AgreementCorrection.kt`, `PhraseCorrection.kt`, `CorrectionContext.kt`: autocorreção de grafia, acentuação, concordância e omissões selecionadas. Regras heurísticas locais, não revisão gramatical completa.
- `ClipboardHistory.kt`, `ClipboardLogic.kt`, `ClipboardCaptureRules.kt`: área de transferência.
- `MainActivity.kt`, `Prefs.kt`: configurações e preferências.
- `Updates.kt`, `UpdateTransfer.kt`, `ReleaseAssets.kt`, `TransferRules.kt`: atualização, transferência e seleção de variantes.

Dicionário FrequencyWords pt-BR fixado por commit e hash; o script `scripts/preparar-dicionario.py` importa a base no CI e incorpora `pt_br.tsv` ao APK. A base editorial de contingência permanece no código. O ZIP não inclui a base ampliada gerada. Não introduzir dependência de rede durante a digitação.

## Validação da alpha.27

- 113 métodos Kotlin/JVM aprovados com adaptador JUnit local (108 anteriores + 5 novos), Kotlin 1.9.0/JVM 17. Testes novos cobrem fallback Unicode, exclusão rejeitada, início do texto, aspas/reticências/dois-pontos e erros explícitos com opções e proteção de tokens.
- 31 arquivos Kotlin de produção, 2.855 linhas físicas. UaiImeService: 542 → 372 linhas. Páginas, popups, repetição e painel de clipboard separados. Lista do painel mantém Views quando o snapshot não muda; referências e timer visual são descartados no fim da sessão. O listener de captura permanece independente.
- A alpha.26 simulou 1.000 resultados com UI parada e 16 chamadas concorrentes de carga de dicionário; esses testes permanecem na suíte. Não são medições de RAM ou latência real. A comparação de corpus ampliado não foi repetida.
- Sem logs reais de CI, SDK Android ou Gradle local. Interface extraída revisada estaticamente, não compilada. Build, lint, assinatura de cinco APKs, testes no aparelho e medições de RAM/latência pendentes. A exclusão por fallback preserva pares UTF-16, não todos os grafemas compostos.

## Próxima rodada

1. Alpha.28: corrigir erros de CI se houver logs; confirmar build Android. Testar no aparelho digitação rápida, acentos, desfazer, troca de aplicativos, captura com teclado fechado, páginas e popups.
2. Dividir telas de configurações em componentes menores, mantendo a interface e preferências. Revisar integração do atualizador, pausa/retomada e seleção de APKs.
3. Refinar autocorreção usando frases reais e falsos positivos, preservando campos privados/estruturados e opções. Medir latência, memória e custo dos acessos ao editor quando houver aparelho disponível.
4. Só adicionar novos recursos quando o usuário pedir; não promover alpha a estável sem validação.

## Texto para abrir o próximo chat

> Continue o desenvolvimento do Uai Teclados a partir do ZIP alpha.27 anexado. Leia CONTINUIDADE.md, README.md e CHANGELOG.md e inspecione o código real antes de alterar. Vamos para a alpha.28, priorizando estabilidade, memória, latência, precisão e refatoração, mantendo autocorreção, clipboard, atualizador, SDK 36, assinatura e cinco APKs. Se eu anexar logs, corrija primeiro os erros reais. Entregue o ZIP completo na versão incrementada e informe testes executados e pendências.
