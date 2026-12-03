# Validação beta.32 — correção rápida

Base: `UaiTeclado-v0.1.0-beta.31-source.zip`. Versão 0.1.0-beta.32, versionCode 90.

## Executado

- 60 métodos Kotlin/JVM recompilados via kotlinc e adaptador JUnit mínimo: WritingRulesTest, WritingTransactionTest, WritingPanelRulesTest, WritingAlternativesTest, KeyboardToolbarStateTest, KeyboardGeometryTest e QuickWritingRulesTest. Oito testes adicionais, todos aprovados: preferência/consentimento, correção válida, resultado idêntico, revogação, exclusão de outras operações, saída inválida, alvo inválido e ordem/largura da barra durante processamento. Os testes são de regras e transação, não da interface nem da sessão Android real.
- 26 testes Python dos quatro scripts test-*.py aprovados.

## Homologação pendente

Sem SDK/Gradle Android: não executados build, lint, CI, APK, API real, testes no aparelho nem simulação integral da sessão com corrotinas. Testar:

1. Atualização com modo rápido desativado, consentimento inicial, ativação/desativação e persistência dos ajustes. Em primeiro uso, confirmar revisão manual, sem substituição automática.
2. Com modo ativo, tocar IA uma vez, verificar teclado visível, indicador IA…, substituição e Desfazer. Confirmar seleção prioritária, frase atual, texto circundante preservado e nenhuma edição se resultado idêntico.
3. Cancelar pelo segundo toque, digitar, apagar, aceitar sugestão, colar, enviar, trocar de página, mover seleção, mudar campo, desativar IA ou fechar o teclado durante a requisição. Confirmar que resposta tardia não sobrescreve texto. Cancelar não garante estorno de cota.
4. Testar erros HTTP, timeout, resposta vazia/incompatível, seleção recusada, commit não confirmado e editor desconectado. Verificar mensagem de erro e ausência de repetição automática. Long press em repouso deve abrir assistente completo; durante processamento cancela.
5. Verificar seis atalhos em tela estreita, IA à direita de Colar, tradutor independente, acessibilidade, altura, e CI com cinco APKs assinados.

Próxima beta.33: estilo e tamanho. Não antecipar Hunspell.
