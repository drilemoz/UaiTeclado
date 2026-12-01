# Uai Teclados — continuidade do desenvolvimento

Base atual: **0.1.0-alpha.29**, versionCode 29. Esta é uma versão de desenvolvimento, não uma versão estável. Continue o projeto anexado, não recrie o aplicativo. Incremente a versão em `version.properties` e `app/build.gradle.kts` a cada entrega. Forneça o ZIP completo de código-fonte.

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

- `UaiImeService.kt` (372 linhas): ciclo de vida, eventos, integração com editor e listener de clipboard, seleção de página e estado de caixa. `KeyboardViews.kt`, `KeyboardToolbar.kt`, `SuggestionStrip.kt`, `KeyboardPages.kt` e `ClipboardPanel.kt` concentram estilo, toolbar, sugestões, páginas/gestos/popups e painel/expiração visual. `ClipboardSwipeRow.kt` e `ClipboardSwipeRules.kt` concentram a interação horizontal e sua política pura. O listener não depende da existência do painel.
- `TypingController.kt`, `AndroidEditorPort.kt`: edição, seleção, colagem, correção/desfazer e adaptação ao InputConnection.
- `KeyboardLogic.kt` (218 linhas): fachada, cache LRU, geração do cache, troca sincronizada do índice, composição de sugestões. Preservar a API pública e o protocolo de geração.
- `LexiconIndex.kt`, `WordForms.kt`, `SuggestionRanking.kt`, `SpellingSearch.kt`: dicionário, normalização, ranking, buscas ortográficas e proximidade QWERTY. Extraídos na alpha.25.
- `LatestSuggestionWorker.kt`: trabalhador de sugestões, uma consulta pendente, uma entrega pendente na UI e descarte de resultados obsoletos. `LexiconLoadGate.kt`: coordenação de carga única do dicionário por processo.
- `ContextWords.kt`, `EditorTextRules.kt`: regras de previsão contextual e pontuação/espaçamento. Base contextual com 297 combinações.
- `AutoCorrection.kt`, `ContextualCorrection.kt`, `AgreementCorrection.kt`, `PhraseCorrection.kt`, `CorrectionContext.kt`: autocorreção de grafia, acentuação, concordância e omissões selecionadas. Regras heurísticas locais, não revisão gramatical completa.
- `ClipboardHistory.kt`, `ClipboardLogic.kt`, `ClipboardCaptureRules.kt`: área de transferência; restauração temporária com TTL original e limites preservados.
- `MainActivity.kt` (127 linhas), `SettingsScreens.kt`, `SettingsComponents.kt`, `UpdateComponents.kt`, `Prefs.kt`: navegação, telas, componentes e preferências.
- `Updates.kt`, `UpdateTransfer.kt`, `ReleaseAssets.kt`, `TransferRules.kt`: atualização, transferência e seleção de variantes.

Dicionário FrequencyWords pt-BR fixado por commit e hash; o script `scripts/preparar-dicionario.py` importa a base no CI e incorpora `pt_br.tsv` ao APK. A base editorial de contingência permanece no código. O ZIP não inclui a base ampliada gerada. Não introduzir dependência de rede durante a digitação.

## Validação da alpha.29

- Cabeçalho do clipboard em uma linha: voltar, título de até duas linhas, colar atual, guardar atual e limpar. Ícones vetoriais com áreas de toque de 48 dp, cores dos temas e descrições acessíveis; quando o histórico está desativado, só a colagem e o retorno ficam disponíveis.
- Fixar/desafixar por ícone na esquerda de cada cartão; tocar no texto cola. Removido o botão ×. `ClipboardSwipeRow.kt` e `ClipboardSwipeRules.kt` separam a interação Android da política de gestos testável: arraste horizontal em qualquer direção, eixo escolhido após o touch slop, limiar de 35% da largura (mínimo 72 dp), exclusão ao soltar, fundo vermelho durante o arraste, rolagem vertical/gesto cancelado sem exclusão. A ação acessível de dispensar permite excluir sem gesto físico.
- Desfazer a última exclusão por até cinco segundos, limitado ao prazo restante do item recente. Preserva a condição de fixado e a data de captura original, não ultrapassa os limites de entradas nem restaura duplicados/expirados. A limpeza completa requer segundo toque em quatro segundos, cancela o desfazer e preserva a semântica anterior de apagar recentes e fixados. Liberação do painel cancela callbacks e descarta a referência temporária. Captura, privacidade e preferências permanecem inalteradas.
- 36 arquivos Kotlin de produção, 3146 linhas físicas; serviço IME permanece com 372 linhas. SDK 36, assinatura, cinco APKs, workflow e motor ortográfico mantidos. SymSpellKt/VERO ainda não integrados, conforme prioridade visual aprovada.

