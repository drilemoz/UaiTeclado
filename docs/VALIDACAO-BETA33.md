# Validação beta.33 — barra Gemini

Base: UaiTeclado-v0.1.0-beta.32-source.zip. Versão 0.1.0-beta.33, versionCode 91.

## Executado

- 65 métodos Kotlin/JVM recompilados e executados via kotlinc e adaptador JUnit mínimo: WritingRulesTest, WritingTransactionTest, WritingPanelRulesTest, WritingAlternativesTest, KeyboardToolbarStateTest, KeyboardGeometryTest e QuickWritingRulesTest. Cinco novos testes: entradas independentes, menu e tradutor sem envio automático, ferramentas de estilo/tamanho, rótulos opcionais e fluidez opcional. Regras e transação apenas; não são testes integrais da sessão nem da UI Android.
- 26 testes Python dos quatro scripts test-*.py aprovados.

## Homologação pendente

Sem SDK/Gradle Android: não executados build, lint, CI, APK, API real ou aparelho. Verificar:

1. Ordem e tamanho dos sete atalhos, toque nas bordas, rótulos em telas estreitas e paisagem, fonte ampliada, modo somente ícones, prévia e indicador de progresso.
2. Abrir Melhorar/Traduzir sem consumo até escolher a operação; confirmar as três alternativas, todos os estilos, encurtar/expandir e seleção/frase/parágrafo. A ação Melhorar não aplica automaticamente nenhuma revisão.
3. Corrigir com consentimento já concedido; padrão rápido quando não existe escolha salva; preferência explícita desligada preservada. Primeiro uso mantém autorização e revisão manual. Testar fluidez opcional e modo manual.
4. Validar cancelamento ao tocar novamente ou editar, substituição segura, desfazer, erros e mudança de campo. Durante correção rápida, Traduzir/Melhorar ficam desabilitados.
5. Verificar workflow e cinco APKs assinados, sem mudar distribuição. Próxima beta.34: otimização e tratamento de erros. Hunspell fora desta rodada.
