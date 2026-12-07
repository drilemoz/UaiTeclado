# Validação 0.6.3 (166)

Base exclusiva: UaiTeclado-v0.6.2-source.zip (165). Terceira etapa do plano de evolução da escrita.

## Escopo
- `SuggestionRanking`: shortlist de até 12 alternativas por prefixo, ordenada pela precedência de forma exata, prefixo literal e posição lexical. Exclui erros editoriais antes de preencher a shortlist e de contabilizar evidência de frequência dos completamentos.
- `KeyboardLogic`: guarda a shortlist no cache de 128 entradas; mantém palavra digitada e até duas alternativas visíveis. Evita duplicatas da correção editorial e exclui erros conhecidos na busca de um erro. A busca de dois erros mantém os limites existentes e é acionada apenas se faltarem alternativas visíveis; a lista devolvida também passa pelo filtro editorial. Previsão contextual consulta a shortlist sem alterar o contrato público de três posições.
- Regras de autocorreção, evidência automática, dicionários, UI e workflow mantidos. A ampliação não implica garantia de precisão em corpus real. Cache pode consumir mais memória e a busca pode gastar mais tempo; medir no aparelho antes de ampliar novamente.

## Testes
- 71 testes Python aprovados. Metadados verificados.
- Quatro novos métodos Kotlin cobrem limite e ordenação, erros editoriais frequentes, duplicidade de correção e preservação de acentos e três posições.
- Primeira rodada Kotlin: 184 passaram e um falhou devido a uma fixture inadequada (`propriedades` não começa por `propria`); substituída por `propriamente` sem enfraquecer a expectativa.

- Rodada final: 185 métodos Kotlin isolados aprovados, 1.448 asserções, usando compilador JVM local e substitutos mínimos de JUnit. Inclui as 17 classes anteriores, SuggestionRanking063Test, AutomaticEvidenceTest e SuggestionPipelineTest. Não equivale à suíte Gradle.

## Pendências
- Compilação Gradle/Android, lint, SymSpellKt real, validação em corpus externo, RAM, latência e testes no aparelho. Ambiente sem SDK e Gradle; nenhum log de CI novo.
- Homologar `tra`, `propria`, prefixos acentuados e erros de toque, correções explícitas, sugestões em campos especiais e aprendizagem. Confirmar geração dos cinco APKs com o workflow preservado.
- Próxima etapa: 0.6.4 (167), expansão de previsão contextual.