Validação: 125 métodos Kotlin/JVM aprovados (117 anteriores + 8 novos), Kotlin 1.9.0/JVM 17 com adaptador JUnit local. Novos testes cobrem eixo, limiar, arrastes curtos, retorno, ambas as direções e restauração sem alterar TTL/limites. Não há SDK Android/Gradle local nem logs novos de CI: compilação, lint, renderização, gesto no aparelho, TalkBack, temas e medições continuam pendentes. A revisão visual é estática; nenhum teste instrumentado foi executado.

## Validação da alpha.28

- Configurações divididas em `SettingsScreens.kt`, `SettingsComponents.kt` e `UpdateComponents.kt`. `MainActivity.kt` passou de 221 para 127 linhas físicas (-42,5%); mantidos textos, opções, chaves de preferências e layout. Altura das teclas continua com atualização ao arrastar, mas grava apenas quando muda o valor inteiro. Coleta do progresso da transferência respeita o ciclo de vida da Activity; o download continua independente da UI.
- Atualizador: a fase PAUSING substitui o sinal de pausa separado. Transição por compare-and-set decide entre pausa e verificação do APK completo, impedindo que uma pausa tardia sobrescreva a verificação. A retomada compara versão, URL/ABI, tamanho e digest. APK de tamanho incorreto é removido antes de retomar; se falhar a reverificação na instalação, tenta remover o APK inválido. Verificações de hash, pacote, versionCode e certificado continuam obrigatórias. A descoberta de releases não substitui mais a identidade da transferência corrente nem reutiliza o release descartado como resultado da busca. A pausa ainda pode aguardar o timeout da leitura de rede.
- Autocorreção: nove formas de acentuação e cinco erros explícitos adicionais (transferencia, dicionario, establidade, entre outros). A regra contextual de `corrigi` → `corrigir` usa o analisador compartilhado de contexto completo, evitando pistas de tokens estruturados ou truncados. Opções, níveis, caixa, undo e proteção de tokens preservados.
- 34 arquivos Kotlin de produção, 2.939 linhas físicas. Serviço IME permanece com 372 linhas. Nenhuma dependência, permissão, identidade de pacote, assinatura, configuração SDK ou workflow alterado.

117 métodos Kotlin/JVM aprovados (113 anteriores + 4 novos), Kotlin 1.9.0/JVM 17 com adaptador JUnit local. Novos testes cobrem 14 regras explícitas, opções/caixa, contexto truncado/estruturado, identidade do artefato e decisão de conclusão com pausa. Os testes da transferência são de regras puras, não simulação de rede/corrida real. Sem SDK Android, Gradle ou logs de CI locais; Compose e integração do atualizador revisados estaticamente, não compilados. Build, lint, assinatura, download/pausa/retomada reais, corpus ampliado e medições de RAM/latência no aparelho pendentes.

## Próxima rodada

1. Alpha.30: validar build Android, layout compacto, temas, TalkBack e gestos reais da área de transferência. Corrigir logs de CI se houver.
2. Avaliar a integração real do SymSpellKt (confirmar versão, API e licenciamento), usando o dicionário existente e o motor Uai como fallback. Não substituir regras de acentuação, privacidade ou contexto sem testes. Avaliar RAM e latência antes de ampliar o índice.
3. Estudar uso do vocabulário VERO no build; verificar licença, expansão de afixos, frequência e impacto. Hunspell nativo somente se houver benefício demonstrado.
4. Continuar refinando a precisão e o desempenho; não promover alpha a estável sem validação.

## Texto para abrir o próximo chat

> Continue o desenvolvimento do Uai Teclados a partir do ZIP alpha.29 anexado. Leia CONTINUIDADE.md, README.md e CHANGELOG.md e inspecione o código real antes de alterar. Vamos para a alpha.30, priorizando estabilidade, precisão, memória e desempenho. Preserve o novo clipboard, autocorreção, atualizador, SDK 36, assinatura e cinco APKs. Avalie a integração híbrida do SymSpellKt conforme documentação oficial, mantendo fallback. Se houver logs, corrija primeiro erros reais. Entregue o ZIP completo com versão incrementada e informe testes executados e pendências.
