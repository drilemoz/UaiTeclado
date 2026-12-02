# Validação beta.2

## Escopo efetivamente validado

- Testes Python executados:
  - `python3 -B scripts/test-auditar-vero.py` → 3 aprovados.
  - `python3 -B scripts/test-preparar-apks.py` → 13 aprovados.
- Testes Kotlin/JVM puros executados com runner local mínimo e stubs temporários de `org.junit` para componentes sem dependência Android:
  - `KeyboardPaletteTest` → 2 métodos aprovados.
  - `KeyboardToolbarStateTest` → 2 métodos aprovados.
  - Total executado nesta rodada: 4 métodos Kotlin/JVM, 0 falhas.
- Inspeção estática manual dos arquivos principais alterados:
  - `KeyboardPalette.kt`
  - `KeyboardViews.kt`
  - `KeyboardToolbar.kt`
  - `KeyboardPages.kt`
  - `KeyboardFeedback.kt`
  - `SettingsComponents.kt`
  - `SettingsScreens.kt`
  - `WritingPanel.kt`
  - `ClipboardPanel.kt`
  - `SuggestionStrip.kt`
  - `UaiImeService.kt`

## Mudanças desta rodada

- Visual claro suavizado, mais próximo do exemplo desejado.
- Barra superior mais discreta.
- Teclas especiais com leve tonalidade azulada.
- Vibração substituída por um toque mais curto/leve quando a API permite.
- Som opcional mantido com volume menor.
- Refatoração do feedback de teclado para `KeyboardFeedback.kt`.

## Limitações importantes

- Não houve build Android/Gradle.
- Não houve teste em aparelho nem medição real da sensação tátil da vibração.
- Não houve validação visual em resoluções/tamanhos diferentes.
- Não houve teste real de Gemini, atualização, instalação, assinatura ou geração de APK.
- Os testes Kotlin desta rodada cobrem apenas componentes puros; não cobrem UI Android.

## Pendências antes de chamar de homologada

1. Comparar o visual no aparelho com o exemplo enviado pelo usuário.
2. Ajustar, se necessário, espaçamentos, cantos, peso visual da toolbar e cor das teclas especiais.
3. Confirmar se a vibração realmente ficou mais macia no aparelho-alvo.
4. Executar build Android/CI e validar as variantes de APK.
5. Revalidar clipboard, Gemini e privacidade após as mudanças visuais.
