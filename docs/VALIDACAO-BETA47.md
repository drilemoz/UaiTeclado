# Validação — 0.1.0-beta.47 (105)

Base: beta.46 (104). Etapa 3 de 11 da rodada ampliada de refatoração.

## Arquitetura

- `ImeClipboardController` administra o listener, captura, histórico e painel. A política de captura distingue IGNORE, SKIP_METADATA e CAPTURE. O serviço ainda valida editor e colagem. Mantidos os limites, expiração e persistência de itens fixados.
- `ImeEmojiController` administra painel, registro de uso e posições rápidas. `QuickEmojiState` separa o cache conforme a opção de personalização, prioriza contexto e limita a oito entradas únicas. Callbacks de painel descartado e de linha substituída são bloqueados. A edição de texto continua no serviço; o catálogo de 416 entradas não mudou.
- `UaiImeService.kt`: 634 → 547 linhas (13,7% de redução nesta versão; 22,2% desde beta.44). A contagem mede separação de responsabilidades, não redução do código total ou ganho comprovado de desempenho.

## Validação local

- 59 métodos Kotlin/JVM aprovados, zero falhas, com kotlinc e adaptador mínimo de asserções JUnit. Suites: QuickEmojiStateTest, ClipboardCaptureRulesTest, ClipboardLogicTest, ClipboardPinSlotsTest, ClipboardSwipeRulesTest, EmojiCatalogTest, ImeLifecycleTest e ImePreferencePolicyTest. Seis novos métodos incluem 48 combinações da política de captura e 1.000 consultas ao cache.
- 37 testes Python aprovados; verificação de versão aprovada.
- Nenhuma dependência nova. SDK 36, manifesto, identidade, assinatura, workflow e cinco APKs preservados.

## Homologação necessária

1. Compilar no GitHub Actions, executar testes Gradle/lint e confirmar geração das cinco variantes release assinadas.
2. Testar captura com teclado visível e oculto, alternância de IME e campos privados, desativação do histórico, colagem, fixação e gesto de remoção.
3. Testar busca, variantes, favoritos, linha rápida e troca de editor, inclusive alternar personalização e abrir/fechar o painel repetidamente.
4. Medir latência e RAM no aparelho. Nenhum teste Android instrumentado ou compilação integral foi executado localmente.

Próxima etapa: beta.48, motor de digitação e autocorreção.
