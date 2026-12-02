# Uai Teclado — 0.1.0-beta.8

## 0.1.0-beta.8 — Ajustes, IA e área de transferência

Base real: ZIP beta.7, código 65; beta.8, código 66.

### O que mudou

- Tela **Ajustes** redesenhada com ícones e descrições curtas por seção.
- Tela **Inteligência artificial** mais organizada, com cabeçalhos visuais.
- **Removido o bloqueio de print** da tela do Gemini.
- Barra de atalhos do teclado voltou para **cima** e com ícones/labels menores.
- Na **Área de transferência**, o fixar deixou de ser botão principal e virou **gesto**:
  - arrastar para a direita: fixar ou desafixar;
  - arrastar para a esquerda: excluir.
- Texto de **Privacidade** reescrito em tópicos separados e parágrafos curtos.
- **Memória de expressões** agora aparece dentro de **Dicionário pessoal**.

### Arquivos principais alterados

- `MainActivity.kt`
- `SettingsScreens.kt`
- `GeminiSettings.kt`
- `KeyboardToolbar.kt`
- `UaiImeService.kt`
- `ClipboardPanel.kt`
- `ClipboardSwipeRow.kt`
- `ClipboardSwipeRules.kt`
- `PersonalDictionarySettings.kt`

### Observação importante

Nesta sessão não foi possível executar Gradle/CI porque o projeto anexado não trouxe `gradlew`. As alterações foram feitas diretamente nos arquivos reais e revisadas por inspeção local.
