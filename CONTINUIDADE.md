# Uai Teclados — continuidade do desenvolvimento

Base atual: **0.1.0-alpha.36**, versionCode 36. Esta é uma versão de desenvolvimento, não uma versão estável. Continue o projeto anexado, não recrie o aplicativo. Incremente a versão em `version.properties` e `app/build.gradle.kts` a cada entrega. Forneça o ZIP completo de código-fonte.

## Diretrizes do usuário

- Priorizar precisão das sugestões, autocorreção em português brasileiro, fluidez, estabilidade e refatoração antes de novos recursos.
- Autocorreção de acentos e erros comuns habilitada por padrão; respeitar as opções e permitir desfazer com apagar. Preservar palavras ambíguas quando não houver contexto suficiente.
- Visual compacto, sem sobreposição à barra de navegação do Android; manter temas, atalhos opcionais e área de transferência ao lado da engrenagem.
- Histórico da área de transferência opcional, desativado por padrão, com captura enquanto o serviço estiver ativo mesmo com teclado fechado; textos recentes em memória por até uma hora e sujeitos ao orçamento de comprimento, fixados locais, ignorar conteúdo marcado como sensível.
- Atualizador integrado com download, pausa, retomada, progresso, validação do APK e instalação mediante confirmação do Android. Não desativar Play Protect; verificar assinatura e digest.
- Um workflow de release, SDK 36, minSdk 26, JDK 17, Gradle 8.13, AGP 8.13.2 e Kotlin 2.2.21. Publicar APKs separados arm64-v8a, armeabi-v7a, x86_64, x86 e universal diretamente no GitHub Releases. Manter o nome universal sem sufixo, a seleção automática de ABI e os quatro Secrets existentes de assinatura.
- Repositório configurado: `drilemoz/UaiTeclado`; applicationId `com.alsistemas.uaiteclados`. Não alterar assinatura nem identidade do pacote.

## Arquitetura atual

Um módulo Gradle, `app`. IME com Views nativas, configurações Compose/Material 3. Sem API externa para sugestões e correções.

- `UaiImeService.kt` (428 linhas): ciclo de vida, eventos, integração com editor e listener de clipboard, seleção de página e estado de caixa. `KeyboardViews.kt`, `KeyboardToolbar.kt`, `SuggestionStrip.kt`, `KeyboardPages.kt` e `ClipboardPanel.kt` concentram estilo, toolbar, sugestões, páginas/gestos/popups e painel/expiração visual. `ClipboardSwipeRow.kt` e `ClipboardSwipeRules.kt` concentram a interação horizontal e sua política pura. O listener não depende da existência do painel.
- `TypingController.kt`, `AndroidEditorPort.kt`: edição, seleção, colagem, correção/desfazer e adaptação ao InputConnection.
- `KeyboardLogic.kt`: fachada, cache LRU, geração do cache, troca sincronizada do índice, composição de sugestões. Preservar a API pública e o protocolo de geração.
- `LexiconIndex.kt`, `WordForms.kt`, `SuggestionRanking.kt`, `SpellingSearch.kt`: dicionário, normalização, ranking, buscas ortográficas e proximidade QWERTY. Extraídos na alpha.25. `HybridSpellingSearch.kt` e `SymSpellKtAdapter.kt` adicionados na alpha.30 para a busca híbrida limitada de dois erros; `AuxiliaryIndexPolicy.kt` adapta a capacidade do índice ao dispositivo.
- `LatestSuggestionWorker.kt`: trabalhador de sugestões, uma consulta pendente, uma entrega pendente na UI e descarte de resultados obsoletos. `LexiconLoadGate.kt`: coordenação de carga única do dicionário por processo.
- `ContextWords.kt`, `EditorTextRules.kt`: regras de previsão contextual e pontuação/espaçamento. Base contextual com 297 combinações.
- `AutoCorrection.kt`, `ContextualCorrection.kt`, `AgreementCorrection.kt`, `PhraseCorrection.kt`, `CorrectionContext.kt`: autocorreção de grafia, acentuação, concordância e omissões selecionadas. Regras heurísticas locais, não revisão gramatical completa.
- `ClipboardHistory.kt`, `ClipboardLogic.kt`, `ClipboardCaptureRules.kt`: área de transferência; restauração temporária com TTL original e limites preservados.
- `MainActivity.kt` (127 linhas), `SettingsScreens.kt`, `SettingsComponents.kt`, `UpdateComponents.kt`, `Prefs.kt`: navegação, telas, componentes e preferências.
- `Updates.kt`, `UpdateTransfer.kt`, `ReleaseAssets.kt`, `TransferRules.kt`: atualização, transferência e seleção de variantes.

