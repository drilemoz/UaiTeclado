# Validação — 0.1.0-beta.55 (113)

Base exclusiva: `UaiTeclado-v0.1.0-beta.54-source.zip`, versionCode 112. Etapa 11 de 12 da rodada ampliada.

## Escopo

- `Updates.openRelease`: nenhuma referência além da declaração encontrada no pacote anterior. Removido somente esse método; `openReleases` continua acessível pela tela de atualizações. `CorePolicy.releaseNotes` permanece em uso.
- `ContextualCorrection`, `CorrectionContext` e `EmojiCatalog`: compartilham `WordForms.fold`, com a mesma sequência de operações Unicode (minúsculas Locale.ROOT, decomposição NFD, remoção de marcas). As regras linguísticas, listas e ordem de pesquisa permanecem. A busca de glyphs completos ainda precede a normalização.
- `KeyboardLayoutRules`, `KeyboardPages` e `UaiImeService`: IDs de páginas 0–3 inalterados, constantes nomeadas no lugar de literais, alternância letras/números e números/símbolos em funções puras. Restrições de campos numéricos e privacidade permanecem.
- Não foi feita remoção indiscriminada de métodos Android, callbacks ou APIs utilizadas pelos testes. `EditorTextRules` mantém o caminho NFC próprio.

## Verificações executadas

- 23 métodos Kotlin/JVM isolados: `SharedWordFormsTest` (4 novos), `EmojiCatalogTest` (9), `KeyboardLayoutRulesTest` (10), compilados com kotlinc e executados por reflexão com adaptador local mínimo de JUnit. Sem dependências adicionais no projeto.
- 42 testes Python, executando todos os sete scripts `scripts/test-*.py`, aprovados. `scripts/verificar-versao.py` confirmou beta.55.
- Comparação de arquivos com o ZIP base, integridade do ZIP final e conferência de identidade, dependências e workflow inalterados.

## Limites

Não há Android SDK/Gradle configurados neste ambiente. Não foi produzido APK nem executada a suíte Android completa. A correção do build 83 da beta.54 foi preservada, mas não confirmada no GitHub Actions. Não foram medidos latência, RAM ou tamanho de APK. As alterações visam manutenção, não um ganho de desempenho comprovado.

## Próxima etapa

Beta.56 (114): revisão arquitetural final, regressões e lista de homologação. Confirmar CI e testes no dispositivo antes de promover a RC.
