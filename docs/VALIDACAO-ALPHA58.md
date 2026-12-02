# Validação alpha.58

## Escopo efetivamente validado

- Testes Python executados na raiz do projeto:
  - `python3 -B scripts/test-auditar-vero.py` → 3 aprovados.
  - `python3 -B scripts/test-preparar-apks.py` → 13 aprovados.
- Testes Kotlin/JVM executados nesta rodada com um runner local mínimo e stubs de `org.junit` criados apenas para a sessão, compilando componentes puros sem Android:
  - `KeyboardToolbarStateTest` → 2 métodos aprovados.
  - `KeyboardPaletteTest` → 2 métodos aprovados.
  - Total efetivamente executado nesta rodada: 4 métodos Kotlin/JVM, 0 falhas.
- Inspeção estática manual das mudanças nos arquivos de UI/IME:
  - `KeyboardViews.kt`
  - `KeyboardToolbar.kt`
  - `UaiImeService.kt`
  - `SettingsComponents.kt`
  - `SettingsScreens.kt`
  - novos `KeyboardPalette.kt` e `KeyboardToolbarState.kt`

## O que mudou na alpha.58

- Paleta branca fixa do teclado centralizada em `KeyboardPalette.kt`.
- Barra inferior sem botão de globo.
- Remoção da opção de exibir o globo na tela de Aparência.
- Prévia Compose alinhada ao novo visual branco.
- Refatoração do estado da toolbar para `KeyboardToolbarState.kt`.

## Limitações importantes

- Não houve build Android/Gradle nem lint.
- Não houve teste em aparelho, renderização real do IME, acessibilidade, medição de contraste ou validação visual prática.
- Não foi executado CI desta versão.
- Não houve teste real do Gemini, clipboard em apps reais, atualização, instalação, assinatura ou geração de APK.
- Os testes Kotlin desta rodada cobrem apenas os novos componentes puros, não a interface Android.

## Pendências antes da beta

1. Homologar no aparelho o visual totalmente branco do teclado, incluindo toolbar, clipboard, Gemini e pop-ups de toque.
2. Confirmar que a remoção do globo não deixou preferências órfãs nem desalinhamentos na barra inferior.
3. Executar build Android/CI da alpha.58 e validar APKs.
4. Revalidar correção/aprendizado, clipboard, Gemini, atualização e privacidade após a mudança visual.
