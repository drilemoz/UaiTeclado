# Uai Teclados — 0.1.0-alpha.3

Teclado Android em Kotlin (InputMethodService), configurações Jetpack Compose/Material 3, SDK 36, min SDK 26. O teclado usa Views nativas para reduzir dependências e evitar problemas de ciclo de vida do Compose no serviço IME.

## Publicação
1. Extraia o ZIP do código-fonte e envie os arquivos à raiz do repositório público `drilemoz/UaiTeclados` (inclusive `.github`).
2. Execute `bash scripts/gerar-assinatura.sh` uma única vez em uma máquina privada com JDK e Python 3. Guarde o JKS e os secrets em backup seguro. Nunca envie esses arquivos ao GitHub. Os arquivos `secrets.example.*` são apenas modelos.
3. No GitHub, Settings > Secrets and variables > Actions > New repository secret, cadastre os quatro valores dos secrets locais.
4. Execute Actions > Android APK Release > Run workflow. O workflow também roda em alterações relevantes na main/master. Ele usa Ubuntu 26.04, provisiona Gradle 8.13, verifica o SDK 36 e Build Tools 36.0.0 já instalados (instala apenas os componentes faltantes), roda testes e lint, compila, valida a assinatura e publica diretamente o APK universal no Release (sem artifact ZIP). Uma versão já publicada não é sobrescrita; incremente versionName e versionCode em `version.properties`.
5. Baixe o APK do Release, instale, abra o aplicativo, habilite e selecione o teclado.

## Compilação local
JDK 17, Android SDK 36 e Gradle 8.13 instalados: `gradle :app:assembleDebug :app:testDebugUnitTest`. O workflow provisiona o Gradle diretamente; esta entrega não inclui o binário do Gradle Wrapper. Para releases locais, configure SIGNING_KEYSTORE_PATH, KEYSTORE_PASSWORD, KEY_ALIAS e KEY_PASSWORD.

## Atualizações
O app consulta releases públicas (inclusive alpha) enquanto em primeiro plano, a cada 120 segundos. Não inclui token GitHub. O nome do APK deve corresponder à versão e o GitHub deve fornecer digest SHA-256 no objeto asset. Valida tamanho, hash, packageName, versionCode e certificados antes de chamar o instalador Android. A instalação necessita autorização do usuário. Repositório privado exigiria outro mecanismo de distribuição. Se mudar o repositório, ajuste `Updates.kt`.

## Limitações da alpha
Sugestões por prefixo com vocabulário ampliado, busca tolerante a acentos e opções de capitalização (não autocorreção); emojis em painel inicial; sem histórico de clipboard, voz, swipe, dicionário personalizado ou modo de uma mão. O teclado não registra nem transmite texto. O serviço usa um pequeno trecho antes do cursor e verifica o caractere seguinte e a seleção para sugestões, exceto em campos de senha ou sem aprendizado. A interface é inspirada no iOS, não uma cópia exata; precisa de teste em dispositivo para validar insets, popups e compatibilidade com editores.

## Identidade e assinatura

Aplicativo: Uai Teclados. Pacote: `com.alsistemas.uaiteclados`. Repositório previsto: `drilemoz/UaiTeclados`. Preserve os quatro Secrets já gerados; o alias interno da chave continua `uai-keyboard` por compatibilidade. Caso tenha instalado uma compilação com o pacote antigo, o Android reconhecerá este pacote como outro aplicativo.