Dicionário FrequencyWords pt-BR fixado por commit e hash; o script `scripts/preparar-dicionario.py` importa a base no CI e incorpora `pt_br.tsv` ao APK. A base editorial de contingência permanece no código. O ZIP não inclui a base ampliada gerada. Não introduzir dependência de rede durante a digitação.

## Validação da alpha.36 — AL Sistemas Core

- Central institucional local em Ajustes > Sobre e atalho na tela inicial. Pop-ups compactos de boas-vindas e atualização instalada, com frequência persistida e prioridade exclusiva na Activity; nenhum código novo no IME. Aviso de nova atualização existente adiado durante digitação no campo de teste ou diálogo institucional.
- Identidade, contatos e Pix de e-mail centralizados no asset local. Copiar, compartilhar, sites, WhatsApp e e-mail; mural vazio sem nomes inventados, catálogo com acesso ao portal, comunicados, histórico, atualização, sugestões, problemas, privacidade e licenças. Sem cobrança, QR fictício, telemetria ou confirmação de doação.
- Módulo lógico `com.alsistemas.core`: regras, parser JSON v1, armazenamento, cache, HTTPS com limite de resposta/tempo e JobScheduler com intervalo de 24h. Endpoint local vazio até existir API oficial; sem consultas ao portal nesta versão padrão. A identidade, contatos e pagamento remotos não substituem o asset confiável enquanto não houver autenticação assinada. Apenas registros de apoiadores publicados e autorizados são exibidos; cache remove campos não autorizados. Ícones remotos de catálogo e QR/Pix Copia e Cola reservados para configuração futura. `ACCESS_NETWORK_STATE` (permissão normal) adicionada para a restrição de rede do JobScheduler, sem permissões perigosas novas.
- Notas reais do GitHub são extraídas pela versão e armazenadas antes da limpeza do download; fallback local específico da versão. Na migração de versões antigas, a versão anterior pode não estar registrada. SDK 36, assinatura, cinco APKs, workflow, clipboard, dicionário pessoal, SymSpellKt e lógica IME preservados.
- Contrato e checklist em `docs/AL-SISTEMAS-CORE.md`. VERO deixa de ser prioridade; scripts experimentais mantidos fora do APK.

Validação alpha.36: 166 métodos Kotlin/JVM aprovados (157 anteriores + 9 novos, adaptador JUnit local), 3 testes Python anteriores aprovados. Validação sintática do JSON local e manifesto, integridade do ZIP. Seis testes de parser JSON real e três testes SymSpellKt real aguardam Gradle/CI; Maven Central inacessível por DNS. Sem SDK Android ou Gradle local, não foram executados build, lint, testes instrumentados, fluxos de UI/contatos, cache/JobScheduler em aparelho nem rede real com a futura API. Dependência `org.json` adicionada exclusivamente aos testes JVM; Android usa o parser da plataforma. Sem benchmark novo.

## Validação da alpha.35

- Autocorreção contextual: reconhece sujeito explícito mesmo com advérbios intermediários selecionados (não, já, ainda, nunca, sempre e também). Exemplos: “eles ainda tem” → “eles ainda têm”, “vocês já vem” → “vocês já vêm”, “nós ainda não vai” → “nós ainda não vamos”. Preserva as opções de acentuação, ortografia, nível seguro e proteção do dicionário pessoal. Mantém guardas para preposições, coordenação e contexto incompleto; preserva formas verbais ambíguas após pronomes precedidos de advérbios mesmo sem sujeito explícito. São heurísticas locais, não análise gramatical completa.
- Previsão: não usa fragmentos de hashtags, endereços e identificadores como palavras de contexto; mantém sugestões genéricas quando não há pista válida.
- Editor: operações de digitação, exclusão, consulta e aceitação de sugestões tratam RuntimeException, limpando estado de seleção, aprendizado e desfazer. Não repete automaticamente mutações de resultado incerto. A ação Enter e a leitura de caixa também têm proteção. Se o editor falhar após apagar texto ou antes de confirmar a escrita, a operação pode ficar parcial ou uma tecla pode ser perdida; não há garantia de transação atômica no InputConnection.
- Preservados layout, clipboard (100.000 unidades UTF-16 por item), dicionário pessoal, SymSpellKt, SDK 36, workflow único, assinatura e cinco variantes de APK. Sem novas dependências. 43 arquivos Kotlin de produção, 3.711 linhas físicas; serviço IME com 428 linhas.
- VERO: nova tentativa de acessar pt_BR.dic oficial falhou por DNS; scripts experimentais preservados, sem incorporação de corpus não validado.

