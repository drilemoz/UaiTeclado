# Validação beta.31 — tradutor independente

Base: `UaiTeclado-v0.1.0-beta.30-source.zip`. Versão 0.1.0-beta.31, versionCode 89.

## Executado

- 52 métodos Kotlin/JVM recompilados via kotlinc e adaptador mínimo JUnit: WritingRulesTest, WritingTransactionTest, WritingPanelRulesTest, WritingAlternativesTest, KeyboardToolbarStateTest, KeyboardGeometryTest. Todos aprovados. Novos testes: instrução de detecção e destino em todos os idiomas; visibilidade do atalho vinculada à IA. Expectativas de ordem e migração da preferência padrão atualizadas.
- 26 testes Python dos quatro scripts test-*.py aprovados.
- Revisão das referências do enum de atalhos, inclusive prévia Compose; workflow comparado sem alterações.

## Homologação pendente

Sem SDK/Gradle Android: não executados build, lint, CI, APK ou testes reais da interface ou API. A detecção de origem é uma instrução ao Gemini, não um detector local verificado.

1. Abrir IA e confirmar correção automática conforme preferência; abrir o atalho de tradução e verificar ausência de chamada até Traduzir, inclusive no primeiro consentimento.
2. Trocar destino, verificar que não chama API nem mantém tradução anterior; fechar e abrir e conferir idioma salvo. Verificar português, inglês, espanhol, francês, italiano e alemão.
3. Conferir texto original, seleção, frase, parágrafo, cancelamento, copiar, substituir, refazer e desfazer. Alterar seleção durante a chamada e verificar que não substitui outro trecho.
4. Testar campos sensíveis, desativação de IA, tela estreita e altura mínima, escala de fonte; conferir acesso por leitor de tela e espaço dos seis atalhos.
5. Validar CI e cinco APKs assinados sem mudança de distribuição. Beta.32: estilo e tamanho.
