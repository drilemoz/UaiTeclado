# Uai Teclados — 0.1.0-alpha.12

Teclado Android em Kotlin (InputMethodService), configurações Jetpack Compose/Material 3, SDK 36, min SDK 26. O teclado usa Views nativas para reduzir dependências e evitar problemas de ciclo de vida do Compose no serviço IME.

## Publicação
1. Extraia o ZIP do código-fonte e envie os arquivos à raiz do repositório público `drilemoz/UaiTeclado` (inclusive `.github`).
2. Execute `bash scripts/gerar-assinatura.sh` uma única vez em uma máquina privada com JDK e Python 3. Guarde o JKS e os secrets em backup seguro. Nunca envie esses arquivos ao GitHub. Os arquivos `secrets.example.*` são apenas modelos.
3. No GitHub, Settings > Secrets and variables > Actions > New repository secret, cadastre os quatro valores dos secrets locais.
4. Execute Actions > Android APK Release > Run workflow. O workflow também roda em alterações relevantes na main/master. Ele usa Ubuntu 26.04, provisiona Gradle 8.13, verifica o SDK 36 e Build Tools 36.0.0 já instalados (instala apenas os componentes faltantes), roda testes e lint, compila, valida a assinatura e publica diretamente cinco APKs no Release (sem artifact ZIP). Uma versão já publicada não é sobrescrita; incremente versionName e versionCode em `version.properties` e nos valores literais em `app/build.gradle.kts` (o Gradle verifica a concordância).
5. Baixe o APK do Release, instale, abra o aplicativo, habilite e selecione o teclado.

## Compilação local
JDK 17, Android SDK 36 e Gradle 8.13 instalados: `gradle :app:assembleDebug :app:testDebugUnitTest`. O workflow provisiona o Gradle diretamente; esta entrega não inclui o binário do Gradle Wrapper. Para releases locais, configure SIGNING_KEYSTORE_PATH, KEYSTORE_PASSWORD, KEY_ALIAS e KEY_PASSWORD.

## Atualizações
O app consulta releases públicas (inclusive alpha) a cada 120 segundos em primeiro plano, sem token. Escolhe o APK pela ordem de ABIs suportadas do Android, com fallback para o universal. Exige nome e URL exatos do APK compatível, tamanho de até 100 MiB e SHA-256 do asset do GitHub. O download é interno, manual por padrão; a opção automática pode ser ativada nos ajustes. O popup mostra tamanho, percentual, velocidade e estado, e pode ser minimizado. A tela de atualizações permite pausar, retomar, excluir (desativa o download automático para evitar reinício imediato) e instalar. O arquivo parcial e a identidade do release persistem em armazenamento privado. A retomada exige HTTP 206 com Content-Range exato; se o servidor responder 200, o download recomeça. Se a rede falhar, o arquivo parcial é mantido. O trabalho continua enquanto o processo estiver vivo, inclusive ao fechar o popup; o Android pode encerrar o processo em segundo plano. Nesse caso, retome manualmente quando reabrir o aplicativo. Não há serviço de primeiro plano, instalação silenciosa ou reinício automático após morte do processo.

## Segurança e Play Protect
A permissão REQUEST_INSTALL_PACKAGES foi restaurada para solicitar a instalação por confirmação do usuário. O APK é validado por tamanho, SHA-256, pacote, versionName, versionCode e certificados iguais aos da instalação atual. O FileProvider é privado e expõe somente o diretório de APK verificado; a instalação continua sob controle do Android. Esta permissão pode influenciar a análise do Play Protect; não desative a proteção. Se houver classificação incorreta, use https://developers.google.com/android/play-protect/warning-dev-guidance. Preserve a mesma assinatura permanente. O código exato do atualizador do Uai Cortes não estava disponível; esta é uma implementação independente do fluxo solicitado, baseada na alpha.8 e na validação que existia na alpha.3.

Teste em aparelho: verifique release novo, pause no meio, feche popup, retome, interrompa rede, reabra o app após encerramento do processo, confira recomeço se HTTP 200, recuse APK inválido, teste autorização de instalação e confirme no instalador Android. A primeira instalação da alpha.9 precisa ser feita a partir do release publicado; versões anteriores não contêm o novo atualizador.

