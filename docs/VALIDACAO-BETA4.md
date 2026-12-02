# Validação beta.4

## Escopo efetivamente validado

- Testes Python executados:
  - `python3 -B scripts/test-auditar-vero.py` → 3 aprovados.
  - `python3 -B scripts/test-preparar-apks.py` → 13 aprovados.
- Testes Kotlin/JVM puros executados com runner local mínimo e stubs temporários de `org.junit`:
  - `KeyboardPaletteTest` → 2 métodos aprovados.
  - `KeyboardToolbarStateTest` → 2 métodos aprovados.
  - Total executado nesta rodada: 4 métodos Kotlin/JVM, 0 falhas.
- Inspeção estática manual dos arquivos alterados:
  - `KeyboardToolbar.kt`
  - `SettingsComponents.kt`
  - `SettingsScreens.kt`
  - `UaiImeService.kt`
  - `app/build.gradle.kts`
  - `version.properties`

## Mudanças desta rodada

- Barra de atalhos restaurada para a parte inferior do teclado.
- Rótulos curtos sob os ícones: IA, Colar, Emoji, Área, Ajustes.
- Prévia Compose alinhada ao layout corrigido.
- Nenhuma mudança intencional no motor de correção/aprendizado.

## Limitações importantes

- Não houve build Android/Gradle nem lint.
- Não houve teste real em aparelho, portanto a posição final e a legibilidade dos rótulos não foram homologadas visualmente.
- Não houve teste real de Gemini, histórico do clipboard, atualização, assinatura ou geração das variantes de APK.
- Os testes Kotlin desta rodada cobrem apenas componentes puros sem dependência Android.

## Pendências antes de considerar homologada

1. Confirmar no aparelho que a toolbar voltou para baixo e que a ordem dos ícones está correta.
2. Verificar se os rótulos pequenos permanecem legíveis sem ocupar espaço excessivo.
3. Validar se `Colar` e `Área` ficaram suficientemente diferentes no uso real.
4. Executar build Android/CI e validar as cinco variantes de APK.
