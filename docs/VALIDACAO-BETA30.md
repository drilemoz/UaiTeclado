# Validação beta.30 — alternativas Gemini

Base: `UaiTeclado-v0.1.0-beta.29-source.zip`. Versão 0.1.0-beta.30, versionCode 88.

## Executado localmente

- 38 métodos de WritingRulesTest, WritingTransactionTest, WritingPanelRulesTest e WritingAlternativesTest recompilados com kotlinc, executados por reflexão e adaptador mínimo JUnit. Todos passaram. Os seis novos métodos cobrem ordem/seleção, campos ausentes e inválidos, duplicatas, preservação de formatação, verificação de trecho e limite total do editor.
- 26 testes Python: `test-auditar-vero.py` (3), `test-avaliar-hunspell.py` (5), `test-preparar-apks.py` (13), `test-preparar-municipios.py` (5), todos executados individualmente e aprovados.
- Versão sincronizada, comparação com pacote anterior e integridade ZIP.

## Não executado

Gradle/SDK Android não disponíveis. Não foram executados testes Android, lint, build, CI, APK, chamada HTTP real, validação visual, custo ou latência. Os testes puros não compilam a sessão, interface ou transporte Android. O suporte do modelo selecionado ao esquema JSON e limite de tokens precisa ser verificado no aparelho. Não há fallback automático que consuma cota extra. Nenhuma dependência nova.

## Roteiro manual

1. Configurar Gemini e abrir o assistente em campo de texto permitido. Corrigir mantém resultado único.
2. Melhorar: conferir Natural, Direta, Elaborada; selecionar cada uma sem nova chamada; verificar que Copiar copia somente a alternativa ativa.
3. Substituir e Desfazer devem alterar/restaurar somente o trecho escolhido. Testar com seleção parcial e texto antes/depois.
4. Alterar texto/seleção durante a solicitação; não permitir substituição de resultado desatualizado. Testar cancelamento, fechamento e troca de ferramenta.
5. Refazer deve iniciar uma única nova chamada, limpar resultados antigos e manter a operação. Duplicatas não devem gerar opções fictícias; resposta inválida ou incompleta deve exibir erro.
6. Traduzir e demais operações devem manter o comportamento anterior. Testar tela pequena e acessibilidade.
