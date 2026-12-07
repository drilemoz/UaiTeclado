# Validação 0.8.1 — Expansão complementar da previsão contextual

Base exclusiva: UaiTeclado-v0.8.0-source.zip (183). Entrega 0.8.1 (184), compileSdk/targetSdk 36 e minSdk 26.

## Implementação

- 5.135 chaves distintas (2.850 anteriores preservadas integralmente, 2.285 novas, +80,18%). Todas as novas são de três palavras: 1.566 estruturas adicionais sobre os 131 infinitivos da expansão 0.7.6, 680 combinações com 71 verbos e complementos selecionados nesta rodada, 39 chaves diversas. Chaves já existentes ou com colisão sem acento foram ignoradas. Não há alteração das linhas anteriores, nem frequências inventadas.
- 497 continuações compostas textualmente distintas (312 antes), 12.799 associações (5.956 antes), 4.290 chaves com continuações (2.005 antes). As combinações reutilizam complementos; as associações não são frases semanticamente independentes. Todos os novos candidatos individuais são os primeiros termos das continuações respectivas. Somente chaves de três palavras são acrescentadas para não gerar votos de inferência de bigramas.
- Arquivo contextual de 154.236 para 300.873 bytes, abaixo do limite de 20 mil linhas e 256 caracteres por linha do carregador. Sem mudança de código de produção, algoritmo de autocorreção, cache, limites de 3 sugestões visíveis, 13 totais e até 3 continuações manuais no menu expandido. As novas previsões podem mudar o ranking nos contextos recém-cobertos. Mantidas 11.223 palavras editoriais, 3.000 registros de correção (2.978 chaves distintas), 126 padrões de espaçamento, workflow, assinatura, manifesto e dependências.

## Testes executados

- Kotlin/JVM isolado: 692 métodos, 45.764 asserções, zero falhas (0.8.0: 688 e 32.034). Quatro novos métodos: estruturas modais/negativas, novos verbos e prefixos/acentos, isolamento de continuações manuais e proteção de campos, auditoria de todas as 2.285 novas linhas e suas previsões individuais/compostas, NFC, colisões sem acento e contagem de inferência. Três testes anteriores tiveram a expectativa de tamanho atualizada, sem remover suas demais asserções. Kotlin 1.9.0, runner reflexivo com substitutos mínimos de JUnit; excluídos CoreConfigParserTest, SymSpellKtAdapterTest, WritingRequestRunnerTest, fontes dependentes de Android/AndroidX/JSON/SymSpell, WritingRequestRunner e ToolbarIcons. Não equivale à suíte Gradle integral.
- Python: 71 testes aprovados nos sete scripts test-*.py; sincronização e verificação de versão aprovadas. Comparação de arquivos com ZIP de base e teste de integridade do pacote realizados antes da entrega.

## Limitações e continuidade

- A meta de 5.000 contextos foi atingida quantitativamente (102,7%), sem comprovação de melhoria proporcional de precisão. A base é editorial, não um corpus observado, nem uma IA geradora. Não houve revisão linguística independente. Não foi executado benchmark nesta versão; a expansão do arquivo pode aumentar memória e tempo de carregamento, a medir em 0.8.6 e no aparelho.
- Sem Gradle e SDK Android neste ambiente: build, lint, suíte Gradle, geração/assinatura de APK, corpus oficial do CI e homologação no aparelho não executados. Roteiro anterior em HOMOLOGACAO-0.8.0.md permanece aplicável, acrescentando cenários de previsão dos novos verbos/estruturas e proteção das continuações manuais.
- Próxima etapa 0.8.2 (185): ampliar cobertura gramatical; depois 0.8.3 aprendizado contextual, 0.8.4 persistência adaptativa dos toques, 0.8.5 ranking, 0.8.6 recursos e desempenho, 0.8.7 consolidação e preparação para homologação.
