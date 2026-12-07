# Validação 0.6.5 (168)

Base exclusiva: UaiTeclado-v0.6.4-source.zip (167). Quinta etapa do plano de evolução da escrita.

## Escopo
- A busca nativa de dois erros e o verificador do acelerador reutilizam os mesmos custos de inserção e remoção, com prioridade para repetições. A distância de edição continua sendo o critério primário; preservados os limites de comprimento e de nós, as substituições de vizinhas e as transposições. Não muda a política de autocorreção de um erro.
- 65 novas chaves de sugestão manual (49 formas sem espaço e 16 erros de digitação); preservadas todas as 364 linhas anteriores. Total de 429 regras: 96 sugestões, 206 ortográficas, 122 de acento e 5 abreviações. As regras novas não são novas regras automáticas; os mecanismos automáticos anteriores permanecem ativos.
- Quatro novos métodos Kotlin; atualização da expectativa de penalidade para duas repetições em HybridSpellingSearchTest. A primeira rodada falhou em um exemplo sintético: o candidato concorrente usava p, vizinho de o; foi trocado por z, uma tecla distante. Segunda rodada aprovada.

## Validação executada
- 71 testes Python e 12 subtestes aprovados (pytest).
- 218 métodos Kotlin isolados, 1.644 asserções, zero falhas, com compilador JVM local e substitutos mínimos do JUnit. Mesmas 25 classes da versão 0.6.4 e TypingPrecision065Test. Não equivale à suíte Gradle.
- Metadados sincronizados e verificados; comparação com os arquivos da base e teste de integridade do ZIP.

## Pendências
- Compilação Android/Gradle, lint, SymSpellKt real, corpus externo, RAM, latência e testes no aparelho; sem SDK/Gradle disponíveis ou novo log CI.
- A geometria QWERTY continua aproximada. Não há captura/adaptação a coordenadas reais ou velocidade do toque. A segmentação é editorial, não genérica. A recomposição de palavras separadas por um espaço acidental ainda não foi implementada.
- Próxima etapa: gramática e concordância (0.6.6, 169).
