## 0.1.0-alpha.41 — Estabilidade e edição segura

- Base real: ZIP alpha.40. Reforço do fluxo de edição: `WritingTransaction.kt` separa a transação do Android e diferencia edição confirmada, recusada antes do commit e não confirmada após tentativa. Vincula a operação à mesma instância de InputConnection, verifica o snapshot depois de finalizar composição e após seleção, não repete commit e tenta restaurar a seleção somente quando a seleção alterada pela tentativa é verificável. Desfazer recupera também a seleção/cursor anterior quando o editor confirma.
- Eventos de seleção atrasados são confrontados com o snapshot real quando divergem do esperado; mudanças reais invalidam o resultado inclusive depois de aplicar. Resposta idêntica não oferece substituição. Comparação destaca uma região contígua que contém alterações (não diff palavra por palavra); limites de destaque preservam pares UTF-16. Cancelar fica acima do trecho longo durante a revisão, com aviso sobre possível consumo de cota. Botões de views já removidas não executam ações; envio redundante após resultado removido, mas tentativa manual continua disponível.
- Sem novas dependências, permissões ou mudança de modelo Gemini. Motor offline, privacidade experimental/consentimento, clipboard, Core, assinatura, SDK 36, workflow e cinco variantes preservados. 58 arquivos Kotlin de produção; serviço IME permanece com 461 linhas.

Validação alpha.41: 195 métodos Kotlin/JVM aprovados (185 anteriores + 8 de transação com editor simulado + 2 de comparação), com adaptador local de JUnit, não Gradle/JUnit oficial. Três testes Python de auditoria aprovados; 20 XMLs e JSON institucional analisados sintaticamente. Nove testes dependentes de JSON/SymSpellKt reais continuam pendentes. Sem SDK/Gradle, APK, lint, teste instrumentado, editor Android real, renderização, acessibilidade, Keystore ou chamadas Gemini reais. InputConnection não é uma transação atômica; corrida com editor remoto, edição não confirmada e restauração de seleção recusada continuam possíveis. Não repetir alterações incertas. Cancelamento local não garante cancelamento remoto. Próxima versão alpha.42: previsão contextual e bigramas offline, condicionada à validação em aparelho das versões recentes.

## 0.1.0-alpha.40 — Assistente de escrita experimental

- Base real: ZIP alpha.39. Atalho IA abre painel nativo compacto dentro da altura do teclado, com cabeçalho, área rolável, quatro comandos principais e seis adicionais. Seleção tem prioridade; sem seleção, frase ou parágrafo (delimitado por quebra de linha). Original completo do trecho é exibido antes de cada envio. Traduz para seis idiomas; instrução personalizada editável e salva localmente em Ajustes > Inteligência artificial (até 500 unidades, sem incluir dados privados), mostrada no painel. Nenhuma chamada ao digitar ou abrir painel.
- Experimental, restrito a maiores de 18 anos e uso profissional/de desenvolvimento, com confirmação da elegibilidade e aviso de privacidade a cada abertura e envio explícito. A configuração anterior continua opcional, desativada por padrão. Campos privados, com restrição de aprendizado, não textuais e campos do próprio Uai são excluídos da IA. Não há detecção infalível de segredos em campos comuns; não enviar informações pessoais/sigilosas. Revisar termos antes da distribuição pública; fonte oficial consultada em 01/12/2026: https://ai.google.dev/gemini-api/terms e https://ai.google.dev/api/generate-content.
- `WritingRules.kt` (seleção, comandos, limites); `WritingEditor.kt` (snapshot local, conferência do campo e aplicação); `WritingSession.kt` (estado efêmero, cancelamento e integração); `WritingPanel.kt` (renderização). Cliente Gemini envia somente trecho autorizado e instruções de revisão, usa modelo configurado e HTTPS; sem ferramentas externas, sem histórico, sem logs privados, sem retry automático. Exige resposta textual finalizada (STOP), sem partes de pensamento, limite local de saída 8.000 unidades. Até 4.000 unidades por trecho e 24.000 por snapshot do campo para validação; os 100.000 do clipboard não mudaram. Limites locais, não cotas do Google.
- Sessão cancelada/invalida resultados em mudança de seleção, encerramento/troca do editor, ocultação do IME ou fechamento do painel. Verifica snapshot antes de enviar, após retorno e antes de aplicar; confere seleção do alvo após setSelection. Substituir exige toque; desfazer dentro do painel exige snapshot pós-edição idêntico. Copiar resultado é explícito e marca o clip como sensível. Não executa Enter nem envia mensagens. O InputConnection não oferece transação atômica entre validação e commit: editor pode recusar, transformar ou aplicar sem confirmar, e nesses casos não há repetição automática; confira o texto. Editores que não fornecem snapshot verificável ficam indisponíveis. Mudanças mantendo a mesma seleção são detectadas nas verificações, não continuamente. Cancelar interrompe espera local, mas uma requisição já recebida pelo Google pode consumir cota.
- 57 arquivos Kotlin de produção; IME 461 linhas (+29). Sem dependências ou permissões novas. Motor offline, clipboard, AL Sistemas Core, SDK 36, assinatura, applicationId, workflow único e cinco variantes preservados. README, CHANGELOG, CONTINUIDADE e release-notes atualizados.

Validação alpha.40: 185 métodos Kotlin/JVM aprovados (178 anteriores + 7 novos), adaptador JUnit local, não Gradle/JUnit oficial; 3 testes Python de auditoria. Os novos casos verificam prioridade de seleção, frase/parágrafo, limites, pares UTF-16, substituição/desfazer como regras puras e parâmetros. Nove testes dependentes de JSON/SymSpellKt reais continuam pendentes. Sem SDK Android/Gradle, sem build APK, lint, teste instrumentado, Keystore, renderização, acessibilidade, rede Gemini com chave real ou medição de desempenho. Integração Android revisada estaticamente, não testada. Alpha.41: testar comportamento em editores reais, fortalecer sessão, erros/cancelamento, consentimento e interface; revisar disponibilidade conforme termos. Alpha.42: previsão contextual e bigramas.

## 0.1.0-alpha.39 — Central Gemini