Validação alpha.35: 157 métodos Kotlin/JVM aprovados (4 novos), Kotlin 1.9.0/JVM 17 com adaptador JUnit local; 3 testes Python de auditoria aprovados com simulação. Sem falhas locais. Três testes com SymSpellKt real, compilação Android, lint, integração com editor real, migração do clipboard e benchmarks permanecem pendentes. Não foram fornecidos logs novos do CI. Não há ganhos de latência ou RAM medidos nesta rodada.

## Validação da alpha.34

- `ClipboardPinSlots.kt`: fixados em até dez chaves ordenadas do mesmo SharedPreferences privado. Migração automática do JSON anterior em uma única edição com remoção da chave legada. Apenas slots modificados são enviados ao editor; o Android ainda pode regravar o XML inteiro. Texto comum permanece direto; caracteres incompatíveis com XML, CR, tabulações e pares substitutos inválidos usam escape Base64 das unidades UTF-16, sem criptografia. O limite de 100.000 unidades por item, ordem, gestos, TTL dos recentes e limpeza permanecem. Downgrade para versões antigas não lê o novo formato de fixados. Persistência Android/migração em aparelho ainda não testadas.
- Dicionário pessoal: snapshot imutável reutilizado entre consultas; tipo, chave canônica, forma sem acento e prioridade calculados uma vez por alteração. O worker não recebe listas copiadas a cada tecla. Mantidos consentimentos, prioridade manual, busca de endereços e proteção de palavras. O campo de cadastro manual recusa entradas acima de 80 unidades em vez de truncar silenciosamente.
- VERO: `scripts/auditar-vero.py` aceita `--accepted-output` para exportar um TSV experimental com palavras aceitas e frequências originais do corpus fixado. Não sobrescreve arquivos, não escreve nos assets e exige os controles da auditoria. Não é incorporação ao APK, não expande flexões nem inventa frequências. Fonte oficial continua inacessível por DNS; não foi possível executar Hunspell com o VERO real. O workflow e o dicionário de produção não foram alterados.
- 43 arquivos Kotlin de produção, 3.677 linhas físicas; serviço IME com 422 linhas. SDK 36, assinatura e cinco variantes de APK preservados.

Validação alpha.34: 153 métodos Kotlin/JVM aprovados (6 novos), com adaptador JUnit local; 3 testes Python de auditoria aprovados com simulação (1 novo). Três testes SymSpellKt reais, build Android, lint, migração de fixados em aparelho e benchmarks ainda pendentes. Sem logs novos de CI. Ganhos de desempenho são esperados pela redução de trabalho repetido, não medidos.

## Validação da alpha.33

- Corrigido o limite que rejeitava textos com mais de 4.096 unidades UTF-16: agora cada item aceita até 100.000 unidades, incluindo prompts, código e textos com quebras de linha. O texto é guardado e colado integralmente, sem autocorreção. A prévia visual é limitada a 320 unidades (sem separar pares substitutos), com reticências; não é o texto usado para colagem.
- Até 20 recentes, com orçamento total de 500.000 unidades UTF-16 e expiração em até uma hora; itens mais antigos podem sair antes por esse orçamento. Até 10 fixados de até 100.000 unidades cada, preservados em armazenamento privado, sem expulsão por recentes. Limites são de comprimento, não benchmarks de RAM. Desfazer respeita o orçamento e o prazo original. A serialização dos fixados continua em SharedPreferences; custos reais ainda precisam ser medidos.
- Guardar atual agora distingue excesso de tamanho de conteúdo indisponível. Colar atual continua delegando ao editor Android, sem o limite do histórico; a colagem de um item guardado usa uma única operação, sem divisão/repetição automática. Falhas relatadas pelo editor são tratadas; Android e aplicativo de destino ainda podem impor limites próprios ou recusar o conteúdo. Privacidade, gestos e temas preservados.
- Dicionário pessoal: consulta de proteção direta por chave normalizada e seleção preguiçosa com prioridade manual, sem ordenar todos os candidatos. Mantidos os limites e os consentimentos anteriores.
- VERO: preparado `scripts/auditar-vero.py`, auditoria opcional com arquivos locais `.aff`/`.dic`, Hunspell CLI e FrequencyWords na revisão fixada. Reporta cobertura, hashes e rejeições frequentes, sem mudar o corpus, o APK ou o workflow. Testes Python com respostas simuladas. O download do VERO continua indisponível por DNS; o dicionário oficial e o Hunspell real não foram executados, nem há incorporação no APK. Fonte oficial: https://github.com/LibreOffice/dictionaries/tree/master/pt_BR . Antes de distribuir dados derivados, verificar revisão, licença, afixos e impacto no vocabulário.
- 42 arquivos Kotlin de produção, 3.603 linhas físicas; serviço IME com 422 linhas. SDK 36, identidade, assinatura e workflow único com cinco APKs preservados.

