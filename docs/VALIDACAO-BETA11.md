# Validação — Uai Teclado 0.1.0-beta.11

## Escopo validado

### Testes executados de fato
1. `python3 -B scripts/test-auditar-vero.py`
   - Resultado: **3 testes aprovados**.
2. `python3 -B scripts/test-preparar-apks.py`
   - Resultado: **13 testes aprovados**.

## Itens alterados nesta versão
- `KeyboardFeedback.kt`
- `SettingsScreens.kt`
- `PersonalDictionarySettings.kt`
- `PersonalFrequencySettings.kt`
- `PhraseMemorySettings.kt`
- `CoreUi.kt`
- `version.properties`
- `app/build.gradle.kts`
- `app/src/main/assets/alsistemas/release-notes.txt`

## Itens não validados localmente
- compilação completa com Gradle/Android SDK;
- testes Kotlin/JVM;
- lint Android;
- execução em emulador/aparelho;
- geração dos APKs;
- workflow do GitHub Actions.

## Observações
- A correção da duplicação de “Memória de expressões” foi feita por análise do código: o componente era chamado duas vezes.
- O novo controle de som depende do volume/efeitos sonoros do sistema Android.
- A vibração continua respeitando as permissões e limitações do aparelho.