- Base real: alpha.38. Nova seção Ajustes > Inteligência artificial, com controle de ativação, campo mascarado, ícones de mostrar/ocultar e colar, teste de geração textual fixa, cancelamento, feedback persistente, modelo e tempo/tokens quando informados. O botão Salvar exige sucesso para exatamente a chave e o modelo em edição; alterar um deles invalida o teste. A configuração anterior permanece disponível se o teste falhar. Salvar uma configuração deixa a preferência de IA desativada até ativação explícita.
- Cliente REST HTTPS do Google, sem dependência nova, cabeçalho x-goog-api-key, redirects desativados, lista paginada via models.list filtrada por generateContent e nomes de modelos textuais, teste via generateContent, resposta limitada, timeout e cancelamento cooperativo/desconexão. Modelo recomendado documentado: gemini-3.5-flash-lite; não há troca silenciosa de modelo ou cobrança automática por chamadas de fundo. Nenhuma suposição de prefixo AIza, pois chaves de autorização também existem. O teste usa a frase fixa “Responda somente OK.”, nunca o editor. A lista não prova que a geração funciona nem garante gratuidade. O painel não está integrado ao IME nesta versão.
- GeminiStore: AES/GCM com chave AES de 256 bits no Android Keystore, IV aleatório, persistência do registro criptografado em preferências privadas sem fallback em texto claro. Sem chave embutida. Remoção local não revoga a chave Google. Campo com KeyboardType.Password e proteção de captura de tela na Activity, sem rememberSaveable. O botão Colar lê explicitamente o clipboard atual e remove a entrada correspondente do histórico local, marcando a versão do clip como consumida; não limpa o clipboard do sistema nem outros apps, nem promete proteção de uma chave já copiada antes de entrar na tela. A proteção em dispositivo comprometido não é garantida.
- Tutorial e atalhos oficiais AI Studio, diagnóstico compacto (último teste salvo, dados da sessão, links de uso e cotas), mensagens HTTP 400/401/402/403/404/408/429/5xx. Não há medidor de saldo remoto ou histórico de tokens acumulado nesta etapa. Os termos do Google limitam a API a usos profissionais/de desenvolvimento e maiores de 18 anos; revisar distribuição/consentimento antes de lançar o assistente a público geral. Serviços gratuitos podem usar conteúdo para melhoria; não enviar informações pessoais/confidenciais. O assistente permanece experimental e sem acesso ao texto real.
- Sem mudanças no motor ortográfico, SDK 36, assinatura, applicationId, workflow, variantes de APK ou Core. Componentes novos GeminiRules, GeminiClient, GeminiStore e GeminiSettings; IME permanece com 432 linhas. 53 arquivos Kotlin de produção. Documentação oficial consultada em 01/12/2026: https://ai.google.dev/api/models, https://ai.google.dev/api/generate-content, https://ai.google.dev/gemini-api/docs/models, https://ai.google.dev/gemini-api/docs/api-key, https://ai.google.dev/gemini-api/docs/rate-limits, https://ai.google.dev/gemini-api/terms.

Validação alpha.39: 178 métodos Kotlin/JVM aprovados (173 anteriores + 5 novos de regras Gemini), adaptador local JUnit e Kotlin/JVM, não execução Gradle/JUnit oficial. Três testes Python aprovados; 20 XMLs e configuração institucional JSON analisados sintaticamente. Nove testes anteriores dependentes de JSON/SymSpellKt real permanecem pendentes. Sem SDK Android/Gradle: compilação, lint, UI, acessibilidade, Android Keystore, clipboard real, rede Gemini, cancelamento de transporte e testes instrumentados não validados. Não foi usada uma chave real e nenhum APK foi gerado. Não há métricas de desempenho medidas. Próxima etapa alpha.40: painel de revisão, somente após revisar termos, privacidade e elegibilidade da distribuição; seleção e consentimento, texto original/resultado, copiar e substituir com validação do editor.

## 0.1.0-alpha.38 — Reestruturação do teclado

- Base real: ZIP alpha.36; a alpha.37 mencionada não foi disponibilizada. Numeração avançada diretamente para alpha.38, sem alegar recuperação de alterações exclusivas da alpha.37.
- QWERTY, Shift, Caps Lock, acentos por toque prolongado e exclusão mantidos. Linha final padronizada: `123/ABC | , | espaço | . | ↵/ação`. Emojis transferidos para a toolbar, retorno ABC único e apagar na terceira linha de emojis. Símbolos originais preservados; interrogação mais à direita e números 1–0 na primeira linha da página numérica de texto.
- Campos numéricos, telefone, data, hora e data/hora têm páginas próprias, sem troca para letras/emojis. Sinal e decimal dependem das flags do editor; senha numérica só contém dígitos. Os filtros finais de conteúdo continuam sob controle do editor Android, inclusive colagem. Enter de campo restrito sem ação explícita usa evento de tecla, não inserção literal de quebra de linha.
- Enter comum usa ↵, com descrição acessível. Ações Android ir, pesquisar, enviar, avançar, concluir, anterior e ação personalizada têm texto e despacho coerentes. IME_FLAG_NO_ENTER_ACTION e campos de texto multilinha priorizam nova linha; uma ação explícita recusada não é repetida nem convertida em quebra de linha. Integração em editores reais ainda não validada.
- Barra inferior com globo à esquerda e IA, emoji, clipboard e ajustes à direita, vetores, área de toque 48×44 dp e atalhos configuráveis. Prévia Compose acompanha a ordem. Desativar emojis fecha a página correspondente; campos restritos escondem esse atalho. Altura das teclas continua configurável (38–60 dp).
- IA: somente atalho opcional visível por padrão em campos que aceitam ferramentas linguísticas, com mensagem de recurso em desenvolvimento. Nenhuma leitura de texto pelo atalho, chave, API, chamada de rede ou revisão Gemini nesta versão. O assistente efetivo permanece desativado/inexistente até a infraestrutura e painel das próximas versões.
- `KeyboardLayoutRules.kt` contém regras puras; `KeyboardEditorLayout.kt` traduz flags Android. `KeyboardPages.kt` e `KeyboardToolbar.kt` cuidam de renderização. Motor ortográfico, SymSpellKt, dicionário pessoal, clipboard, atualização, Core, SDK 36, applicationId, assinatura, secrets e workflow único preservados. Configuração local institucional atualizada para https://alsistemas.iguatama.online e notas da versão sincronizadas.

Validação alpha.38: 173 métodos Kotlin/JVM aprovados (166 herdados + 7 novos), Kotlin 1.9.0/JVM target 17 com adaptador local de asserções/anotações JUnit, não execução Gradle/JUnit oficial. Os novos casos cobrem ordem de pontuação, símbolos anteriores, flags de número, páginas de telefone/data/hora, mudança de página, ações contextuais e Enter sem ação. Três testes Python de auditoria aprovados. Seis testes do parser JSON real (incluindo verificação do novo site no caso existente) e três do SymSpellKt real não executados. Sem SDK Android/Gradle: build, lint, APK, testes instrumentados, medidas de toque/renderização, integração com editores reais, TalkBack e desempenho não validados. Não houve teste Gemini porque a API ainda não está implementada.

## 0.1.0-alpha.36 — AL Sistemas Core

- Central institucional local em Ajustes > Sobre e atalho na tela inicial. Pop-ups compactos de boas-vindas e atualização instalada, com frequência persistida e prioridade exclusiva na Activity; nenhum código novo no IME. Aviso de nova atualização existente adiado durante digitação no campo de teste ou diálogo institucional.
- Identidade, contatos e Pix de e-mail centralizados no asset local. Copiar, compartilhar, sites, WhatsApp e e-mail; mural vazio sem nomes inventados, catálogo com acesso ao portal, comunicados, histórico, atualização, sugestões, problemas, privacidade e licenças. Sem cobrança, QR fictício, telemetria ou confirmação de doação.
- Módulo lógico `com.alsistemas.core`: regras, parser JSON v1, armazenamento, cache, HTTPS com limite de resposta/tempo e JobScheduler com intervalo de 24h. Endpoint local vazio até existir API oficial; sem consultas ao portal nesta versão padrão. A identidade, contatos e pagamento remotos não substituem o asset confiável enquanto não houver autenticação assinada. Apenas registros de apoiadores publicados e autorizados são exibidos; cache remove campos não autorizados. Ícones remotos de catálogo e QR/Pix Copia e Cola reservados para configuração futura. `ACCESS_NETWORK_STATE` (permissão normal) adicionada para a restrição de rede do JobScheduler, sem permissões perigosas novas.
- Notas reais do GitHub são extraídas pela versão e armazenadas antes da limpeza do download; fallback local específico da versão. Na migração de versões antigas, a versão anterior pode não estar registrada. SDK 36, assinatura, cinco APKs, workflow, clipboard, dicionário pessoal, SymSpellKt e lógica IME preservados.
- Contrato e checklist em `docs/AL-SISTEMAS-CORE.md`. VERO deixa de ser prioridade; scripts experimentais mantidos fora do APK.