Validação alpha.33: 147 métodos Kotlin/JVM aprovados, com adaptador JUnit local; 2 testes Python da auditoria aprovados com simulação. Três testes SymSpellKt reais, compilação Android, lint, persistência de textos longos, comportamento de colagem e memória/latência no aparelho pendentes. Sem benchmark ou logs novos de CI.

## Validação da alpha.32

- Dicionário pessoal local, com cadastro manual, busca paginada, exclusão e limpeza confirmada em Ajustes > Dicionário pessoal. Até 500 termos, dos quais até 300 aprendidos automaticamente; até 100 observações temporárias em RAM. Aprendizado automático e aprendizado de endereços desativados por padrão, com consentimentos separados.
- Aprendizado de tokens completos digitados pelo próprio teclado, após duas observações, no espaço/enter; ignora colagem, seleção, senhas e campos sem sugestões ou com proibição de aprendizado. Não armazena frases, códigos exclusivamente numéricos, caminhos ou parâmetros de URLs. Termos pessoais são sugestões explícitas e palavras cadastradas são protegidas da autocorreção. Dados em SharedPreferences privados, sem sincronização ou backup; não são criptografados separadamente.
- VERO adiado: download da fonte oficial falhou por DNS; não foi possível validar dicionário, afixos e licenças. SymSpellKt e pipeline de release preservados.
- 42 arquivos Kotlin de produção, 3572 linhas físicas, serviço IME com 421 linhas.

Validação alpha.32: 141 testes Kotlin/JVM aprovados, 7 novos, com adaptador JUnit local; três testes SymSpellKt reais, compilação Android, lint, persistência e integração IME/Compose em aparelho pendentes. Sem benchmark.

## Validação da alpha.31

- `AuxiliaryIndexPolicy.kt` dimensiona o índice SymSpellKt segundo a classe de heap Android: desativa o índice auxiliar em dispositivo low-RAM ou classe de até 64 MB, limita a 6.000 formas até 128 MB e mantém 12.000 acima disso. São limites heurísticos de capacidade, não medições de RAM livre ou garantias de consumo. O dicionário principal e as regras do motor Uai continuam íntegros em todos os casos. A seleção prioriza formas medidas de alta frequência, sem duplicar acentos.
- Quando o provedor retorna menos candidatos válidos que o número de vagas, o motor Uai inicia a busca com esses candidatos e classifica ambos os conjuntos pelo mesmo ranking. Não promove automaticamente uma palavra rara do índice auxiliar. Se já houver candidatos suficientes, mantém o caminho rápido da alpha.30; esse caminho ainda pode omitir formas mais relevantes ausentes do índice auxiliar. A busca Uai também permanece limitada pelo orçamento de nós.
- O verificador de distância de dois erros usa três linhas reutilizáveis por consulta em vez de uma matriz por candidato, com a mesma penalização de geometria QWERTY e transposição. Resultados da biblioteca não são filtrados por igualdade de distância em ponto flutuante: a validação Uai continua exigindo dois erros reais. O fallback de exceção/linkage permanece; não captura OOM. Nenhuma nova permissão, alteração visual ou mudança de política de autocorreção automática.
- Workflow único preservado. O teste JVM Gradle (incluindo a dependência real) foi separado e colocado antes da preparação da chave de assinatura; lint, build, assinatura e publicação dos cinco APKs permanecem obrigatórios. `--stacktrace` melhora o diagnóstico do CI. SDK 36 e identidade do pacote preservados.
- 39 arquivos Kotlin de produção, 3.290 linhas físicas; serviço IME com 378 linhas.