## Teste da área de navegação
Em Android 15/16, abra o teclado em um editor com navegação por três botões e por gestos, alterne letras, símbolos e emojis, e gire a tela. Confirme que a última linha e os ícones não ficam atrás da barra e que não há espaço duplicado. O padding utiliza os insets recebidos pela própria view IME, sem somar o inset do teclado do app hospedeiro.

## Alpha.12 — expansão contextual

- `ContextWords.kt` contém 297 regras editoriais de português brasileiro (antes 48), cada uma com três possíveis continuidades. São regras manuais, não probabilidades treinadas em corpus de frases.
- Exemplos: `preciso de` → ajuda, tempo, dinheiro; `fim de` → semana, ano, mês; `café da` → manhã, tarde, padaria; `estou com` → fome, sono, dúvida.
- Contextos sem acento são reconhecidos por chaves normalizadas únicas quando não existe correspondência exata. Para prefixos, considera primeiro o contexto de duas palavras e depois o de uma palavra; preserva correções explícitas e acentos, sem substituir automaticamente.
- 20 métodos de teste Kotlin/JVM aprovados com adaptador local de asserções JUnit. Build Android e medição no aparelho pendentes. Atualizador, cinco APKs, workflow e assinatura não foram alterados.

## Alpha.11 — contexto local e APKs por arquitetura

- Sugestões por até duas palavras anteriores: regras editoriais de combinações frequentes, não um modelo treinado em corpus de frases. O contexto vem de até 96 caracteres antes do cursor, sem armazenamento ou transmissão. Mantém correções de ortografia e acentos e não substitui automaticamente. Contexto e prefixo são revalidados ao tocar na sugestão; troca de editor e campos privados mantêm as proteções anteriores.
- O Gradle gera cinco APKs independentes: universal (`UaiTeclados-v<VERSÃO>.apk`), `-armeabi-v7a.apk` (ARM 32 bits), `-arm64-v8a.apk` (ARM 64 bits), `-x86.apk` (Intel 32 bits), `-x86_64.apk` (Intel 64 bits). O nome universal anterior preserva a atualização das instalações antigas. Todos usam a mesma identidade, assinatura e versionCode, adequados para distribuição direta pelo GitHub, não publicação de múltiplos APKs no Google Play.
- O script `scripts/preparar-apks.py` usa o metadado de saída do AGP e exige as cinco variantes, verifica versões, dicionário e bibliotecas por ABI. O workflow verifica a assinatura de cada APK antes de publicar. Como o app é predominantemente Kotlin/Compose, não há promessa de economia de tamanho ou aumento de velocidade por ABI; o efeito depende das bibliotecas nativas presentes no build.
- O atualizador escolhe a primeira variante válida conforme `Build.SUPPORTED_ABIS`, ou o universal; continua exigindo SHA-256, pacote, versão e assinatura. Instalação confirmada pelo Android. Mesmos quatro Secrets e SDK 36.
- Validação local: 17 métodos Kotlin/JVM com adaptador JUnit, mais testes sintéticos do empacotamento. Compilação AGP, publicação, testes reais dos APKs e desempenho no dispositivo continuam pendentes.

## Correção ortográfica local (alpha.10)
- Expansões editoriais de abreviações e erros comuns do português brasileiro, inclusive expressões com espaços (vc → você, tbm → também, concerteza → com certeza).
- Busca de candidatos a uma edição de distância (inserção, remoção, substituição e transposição adjacente) para palavras normalizadas de 4 a 20 letras, somente quando não há correspondência exata normalizada e sobram vagas na barra. Consultas binárias ao índice já existente, classificação por frequência e cache LRU mantido; sem índice adicional ou busca recursiva.
- A palavra digitada permanece na primeira célula; sugestões de prefixo e acentos continuam disponíveis; a correção editorial tem prioridade. Nenhuma substituição automática, alteração de permissões ou transmissão de texto.
- A base de frequência não é um léxico ortográfico revisado: erros já presentes no corpus podem limitar a busca aproximada. Não há correção genérica de duas ou mais edições nesta versão.
- Validação local em Kotlin/JVM: 13 métodos de teste do projeto executados com adaptador local de asserções JUnit, inclusive regressões de atualização e dicionário. Medição de 2.000 consultas com cache limpo e JVM aquecida, índice sintético de 50.783 entradas: mediana 0,056 ms, p95 0,140 ms. Não representa a latência do IME no Android nem a base real do corpus. Gradle/SDK Android indisponíveis neste ambiente; build e testes no aparelho pendentes.
- Teste no aparelho: digite vc, tbm, menssagem, mensgem, mensgaem, mensagwm, coracoa e concerteza; confira as alternativas e aceite manualmente. Teste maiúsculas, cursor no meio de uma palavra, senhas e seleção de texto.

