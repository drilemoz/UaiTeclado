# Uai Teclados — 0.1.0-alpha.8

Teclado Android em Kotlin (InputMethodService), configurações Jetpack Compose/Material 3, SDK 36, min SDK 26. O teclado usa Views nativas para reduzir dependências e evitar problemas de ciclo de vida do Compose no serviço IME.

## Publicação
1. Extraia o ZIP do código-fonte e envie os arquivos à raiz do repositório público `drilemoz/UaiTeclado` (inclusive `.github`).
2. Execute `bash scripts/gerar-assinatura.sh` uma única vez em uma máquina privada com JDK e Python 3. Guarde o JKS e os secrets em backup seguro. Nunca envie esses arquivos ao GitHub. Os arquivos `secrets.example.*` são apenas modelos.
3. No GitHub, Settings > Secrets and variables > Actions > New repository secret, cadastre os quatro valores dos secrets locais.
4. Execute Actions > Android APK Release > Run workflow. O workflow também roda em alterações relevantes na main/master. Ele usa Ubuntu 26.04, provisiona Gradle 8.13, verifica o SDK 36 e Build Tools 36.0.0 já instalados (instala apenas os componentes faltantes), roda testes e lint, compila, valida a assinatura e publica diretamente o APK universal no Release (sem artifact ZIP). Uma versão já publicada não é sobrescrita; incremente versionName e versionCode em `version.properties` e nos valores literais em `app/build.gradle.kts` (o Gradle verifica a concordância).
5. Baixe o APK do Release, instale, abra o aplicativo, habilite e selecione o teclado.

## Compilação local
JDK 17, Android SDK 36 e Gradle 8.13 instalados: `gradle :app:assembleDebug :app:testDebugUnitTest`. O workflow provisiona o Gradle diretamente; esta entrega não inclui o binário do Gradle Wrapper. Para releases locais, configure SIGNING_KEYSTORE_PATH, KEYSTORE_PASSWORD, KEY_ALIAS e KEY_PASSWORD.

## Atualizações
O app consulta releases públicas (inclusive alpha) enquanto em primeiro plano, a cada 120 segundos. Não inclui token GitHub. O nome do APK deve corresponder à versão e o GitHub deve fornecer digest SHA-256 no objeto asset. A atualização abre a página oficial do release no navegador, sem permissão de instalação de pacotes nem download interno. O Android continua responsável pela validação da assinatura ao atualizar; o app não valida mais os bytes do APK antes da instalação. Repositório privado exigiria outro mecanismo de distribuição. Se mudar o repositório, ajuste `Updates.kt`.

## Segurança e Play Protect
A permissão de instalação de APKs foi removida do teclado, mantendo a verificação automática de releases. Isso não garante a retirada do alerta do Play Protect; não desative essa proteção. Se a classificação persistir, revise o APK efetivamente publicado e solicite revisão oficial em https://developers.google.com/android/play-protect/warning-dev-guidance. Preserve a mesma assinatura permanente.

## Teste da área de navegação
Em Android 15/16, abra o teclado em um editor com navegação por três botões e por gestos, alterne letras, símbolos e emojis, e gire a tela. Confirme que a última linha e os ícones não ficam atrás da barra e que não há espaço duplicado. O padding utiliza os insets recebidos pela própria view IME, sem somar o inset do teclado do app hospedeiro.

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
Sugestões por prefixo com vocabulário ampliado, busca tolerante a acentos e opções de capitalização (não autocorreção); emojis em painel inicial; sem histórico de clipboard, voz, swipe, dicionário personalizado ou modo de uma mão. O teclado não registra nem transmite texto. O serviço usa um pequeno trecho antes do cursor e verifica o caractere seguinte e a seleção para sugestões, exceto em campos de senha ou sem aprendizado. A interface é inspirada no iOS, não uma cópia exata; precisa de teste em dispositivo para validar insets, popups e compatibilidade com editores.

## Identidade e assinatura

Aplicativo: Uai Teclados. Pacote: `com.alsistemas.uaiteclados`. Repositório previsto: `drilemoz/UaiTeclado`. Preserve os quatro Secrets já gerados; o alias interno da chave continua `uai-keyboard` por compatibilidade. Caso tenha instalado uma compilação com o pacote antigo, o Android reconhecerá este pacote como outro aplicativo.