Validação alpha.36: 166 métodos Kotlin/JVM aprovados (157 anteriores + 9 novos, adaptador JUnit local), 3 testes Python anteriores aprovados. Validação sintática do JSON local e manifesto, integridade do ZIP. Seis testes de parser JSON real e três testes SymSpellKt real aguardam Gradle/CI; Maven Central inacessível por DNS. Sem SDK Android ou Gradle local, não foram executados build, lint, testes instrumentados, fluxos de UI/contatos, cache/JobScheduler em aparelho nem rede real com a futura API. Dependência `org.json` adicionada exclusivamente aos testes JVM; Android usa o parser da plataforma. Sem benchmark novo.

## 0.1.0-alpha.35 — contexto e estabilidade do editor

- Autocorreção contextual: reconhece sujeito explícito mesmo com advérbios intermediários selecionados (não, já, ainda, nunca, sempre e também). Exemplos: “eles ainda tem” → “eles ainda têm”, “vocês já vem” → “vocês já vêm”, “nós ainda não vai” → “nós ainda não vamos”. Preserva as opções de acentuação, ortografia, nível seguro e proteção do dicionário pessoal. Mantém guardas para preposições, coordenação e contexto incompleto; preserva formas verbais ambíguas após pronomes precedidos de advérbios mesmo sem sujeito explícito. São heurísticas locais, não análise gramatical completa.
- Previsão: não usa fragmentos de hashtags, endereços e identificadores como palavras de contexto; mantém sugestões genéricas quando não há pista válida.
- Editor: operações de digitação, exclusão, consulta e aceitação de sugestões tratam RuntimeException, limpando estado de seleção, aprendizado e desfazer. Não repete automaticamente mutações de resultado incerto. A ação Enter e a leitura de caixa também têm proteção. Se o editor falhar após apagar texto ou antes de confirmar a escrita, a operação pode ficar parcial ou uma tecla pode ser perdida; não há garantia de transação atômica no InputConnection.
- Preservados layout, clipboard (100.000 unidades UTF-16 por item), dicionário pessoal, SymSpellKt, SDK 36, workflow único, assinatura e cinco variantes de APK. Sem novas dependências. 43 arquivos Kotlin de produção, 3.711 linhas físicas; serviço IME com 428 linhas.
- VERO: nova tentativa de acessar pt_BR.dic oficial falhou por DNS; scripts experimentais preservados, sem incorporação de corpus não validado.

Validação alpha.35: 157 métodos Kotlin/JVM aprovados (4 novos), Kotlin 1.9.0/JVM 17 com adaptador JUnit local; 3 testes Python de auditoria aprovados com simulação. Sem falhas locais. Três testes com SymSpellKt real, compilação Android, lint, integração com editor real, migração do clipboard e benchmarks permanecem pendentes. Não foram fornecidos logs novos do CI. Não há ganhos de latência ou RAM medidos nesta rodada.

## 0.1.0-alpha.34 — fixados e índice pessoal

- `ClipboardPinSlots.kt`: fixados em até dez chaves ordenadas do mesmo SharedPreferences privado. Migração automática do JSON anterior em uma única edição com remoção da chave legada. Apenas slots modificados são enviados ao editor; o Android ainda pode regravar o XML inteiro. Texto comum permanece direto; caracteres incompatíveis com XML, CR, tabulações e pares substitutos inválidos usam escape Base64 das unidades UTF-16, sem criptografia. O limite de 100.000 unidades por item, ordem, gestos, TTL dos recentes e limpeza permanecem. Downgrade para versões antigas não lê o novo formato de fixados. Persistência Android/migração em aparelho ainda não testadas.
- Dicionário pessoal: snapshot imutável reutilizado entre consultas; tipo, chave canônica, forma sem acento e prioridade calculados uma vez por alteração. O worker não recebe listas copiadas a cada tecla. Mantidos consentimentos, prioridade manual, busca de endereços e proteção de palavras. O campo de cadastro manual recusa entradas acima de 80 unidades em vez de truncar silenciosamente.
- VERO: `scripts/auditar-vero.py` aceita `--accepted-output` para exportar um TSV experimental com palavras aceitas e frequências originais do corpus fixado. Não sobrescreve arquivos, não escreve nos assets e exige os controles da auditoria. Não é incorporação ao APK, não expande flexões nem inventa frequências. Fonte oficial continua inacessível por DNS; não foi possível executar Hunspell com o VERO real. O workflow e o dicionário de produção não foram alterados.
- 43 arquivos Kotlin de produção, 3.677 linhas físicas; serviço IME com 422 linhas. SDK 36, assinatura e cinco variantes de APK preservados.

Validação alpha.34: 153 métodos Kotlin/JVM aprovados (6 novos), com adaptador JUnit local; 3 testes Python de auditoria aprovados com simulação (1 novo). Três testes SymSpellKt reais, build Android, lint, migração de fixados em aparelho e benchmarks ainda pendentes. Sem logs novos de CI. Ganhos de desempenho são esperados pela redução de trabalho repetido, não medidos.

## 0.1.0-alpha.33 — textos longos e revisão de dicionários

- Corrigido o limite que rejeitava textos com mais de 4.096 unidades UTF-16: agora cada item aceita até 100.000 unidades, incluindo prompts, código e textos com quebras de linha. O texto é guardado e colado integralmente, sem autocorreção. A prévia visual é limitada a 320 unidades (sem separar pares substitutos), com reticências; não é o texto usado para colagem.
- Até 20 recentes, com orçamento total de 500.000 unidades UTF-16 e expiração em até uma hora; itens mais antigos podem sair antes por esse orçamento. Até 10 fixados de até 100.000 unidades cada, preservados em armazenamento privado, sem expulsão por recentes. Limites são de comprimento, não benchmarks de RAM. Desfazer respeita o orçamento e o prazo original. A serialização dos fixados continua em SharedPreferences; custos reais ainda precisam ser medidos.
- Guardar atual agora distingue excesso de tamanho de conteúdo indisponível. Colar atual continua delegando ao editor Android, sem o limite do histórico; a colagem de um item guardado usa uma única operação, sem divisão/repetição automática. Falhas relatadas pelo editor são tratadas; Android e aplicativo de destino ainda podem impor limites próprios ou recusar o conteúdo. Privacidade, gestos e temas preservados.
- Dicionário pessoal: consulta de proteção direta por chave normalizada e seleção preguiçosa com prioridade manual, sem ordenar todos os candidatos. Mantidos os limites e os consentimentos anteriores.
- VERO: preparado `scripts/auditar-vero.py`, auditoria opcional com arquivos locais `.aff`/`.dic`, Hunspell CLI e FrequencyWords na revisão fixada. Reporta cobertura, hashes e rejeições frequentes, sem mudar o corpus, o APK ou o workflow. Testes Python com respostas simuladas. O download do VERO continua indisponível por DNS; o dicionário oficial e o Hunspell real não foram executados, nem há incorporação no APK. Fonte oficial: https://github.com/LibreOffice/dictionaries/tree/master/pt_BR . Antes de distribuir dados derivados, verificar revisão, licença, afixos e impacto no vocabulário.
- 42 arquivos Kotlin de produção, 3.603 linhas físicas; serviço IME com 422 linhas. SDK 36, identidade, assinatura e workflow único com cinco APKs preservados.