## Dicionário por frequência (alpha.8)

- Base FrequencyWords pt_br (OpenSubtitles 2018), revisão fixa `525f9b560de45753a5ea01069454e72e9aa541c6`, licenciada CC BY-SA 4.0. A lista original tem 50.000 registros; 49.919 passam pelo filtro de caracteres, comprimento e duplicatas na inspeção da fonte. Não é um dicionário ortográfico revisado: pode conter nomes, estrangeirismos e grafias informais.
- O GitHub Actions executa `python3 scripts/preparar-dicionario.py` antes da compilação, confere o SHA-1 do objeto Git e valida a quantidade, gera `app/src/main/assets/lexicon/pt_br.tsv` e verifica se o APK contém o arquivo exato. Não há download no dispositivo. O arquivo integral não está no ZIP-fonte; é obtido durante o build. Para build local, execute o mesmo script (ou use `--source` com a cópia original exata). Sem o asset, a versão usa o vocabulário básico anterior.
- Carregamento do dicionário em thread de trabalho; o índice anterior fica disponível enquanto carrega. Frequências reais ordenam as alternativas de prefixo, mantendo prioridade para correspondências exatas e correções de acento. O vocabulário editorial anterior é preservado como complemento. Cache é invalidado na troca de índice. Sem autocorreção, novos recursos ou permissões.
- Créditos e licença da base em `app/src/main/assets/lexicon/NOTICE.txt` (incluído no APK).
- A preparação integral e a compilação Android ainda precisam ser verificadas no GitHub Actions. Os testes locais usam amostras e uma base sintética de grande volume, não o arquivo integral.

## Otimização de digitação (alpha.7)
- Índice por prefixo normalizado, ranking editorial preservado e seleção dos dois melhores candidatos sem ordenar a lista de resultados. Cache LRU de 128 consultas, em memória apenas, limpo ao iniciar/encerrar a sessão de entrada. A pesquisa continua na thread do IME; não há tarefas de rede ou escrita em disco para sugestões.
- Agrupamento de chamadas de atualização com janela de 12 ms, sem adiamento indefinido; três células da barra reutilizadas e revalidação do editor ao aceitar uma sugestão. Mudanças de caixa atualizam apenas os rótulos e a ação de cada letra consulta a caixa vigente.
- Prévia de tecla reutilizada; libera popups e callbacks quando o teclado termina a sessão. Sem novas permissões, recursos ou vocabulário.
- Validação local: Kotlin/JVM, 8.151 entradas comparadas com alpha.6 (prefixos, variantes de caixa e acento), resultados idênticos; limite e limpeza do cache verificados. Teste comparativo aquecido, 12.500 consultas repetidas, mediana de três rodadas: alpha.6 83,33 ms; alpha.7 1,19 ms. Mede somente motor em JVM de desktop, não latência Android nem busca fria. Build Android, lint e testes no aparelho pendentes.
- Teste no aparelho: digitar rapidamente, apagar mantendo pressionado, trocar maiúsculas/acentos/símbolos, conferir prévia, tocar sugestões durante digitação rápida, mover cursor, selecionar texto, alternar editores e senhas e reabrir o teclado. Conferir também navegação por gestos e três botões.

## Limitações da alpha
Sugestões por prefixo com vocabulário ampliado, busca tolerante a acentos, correções manuais e opções de capitalização (não autocorreção); emojis em painel inicial; sem histórico de clipboard, voz, swipe, dicionário personalizado ou modo de uma mão. O teclado não registra nem transmite texto. O serviço usa um pequeno trecho antes do cursor e verifica o caractere seguinte e a seleção para sugestões, exceto em campos de senha ou sem aprendizado. A interface é inspirada no iOS, não uma cópia exata; precisa de teste em dispositivo para validar insets, popups e compatibilidade com editores.

## Identidade e assinatura

Aplicativo: Uai Teclados. Pacote: `com.alsistemas.uaiteclados`. Repositório previsto: `drilemoz/UaiTeclado`. Preserve os quatro Secrets já gerados; o alias interno da chave continua `uai-keyboard` por compatibilidade. Caso tenha instalado uma compilação com o pacote antigo, o Android reconhecerá este pacote como outro aplicativo.