Validação alpha.31: 134 métodos Kotlin/JVM aprovados (130 anteriores + 4 novos), Kotlin 1.9.0/JVM 17 com adaptador JUnit local. Os quatro novos cobrem política de heap, seleção limitada de vocabulário, ranking conjunto e equivalência do verificador com a busca Uai em casos de edição mistos. Três testes com a biblioteca real (dois anteriores e um novo de limite) aguardam execução Gradle. A publicação 3.4.0 foi confirmada no Maven Central (https://central.sonatype.com/artifact/com.darkrockstudios/symspellkt/3.4.0), mas o download local falhou por DNS; Gradle/SDK Android continuam indisponíveis. Não houve build Android, lint, benchmark de latência/RAM nem confirmação de compatibilidade do artefato. Nenhum log novo de CI foi fornecido. VERO/Hunspell continuam pendentes.

## Validação da alpha.30

- Integração inicial do SymSpellKt 3.4.0 (Maven Central, licença MIT incluída nos assets). API conferida no código da tag v3.4.0: `SymSpell`, `SpellCheckSettings`, `createDictionaryEntry` e `lookup`. Fonte: https://github.com/Darkrock-Studios/SymSpellKt/tree/v3.4.0 .
- `SymSpellKtAdapter.kt` cria em segundo plano, durante a carga existente, um índice auxiliar de até 12.000 formas normalizadas de frequência medida, comprimento de 4 a 18 e prefixo de 5 caracteres. Não registra texto digitado, não faz chamadas de rede e não altera o dicionário principal. A carga é única por processo, com publicação atômica do dicionário e do adaptador e invalidação do cache.
- `HybridSpellingSearch.kt` consulta o índice apenas quando as regras editoriais, os prefixos e a busca própria de um erro não preencherem as sugestões. A consulta adicional se limita a tokens sem acento explícito, de 6 a 16 letras, e a dois erros. Candidatos são revalidados no índice Uai, com distância, geometria QWERTY, frequência/ranking, exclusão de duplicados e recuperação dos acentos. Se faltarem candidatos, mantém a busca própria para completar as vagas; se o adaptador falhar com exceção ou erro de linkage, desativa-o e mantém o motor Uai. Não captura OOM. A lista limitada pode alterar o ranking de sugestões de dois erros; não há garantia de equivalência integral.
- Mantidos os mecanismos de correção automática, regras de contexto, níveis, desfazer, privacidade, clipboard alpha.29, temas, atualizador, assinatura, SDK 36, workflow único e cinco APKs. Nenhuma nova permissão. VERO/Hunspell ainda não incorporados.
- 38 arquivos Kotlin de produção, 3.247 linhas físicas; serviço IME com 372 linhas. A separação do adaptador evita acoplar as regras linguísticas à biblioteca.

Validação: 130 métodos Kotlin/JVM aprovados (125 anteriores + 5 novos de lógica híbrida), Kotlin 1.9.0/JVM 17 com adaptador JUnit local. Os novos testes verificam recuperação de acentos, descarte de candidatos inválidos/duplicados, fallback, falha na criação/consulta e proteção do fluxo de tokens acentuados/estruturados. Dois testes adicionais com a dependência real foram incluídos para execução no Gradle CI, mas não foram executados localmente: Maven Central inacessível neste ambiente, sem Gradle/SDK Android. A integração real com o artefato, o build, lint e medições de RAM/latência ainda não foram validados. Não alegar ganho de desempenho ou precisão em aparelho sem benchmark.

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

1. Validar o build Android e os testes reais SymSpellKt no CI; corrigir logs.
2. VERO opcional, fora das prioridades imediatas. Retomar classificação de sugestões e contexto após validar o Core.
3. Testar aprendizado, persistência, privacidade e sugestões pessoais no aparelho; medir memória e latência.

## Texto para abrir o próximo chat

> Continue a partir do ZIP alpha.36, leia CONTINUIDADE.md e preserve todas as funções, inclusive AL Sistemas Core. Alpha.37: validar CI, testar a central institucional e otimizar sugestões e dicionário pessoal. VERO fica opcional. Entregue ZIP completo com versão incrementada e informe testes e pendências.