Validação alpha.33: 147 métodos Kotlin/JVM aprovados, com adaptador JUnit local; 2 testes Python da auditoria aprovados com simulação. Três testes SymSpellKt reais, compilação Android, lint, persistência de textos longos, comportamento de colagem e memória/latência no aparelho pendentes. Sem benchmark ou logs novos de CI.

## 0.1.0-alpha.32 — dicionário pessoal

- Dicionário pessoal local, com cadastro manual, busca paginada, exclusão e limpeza confirmada em Ajustes > Dicionário pessoal. Até 500 termos, dos quais até 300 aprendidos automaticamente; até 100 observações temporárias em RAM. Aprendizado automático e aprendizado de endereços desativados por padrão, com consentimentos separados.
- Aprendizado de tokens completos digitados pelo próprio teclado, após duas observações, no espaço/enter; ignora colagem, seleção, senhas e campos sem sugestões ou com proibição de aprendizado. Não armazena frases, códigos exclusivamente numéricos, caminhos ou parâmetros de URLs. Termos pessoais são sugestões explícitas e palavras cadastradas são protegidas da autocorreção. Dados em SharedPreferences privados, sem sincronização ou backup; não são criptografados separadamente.
- VERO adiado: download da fonte oficial falhou por DNS; não foi possível validar dicionário, afixos e licenças. SymSpellKt e pipeline de release preservados.
- 42 arquivos Kotlin de produção, 3572 linhas físicas, serviço IME com 421 linhas.

Validação alpha.32: 141 testes Kotlin/JVM aprovados, 7 novos, com adaptador JUnit local; três testes SymSpellKt reais, compilação Android, lint, persistência e integração IME/Compose em aparelho pendentes. Sem benchmark.

## 0.1.0-alpha.31 — estabilidade e memória do motor híbrido

- `AuxiliaryIndexPolicy.kt` dimensiona o índice SymSpellKt segundo a classe de heap Android: desativa o índice auxiliar em dispositivo low-RAM ou classe de até 64 MB, limita a 6.000 formas até 128 MB e mantém 12.000 acima disso. São limites heurísticos de capacidade, não medições de RAM livre ou garantias de consumo. O dicionário principal e as regras do motor Uai continuam íntegros em todos os casos. A seleção prioriza formas medidas de alta frequência, sem duplicar acentos.
- Quando o provedor retorna menos candidatos válidos que o número de vagas, o motor Uai inicia a busca com esses candidatos e classifica ambos os conjuntos pelo mesmo ranking. Não promove automaticamente uma palavra rara do índice auxiliar. Se já houver candidatos suficientes, mantém o caminho rápido da alpha.30; esse caminho ainda pode omitir formas mais relevantes ausentes do índice auxiliar. A busca Uai também permanece limitada pelo orçamento de nós.
- O verificador de distância de dois erros usa três linhas reutilizáveis por consulta em vez de uma matriz por candidato, com a mesma penalização de geometria QWERTY e transposição. Resultados da biblioteca não são filtrados por igualdade de distância em ponto flutuante: a validação Uai continua exigindo dois erros reais. O fallback de exceção/linkage permanece; não captura OOM. Nenhuma nova permissão, alteração visual ou mudança de política de autocorreção automática.
- Workflow único preservado. O teste JVM Gradle (incluindo a dependência real) foi separado e colocado antes da preparação da chave de assinatura; lint, build, assinatura e publicação dos cinco APKs permanecem obrigatórios. `--stacktrace` melhora o diagnóstico do CI. SDK 36 e identidade do pacote preservados.
- 39 arquivos Kotlin de produção, 3.290 linhas físicas; serviço IME com 378 linhas.

Validação alpha.31: 134 métodos Kotlin/JVM aprovados (130 anteriores + 4 novos), Kotlin 1.9.0/JVM 17 com adaptador JUnit local. Os quatro novos cobrem política de heap, seleção limitada de vocabulário, ranking conjunto e equivalência do verificador com a busca Uai em casos de edição mistos. Três testes com a biblioteca real (dois anteriores e um novo de limite) aguardam execução Gradle. A publicação 3.4.0 foi confirmada no Maven Central (https://central.sonatype.com/artifact/com.darkrockstudios/symspellkt/3.4.0), mas o download local falhou por DNS; Gradle/SDK Android continuam indisponíveis. Não houve build Android, lint, benchmark de latência/RAM nem confirmação de compatibilidade do artefato. Nenhum log novo de CI foi fornecido. VERO/Hunspell continuam pendentes.

## 0.1.0-alpha.30 — integração híbrida SymSpellKt

- Integração inicial do SymSpellKt 3.4.0 (Maven Central, licença MIT incluída nos assets). API conferida no código da tag v3.4.0: `SymSpell`, `SpellCheckSettings`, `createDictionaryEntry` e `lookup`. Fonte: https://github.com/Darkrock-Studios/SymSpellKt/tree/v3.4.0 .
- `SymSpellKtAdapter.kt` cria em segundo plano, durante a carga existente, um índice auxiliar de até 12.000 formas normalizadas de frequência medida, comprimento de 4 a 18 e prefixo de 5 caracteres. Não registra texto digitado, não faz chamadas de rede e não altera o dicionário principal. A carga é única por processo, com publicação atômica do dicionário e do adaptador e invalidação do cache.
- `HybridSpellingSearch.kt` consulta o índice apenas quando as regras editoriais, os prefixos e a busca própria de um erro não preencherem as sugestões. A consulta adicional se limita a tokens sem acento explícito, de 6 a 16 letras, e a dois erros. Candidatos são revalidados no índice Uai, com distância, geometria QWERTY, frequência/ranking, exclusão de duplicados e recuperação dos acentos. Se faltarem candidatos, mantém a busca própria para completar as vagas; se o adaptador falhar com exceção ou erro de linkage, desativa-o e mantém o motor Uai. Não captura OOM. A lista limitada pode alterar o ranking de sugestões de dois erros; não há garantia de equivalência integral.
- Mantidos os mecanismos de correção automática, regras de contexto, níveis, desfazer, privacidade, clipboard alpha.29, temas, atualizador, assinatura, SDK 36, workflow único e cinco APKs. Nenhuma nova permissão. VERO/Hunspell ainda não incorporados.
- 38 arquivos Kotlin de produção, 3.247 linhas físicas; serviço IME com 372 linhas. A separação do adaptador evita acoplar as regras linguísticas à biblioteca.

Validação: 130 métodos Kotlin/JVM aprovados (125 anteriores + 5 novos de lógica híbrida), Kotlin 1.9.0/JVM 17 com adaptador JUnit local. Os novos testes verificam recuperação de acentos, descarte de candidatos inválidos/duplicados, fallback, falha na criação/consulta e proteção do fluxo de tokens acentuados/estruturados. Dois testes adicionais com a dependência real foram incluídos para execução no Gradle CI, mas não foram executados localmente: Maven Central inacessível neste ambiente, sem Gradle/SDK Android. A integração real com o artefato, o build, lint e medições de RAM/latência ainda não foram validados. Não alegar ganho de desempenho ou precisão em aparelho sem benchmark.

## 0.1.0-alpha.29 — área de transferência

- Cabeçalho do clipboard em uma linha: voltar, título de até duas linhas, colar atual, guardar atual e limpar. Ícones vetoriais com áreas de toque de 48 dp, cores dos temas e descrições acessíveis; quando o histórico está desativado, só a colagem e o retorno ficam disponíveis.
- Fixar/desafixar por ícone na esquerda de cada cartão; tocar no texto cola. Removido o botão ×. `ClipboardSwipeRow.kt` e `ClipboardSwipeRules.kt` separam a interação Android da política de gestos testável: arraste horizontal em qualquer direção, eixo escolhido após o touch slop, limiar de 35% da largura (mínimo 72 dp), exclusão ao soltar, fundo vermelho durante o arraste, rolagem vertical/gesto cancelado sem exclusão. A ação acessível de dispensar permite excluir sem gesto físico.
- Desfazer a última exclusão por até cinco segundos, limitado ao prazo restante do item recente. Preserva a condição de fixado e a data de captura original, não ultrapassa os limites de entradas nem restaura duplicados/expirados. A limpeza completa requer segundo toque em quatro segundos, cancela o desfazer e preserva a semântica anterior de apagar recentes e fixados. Liberação do painel cancela callbacks e descarta a referência temporária. Captura, privacidade e preferências permanecem inalteradas.
- 36 arquivos Kotlin de produção, 3146 linhas físicas; serviço IME permanece com 372 linhas. SDK 36, assinatura, cinco APKs, workflow e motor ortográfico mantidos. SymSpellKt/VERO ainda não integrados, conforme prioridade visual aprovada.

Validação: 125 métodos Kotlin/JVM aprovados (117 anteriores + 8 novos), Kotlin 1.9.0/JVM 17 com adaptador JUnit local. Novos testes cobrem eixo, limiar, arrastes curtos, retorno, ambas as direções e restauração sem alterar TTL/limites. Não há SDK Android/Gradle local nem logs novos de CI: compilação, lint, renderização, gesto no aparelho, TalkBack, temas e medições continuam pendentes. A revisão visual é estática; nenhum teste instrumentado foi executado.

## 0.1.0-alpha.28 — configurações, atualizador e autocorreção

- Configurações divididas em `SettingsScreens.kt`, `SettingsComponents.kt` e `UpdateComponents.kt`. `MainActivity.kt` passou de 221 para 127 linhas físicas (-42,5%); mantidos textos, opções, chaves de preferências e layout. Altura das teclas continua com atualização ao arrastar, mas grava apenas quando muda o valor inteiro. Coleta do progresso da transferência respeita o ciclo de vida da Activity; o download continua independente da UI.
- Atualizador: a fase PAUSING substitui o sinal de pausa separado. Transição por compare-and-set decide entre pausa e verificação do APK completo, impedindo que uma pausa tardia sobrescreva a verificação. A retomada compara versão, URL/ABI, tamanho e digest. APK de tamanho incorreto é removido antes de retomar; se falhar a reverificação na instalação, tenta remover o APK inválido. Verificações de hash, pacote, versionCode e certificado continuam obrigatórias. A descoberta de releases não substitui mais a identidade da transferência corrente nem reutiliza o release descartado como resultado da busca. A pausa ainda pode aguardar o timeout da leitura de rede.
- Autocorreção: nove formas de acentuação e cinco erros explícitos adicionais (transferencia, dicionario, establidade, entre outros). A regra contextual de `corrigi` → `corrigir` usa o analisador compartilhado de contexto completo, evitando pistas de tokens estruturados ou truncados. Opções, níveis, caixa, undo e proteção de tokens preservados.
- 34 arquivos Kotlin de produção, 2.939 linhas físicas. Serviço IME permanece com 372 linhas. Nenhuma dependência, permissão, identidade de pacote, assinatura, configuração SDK ou workflow alterado.

Validação: 117 métodos Kotlin/JVM aprovados (113 anteriores + 4 novos), Kotlin 1.9.0/JVM 17 com adaptador JUnit local. Novos testes cobrem 14 regras explícitas, opções/caixa, contexto truncado/estruturado, identidade do artefato e decisão de conclusão com pausa. Os testes da transferência são de regras puras, não simulação de rede/corrida real. Sem SDK Android, Gradle ou logs de CI locais; Compose e integração do atualizador revisados estaticamente, não compilados. Build, lint, assinatura, download/pausa/retomada reais, corpus ampliado e medições de RAM/latência no aparelho pendentes.

## 0.1.0-alpha.27 — páginas de teclas, clipboard e edição segura

- `KeyboardPages.kt` passa a concentrar renderização das páginas alfabética, numérica, símbolos e emojis, atualização visual de maiúsculas, prévia, acentos e repetição de apagar. O serviço conserva a seleção da página, o estado de caixa e as operações de editor. Cancelamento dos gestos e popups ao mudar de sessão ou reconstruir a interface; ações de teclas e popups verificam a sessão ativa e a vinculação da View. Sem mudança intencional de layout, pesos, rótulos ou intervalos de repetição.
- `ClipboardPanel.kt` concentra somente a interface e o temporizador visual de expiração. O listener de captura continua no serviço, independente do painel e da visibilidade do teclado. A lista é reconstruída apenas quando o estado habilitado ou as entradas mudam; renovação de prazo sem alteração visual apenas reagenda a expiração. Liberação do painel cancela callbacks e descarta referências ao snapshot. Botões antigos e painel oculto não devem aceitar operações no editor. Mantidos histórico opt-in, limites, fixados, filtros sensíveis e colagem explícita.
- Exclusão de caracteres: quando `deleteSurroundingTextInCodePoints` é recusado, lê até dois elementos UTF-16 para evitar dividir pares substitutos (como emoji simples). Usa evento de apagar se o editor não expõe texto suficiente ou recusa a exclusão alternativa. Campos privados continuam sem leitura. Não é segmentação completa de grafemas, como emojis compostos.
- Autocorreção e sugestões compartilham a proteção à direita; aspas de fechamento, reticências e dois-pontos delimitados permitem correção, enquanto sufixos estruturados reconhecidos continuam protegidos. Sete erros explícitos novos: `correçao`, `sugestaoes`, `tecllado`, `desenvolvimetno`, `aplicaitvo`, `autocoreção`, `comfiguração`. Preservados opções, caixa, undo e política conservadora. A proteção é heurística.
- 31 arquivos Kotlin de produção, 2.855 linhas físicas. UaiImeService: 542 → 372 linhas (-31,4% nesta rodada). Nenhuma dependência, recurso, permissão, identidade de pacote, assinatura, configuração SDK ou workflow foi alterado.

Validação: 113 métodos Kotlin/JVM aprovados (108 anteriores + 5 novos), via Kotlin 1.9.0/JVM 17 com adaptador JUnit local. Os novos testes cobrem fallback de exclusão Unicode, rejeição de exclusão, início do texto, pontuação/aspas e sete erros explícitos. A extração de interface foi revisada estaticamente; sem SDK Android/Gradle local nem logs de CI, não foi possível compilar o app, executar lint, medir RAM/latência, validar assinatura ou testar a interface no aparelho. O workflow existente continua responsável pela geração de cinco APKs.

## 0.1.0-alpha.26 — estabilidade, memória e precisão de edição

- A fila de sugestões mantém uma consulta em execução, uma pendente e no máximo uma entrega agendada para a interface; invalidar/fechar elimina os dados pendentes. O serviço cancela apenas seus callbacks próprios durante a troca de editor, evitando deixar a entrega do worker bloqueada.
- O dicionário ampliado é carregado com sucesso apenas uma vez por processo, em thread de fundo; falhas permitem nova tentativa. O bloqueio de carregamento é separado do cache de sugestões. A base editorial de contingência continua disponível.
- Sugestões e autocorreção respeitam os tipos de editor de texto livre, as flags de privacidade, NO_SUGGESTIONS e AUTO_COMPLETE. A aceitação de sugestão revalida seleção, prefixo e até 24 caracteres à direita. URLs, identificadores, hashtags, números e sufixos estruturados não são substituídos quando reconhecidos; aspas e pontuação comuns continuam aceitas. A proteção é heurística, não uma análise completa de URLs em texto livre.
- Adicionadas nove grafias de erro explícitas (por exemplo digtiar, aplicatvio, travallho, tecldao, desenvolvimneto), preservando níveis, opções, caixa e reversão. Não foi adicionado modelo externo nem histórico de digitação.
- Repetição de apagar interrompida ao esconder o teclado, trocar editor, reconstruir a interface ou destruir o serviço; popups fechados nesses pontos. Linhas do painel do clipboard removidas no fim da sessão, sem apagar o histórico autorizado; listener de captura permanece ligado ao serviço conforme a configuração anterior.
- Extraídos `KeyboardViews.kt`, `KeyboardToolbar.kt` e `SuggestionStrip.kt`; `LexiconLoadGate.kt` coordena a carga do dicionário. UaiImeService: 576 → 542 linhas físicas; 29 arquivos Kotlin de produção, 2.762 linhas físicas. Não houve mudança intencional no design, no atualizador, nas permissões, assinatura, SDK ou workflow de cinco APKs.

Validação: 108 métodos de teste Kotlin/JVM (99 anteriores + 9 novos), todos aprovados com Kotlin 1.9.0/JVM target 17 e adaptador JUnit local. O teste de fila simulou 1.000 resultados enquanto a UI estava parada e verificou uma única entrega com o resultado mais recente; teste de carga concorrente com 16 chamadas verificou uma única carga bem-sucedida. São testes de lógica, não medições de RAM/latência no Android. Não há logs de CI da alpha.25 anexados, nem SDK/Gradle Android no ambiente local; build, lint, assinatura dos APKs, integração Android, corpus completo e teste no aparelho continuam pendentes. A parte Android extraída após os testes foi revisada estaticamente, mas não compilada. O workflow permanece responsável pela validação oficial.

## 0.1.0-alpha.25
- Refatoração do motor: `LexiconIndex.kt` (vocabulário/importação/índice), `WordForms.kt` (normalização), `SuggestionRanking.kt` (ranking), `SpellingSearch.kt` (busca ortográfica e proximidade QWERTY). `KeyboardLogic.kt` conserva API, cache, troca do índice e composição das sugestões.
- 99 métodos Kotlin/JVM anteriores aprovados via adaptador JUnit local; 7.438 entradas comparadas com a alpha.24, sem divergência nas sugestões diretas e contextuais da base editorial. KeyboardLogic: 509 → 214 linhas físicas. 25 arquivos Kotlin de produção, 2.643 linhas físicas.
- SDK 36, assinatura, cinco variantes de APK, workflow, atualizador, clipboard e autocorreção preservados. Nenhuma nova permissão. Build Android, lint, corpus completo e validação no aparelho pendentes. Documento `CONTINUIDADE.md` incluído.

## 0.1.0-alpha.24
- Refatoração do fluxo de digitação: `TypingController.kt` concentra seleção, inserção, exclusão, autocorreção e desfazer, validação de sugestões e colagem; `AndroidEditorPort.kt` adapta um InputConnection por operação, sem reter a conexão entre eventos. O serviço mantém a interface, ciclo de vida, opções e política de privacidade.
- Aceitação de sugestões atualiza o cursor previsto e tenta recuperar o prefixo removido quando o editor rejeita a inserção. Colagem e troca de campo invalidam o estado de desfazer conforme a operação. Exclusão privada continua sem leitura do texto e exclusão Unicode aguarda confirmação da seleção.
- 99 métodos Kotlin/JVM aprovados via adaptador JUnit local (88 anteriores e 11 novos com editor simulado). UaiImeService: 669 → 576 linhas físicas; 21 arquivos Kotlin de produção, 2.585 linhas físicas. Build Android, lint e integração com editores reais pendentes. SDK 36, workflow de cinco APKs, assinatura, dicionário, atualizador, área de transferência e permissões preservados.

## 0.1.0-alpha.23
- Política compartilhada `CorrectionContext.kt` para reduzir falsos positivos de acentuação contextual, concordância e omissão: pistas completas, sujeitos precedidos de preposição ou conjunção, pronomes de objeto com advérbios, proteção de contexto truncado e identificadores. Permite correção antes de ponto final existente sem aceitar extensões/domínios como pontuação.
- 88 métodos Kotlin/JVM aprovados via adaptador JUnit local (6 novos). Build Android e testes no aparelho pendentes. SDK 36, assinatura, cinco APKs, atualizador, área de transferência e permissões preservados.

## 0.1.0-alpha.22
- Regras locais de palavras omitidas em `PhraseCorrection.kt`: preposições em construções selecionadas e inserção de `é` em finais de frase reconhecidos. Somente a palavra final é substituída; sem reescrita geral de frases. Respeita os níveis Equilibrado/Agressivo, opções de ortografia e acentos e mecanismo de desfazer.
- 82 métodos Kotlin/JVM aprovados via adaptador JUnit local (7 novos). Compilação Android e integração real pendentes. SDK 36, assinatura, workflow de cinco APKs, atualizador e área de transferência preservados; nenhuma nova permissão.

## 0.1.0-alpha.21
- Histórico opcional acompanha a vida do serviço IME, inclusive com janela oculta, desde que Uai seja teclado padrão, atalho/histórico habilitados e editor não privado. Recuperação do clip atual ao abrir teclado/painel, com timestamp de cópia, expiração de uma hora e deduplicação durante a vida do processo. Sem novas permissões; não recupera todos os clips se o Android encerrar o serviço.
- Regras locais de concordância verbal e nominal em `AgreementCorrection.kt`, para pistas imediatamente anteriores à palavra, com opções de ortografia, acentuação, nível de correção e desfazer preservadas. Não é revisão gramatical integral.
- Política de captura isolada em `ClipboardCaptureRules.kt`. 75 métodos Kotlin/JVM passaram via adaptador JUnit local (9 novos); build Android, lint e teste real do monitoramento pendentes. SDK 36, assinatura permanente, cinco APKs e atualizador preservados.

## 0.1.0-alpha.20
- Regras locais para acentos dependentes do contexto: `esta/está`, `tem/têm`, `vem/vêm`, `e/é`, `pais/país`, `avo/avó/avô` e substantivos selecionados; `estao` recebe acento diretamente. Preserva usos sem acento quando a regra não reconhece contexto confiável. Não reescreve palavras anteriores nem frases inteiras; o texto futuro pode alterar a interpretação.
- Política contextual extraída em `ContextualCorrection.kt`, com normalização de acentos, limites de contexto, uso do separador e leitura de até 24 caracteres à direita. Regras respeitam as opções de autocorreção e acentuação e o mecanismo de desfazer existente.
- 66 métodos Kotlin/JVM aprovados com adaptador JUnit local (6 novos); build Android e teste de integração no aparelho pendentes. SDK 36, assinatura, cinco APKs, atualizador e permissões preservados.

## 0.1.0-alpha.19
- Autocorreção habilitada por padrão, opções independentes de acentos/ortografia e três níveis (Conservador, Equilibrado, Agressivo). Atua ao finalizar palavra com espaço, pontuação ou Enter; não completa prefixos automaticamente nem reescreve frases.
- Regras locais de acentos, grafias comuns, abreviações selecionadas e contextos pontuais. Correção por frequência e uma edição usa somente candidatos já calculados para o contexto atual; dicionário com acento único consultado por índice. Preserva formas ambíguas, campos privados e estruturados, seleção e texto à direita do cursor quando detectados.
- Desfazer imediatamente com apagar, restaurando original sem separador; próximo separador preserva original se o editor mantiver a seleção/contexto. Estado somente em RAM e invalidado na troca de campo ou movimento. Integração depende do editor e requer teste Android.
- 60 métodos Kotlin/JVM aprovados com adaptador JUnit local (9 novos); build Android e testes no aparelho pendentes. SDK 36, assinatura, workflow de cinco APKs, atualizador e área de transferência preservados. Nenhuma nova permissão.

## 0.1.0-alpha.18
- Sugestões após vírgula, ponto e vírgula e dois-pontos com regras locais de continuidade. Pontos finais, exclamações, interrogações e quebras de linha reiniciam o contexto. Não propõe uma nova palavra imediatamente após símbolos ou números sem separador.
- Aceitação manual respeita espaços e sinais de pontuação já existentes à direita do cursor, sem inserir espaço redundante. Revalidação do contexto e seleção preservadas. Atualização de maiúsculas ao apagar e retornar às letras, respeitando as flags do editor e Caps Lock.
- Extração das regras de contexto e espaçamento para `EditorTextRules.kt`, independente de Android. 51 métodos de teste Kotlin/JVM aprovados (45 anteriores e 6 novos), via adaptador JUnit local. Build Android e teste de integração no aparelho pendentes.
- SDK 36, cinco APKs, assinatura, workflow, atualizador e área de transferência preservados. Nenhuma nova permissão.

## 0.1.0-alpha.17
- Refinamento da classificação de sugestões: grafias raras do corpus (contagem inferior a 1.000) ou seus prefixos não bloqueiam uma correção próxima de uma edição, desde que a alternativa tenha contagem de pelo menos 1.000 e frequência 20 vezes superior à maior contagem dos prefixos encontrados. Busca limitada a 5–20 letras sem acento explícito, sem regra editorial prioritária nem correspondência com vocabulário editorial. A correção ocupa apenas uma vaga de sugestão; original intacto e aceitação manual.
- Completações de dicionário e contexto respeitam acentos digitados explicitamente; normalização NFC evita duplicar grafias equivalentes e mantém maiúsculas mesmo com acentos combinantes. As regras explícitas e correções ortográficas existentes permanecem.
- 45 métodos de teste Kotlin/JVM aprovados em execução local com adaptador JUnit, incluindo cinco novos casos. Frequências nos testes são sintéticas; limiares heurísticos não medem precisão no corpus real nem no aparelho.
- SDK 36, workflow de cinco APKs, assinatura, atualizador, clipboard, processamento em segundo plano e permissões preservados. Build Android completo e testes em aparelho pendentes.

## 0.1.0-alpha.16
- Motor de sugestões executado em uma única thread dedicada; fila limitada a uma consulta pendente, substituída pela mais recente. Resultados obsoletos são descartados antes de serem exibidos. A leitura e substituição de texto do editor continuam na thread principal e são revalidadas no toque.
- Índice imutável capturado por consulta, pesquisa fora do bloqueio do cache LRU e geração de cache invalidada ao trocar editor, fechar teclado ou substituir dicionário. Consultas antigas não restauram entradas apagadas. Reutilização da expressão regular de contexto.
- 40 métodos de teste Kotlin/JVM aprovados com adaptador JUnit local, incluindo seis novos testes de fila, invalidação, recuperação de falha e cache. Simulação de 1.000 solicitações pendentes executa apenas a última. Build Android, latência, uso de memória e testes no aparelho pendentes.
- SDK 36, cinco APKs, assinatura, área de transferência, atualizador e regras linguísticas preservados. Nenhuma nova permissão ou recurso visual.

## 0.1.0-alpha.15
- Correção aproximada de uma e duas edições passa a considerar a proximidade das letras no QWERTY, com matriz de custos pré-calculada e combinação com a posição no ranking de frequência. Trocas adjacentes e transposições recebem menor penalidade que substituições distantes; a frequência ainda pode prevalecer. A palavra original, prefixos, acentos, exceções e aceitação manual conservam a prioridade.
- Busca de duas edições mantém o limite de 12.000 grupos e os limites de comprimento; usa custo composto para preservar a distância de edição como critério primário. Sem captura de coordenadas de toque nem histórico de digitação.
- 34 métodos Kotlin/JVM aprovados (30 anteriores e 4 novos). Em uma execução comparativa de 1.000 consultas sintéticas sem cache (50.782 entradas), alpha.14 mediana 1,627 ms / p95 2,222 ms; alpha.15 mediana 1,003 ms / p95 1,369 ms. Medição isolada, sujeita a variação da JVM, não comprova latência no Android.
- Área de transferência, atualizador, cinco variantes de APK, SDK 36, assinatura, workflow e permissões preservados. Build Android completo e testes no aparelho pendentes.

## 0.1.0-alpha.14
- Barra de ferramentas configurável em Aparência: seletor de teclado, área de transferência e configurações. Painel usa a mesma altura das teclas e respeita insets existentes; ícone ao lado da engrenagem.
- Colagem do conteúdo atual pelo editor, histórico opcional (desativado por padrão), captura somente com IME visível em editor não privado, ação explícita Guardar atual, até 20 recentes em RAM com expiração de uma hora e até 10 fixados no armazenamento privado. Limite de 4.096 caracteres por texto. Exclusão individual e limpeza total com confirmação; não apaga o clipboard do sistema.
- Ignora conteúdo sinalizado como sensível pelo Android e itens URI/Intent; oculta painel e interrompe captura em campos privados. Não envia conteúdo à rede. Fixados não têm criptografia adicional; desative o histórico para limpar todos os textos guardados pelo teclado.
- 30 métodos Kotlin/JVM aprovados (23 anteriores e 7 novos, instâncias isoladas com adaptador local JUnit). Build Android e teste do painel em dispositivo pendentes. Motor de sugestões, atualizador, cinco APKs, SDK 36, assinatura e permissões preservados.

## 0.1.0-alpha.13
- Correção aproximada de até duas edições (inserção, remoção, substituição e transposição adjacente via Optimal String Alignment), depois das sugestões por prefixo, acento, exceções e uma edição. A palavra original continua disponível; aceitação manual.
- Busca de duas edições restrita a palavras desconhecidas de 6 a 16 letras, com limite de 12.000 grupos de prefixo por consulta. Reutiliza o índice ordenado e linhas de distância por profundidade, sem criar índice de todas as variações. Ranking por frequência, deduplicação normalizada e cache preservados. A busca pode omitir candidatos ao atingir o limite ou se a barra estiver preenchida.
- 23 métodos de teste Kotlin/JVM aprovados com adaptador JUnit local. Em 1.000 consultas sintéticas de dois erros, sem cache e após aquecimento, com 50.782 entradas: mediana 1,557 ms, p95 2,096 ms; não mede latência Android. Build completo e testes no aparelho pendentes.
- SDK 36, assinatura, atualizador e workflow dos cinco APKs preservados. Nenhuma função ou permissão adicional.

## 0.1.0-alpha.12
- Base contextual editorial ampliada de 48 para 297 regras (249 novas), incluindo conversas cotidianas, expressões, trabalho e tecnologia.
- Reconhecimento de contextos sem acento quando a chave normalizada não é ambígua; grafia exata tem prioridade. Ao digitar um prefixo, busca primeiro combinações de duas palavras e depois alternativas da última palavra, sem duplicação.
- Mantém prioridade de correções editoriais e acentos, palavra original e aceitação manual. Não armazena histórico, não usa API e não adiciona permissões.
- 20 métodos de teste Kotlin/JVM aprovados com adaptador JUnit local. Build Android e desempenho no aparelho pendentes. SDK 36, assinatura, atualizador e workflow dos cinco APKs preservados.

## 0.1.0-alpha.11
- Sugestões contextuais locais com até duas palavras anteriores e complementos por prefixo; correção ortográfica, acentos, texto original e aceitação manual preservados.
- Contexto limitado ao trecho atual do editor, sem histórico ou transmissão; revalidação no toque e proteções de campos privados mantidas.
- Gradle configurado para APKs ARM 32/64 bits, x86 32/64 bits e universal; validação dos cinco APKs, dicionário, identidade, versão e assinaturas antes da publicação direta no GitHub.
- Atualizador seleciona a arquitetura compatível e usa o universal como alternativa; nome universal legado preservado. SDK 36, assinatura e permissões inalterados.
- 17 métodos de teste Kotlin/JVM passaram com adaptador local JUnit; teste sintético do empacotamento aprovado. Build Android e validação no dispositivo pendentes.

## 0.1.0-alpha.10
- Correções locais por frequência para uma letra faltante, duplicada, trocada ou invertida; busca limitada por comprimento e somente quando sobra espaço na barra.
- Abreviações e grafias comuns com alternativas manuais, inclusive expressões de mais de uma palavra. Palavra digitada, acentos, caixa e proteção contra substituições indevidas preservados.
- Cache, índice de prefixos e dicionário da alpha.8 mantidos. Atualizador da alpha.9, SDK 36, permissões, assinatura e workflow inalterados.
- 13 métodos de teste Kotlin/JVM passaram em execução isolada com adaptador local JUnit; build Android e teste em aparelho pendentes.

## 0.1.0-alpha.9
- Atualizador interno com popup compacto, progresso, MB, velocidade, pausa/retomada, download automático opcional e instalação confirmada pelo Android.
- Arquivo parcial privado persistente, retomada HTTP Range validada, recuperação após falha, espaço disponível, SHA-256 e conferência de pacote, versão e assinatura. Nenhuma instalação silenciosa.
- Reintroduzida permissão de instalação de APKs e FileProvider limitado ao diretório verificado. Play Protect permanece ativo. Download continua enquanto o processo estiver vivo; retomada manual após encerramento.
- Dicionário e desempenho da alpha.8 preservados; SDK 36, assinatura e workflow mantidos. Build Android e teste em aparelho pendentes.

## 0.1.0-alpha.8
- Integração de dicionário de frequência pt-BR com fonte, revisão e integridade fixadas; geração automática durante o workflow e verificação do asset no APK.
- Ordenação por frequência observada em legendas, com prioridade para acentos e preservação do vocabulário anterior; índice carregado em thread de trabalho, cache invalidado ao concluir.
- Sem funções novas, permissões adicionais ou alterações de interface. SDK 36, Secrets e assinatura preservados.
- Base integral não incluída no ZIP-fonte; compilação completa e testes no aparelho pendentes.

## 0.1.0-alpha.7
- Motor local indexado por prefixo normalizado com cache LRU limitado a 128 consultas; ordem das sugestões preservada em 8.151 entradas de teste comparativo.
- Reutilização das células de sugestão, das teclas ao mudar caixa e da janela de prévia; agrupamento de atualizações em 12 ms e revalidação do editor ao aceitar sugestões.
- Limpeza de cache e callbacks ao finalizar entrada; nenhuma nova permissão, função ou alteração de vocabulário. SDK 36, assinatura, workflow e correções anteriores preservados.
- Testes Kotlin/JVM locais concluídos; compilação Android e validação no aparelho pendentes.

## 0.1.0-alpha.6
- Corrigida a colisão entre InputMethodService.Insets e androidx.core.graphics.Insets com alias explícito AndroidXInsets e tipo declarado.
- Preservados os insets dinâmicos, SDK 36, assinatura, permissões e workflow.
- Incrementadas as versões Gradle e version.properties.

## 0.1.0-alpha.5
- Corrigidas as duas referências `Insets.NONE` não resolvidas no log do build 4, usando `Insets.of(0, 0, 0, 0)` da API AndroidX.
- Mantido o tratamento de margens da navegação introduzido na alpha.4, assim como as permissões reduzidas, a assinatura permanente e o workflow.
- Versões Gradle e version.properties incrementadas em conjunto.

## 0.1.0-alpha.4
- Margens dinâmicas da barra de navegação na view IME, preservadas durante a reconstrução do teclado; consumo de padding do Scaffold na tela de configuração.
- Removida a permissão de instalação de APKs e o FileProvider de atualização. Verificação automática preservada; instalação passa pela página oficial do release. Não garante a remoção de alertas do Play Protect.
- Versão literal no Gradle para leitores externos, com verificação de consistência com version.properties. Repositório de atualização alinhado a drilemoz/UaiTeclado, conforme captura.
- SDK 36, pacote, assinatura e workflow de release preservados.

## 0.1.0-alpha.3
- Vocabulário local português ampliado, com busca tolerante a acentos e sugestões de correção de acentos sem substituição automática.
- Preservação da capitalização digitada (incluindo maiúsculas completas), proteção contra substituição de prefixos desatualizados, seleção ativa e palavras truncadas.
- Ajustes de digitação atualizados, testes unitários ampliados; sem coleta de texto ou novas permissões.
- SDK 36, workflow e assinatura da alpha.2 preservados.

## 0.1.0-alpha.2
- Corrigida a falha do GitHub Actions ao tentar instalar o pacote obsoleto `tools`.
- Runner Ubuntu 26.04 fixado; SDK 36 e Build Tools 36.0.0 reaproveitados, com instalação seletiva quando ausentes.
- Ações de checkout, Java e Gradle atualizadas; JDK 17, Gradle 8.13 e AGP 8.13.2 preservados.
- Assinatura permanente, publicação direta do APK e atualizador mantidos.

## 0.1.0-alpha.1
- Teclado QWERTY inspirado no iPhone, com temas claro, escuro e automático.
- Teclas arredondadas, ampliação ao toque, acentuação, símbolos e painel inicial de emojis.
- Sugestões por prefixo com dicionário local básico, sem histórico de digitação.
- Configuração em Material 3, ajuste de altura, som e vibração.
- Atualização pelo GitHub com download direto, SHA-256, verificação de pacote e assinatura.

- Identidade inicial alterada para Uai Teclados, incluindo pacote Android, repositório, APK e atualizador.
