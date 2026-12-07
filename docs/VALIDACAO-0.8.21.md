# Validação 0.8.21 (204) — consolidação do ciclo de otimização

Base exclusiva: UaiTeclado-v0.8.20-source.zip. Sétima etapa de PLANEJAMENTO-OTIMIZACAO-0.8.15.md. Revisão das proteções de geração/cancelamento do worker, ImeSuggestionController, LearningWriteBatch e isolamento da vibração API 33; não foram alteradas a ordem de soltura, a política de autocorreção, a autoridade das sugestões, os tempos de agrupamento, a serialização síncrona nem as regras de persistência.

## Alterações

- Seleção por índice acessa a lista visível ou expandida diretamente, sem concatenar listas temporárias; índices negativos e fora de faixa continuam rejeitados.
- Diagnóstico de soltura: histograma de 66 contadores Long, alocado somente para TOUCH_RELEASE_AGE (528 bytes de elementos, excluindo cabeçalhos). P95 de posto mais próximo `n - n/20` (ceil(0,95*n)); resolução de ms nos valores 0–64, intervalo [65, máximo observado] se o percentil cai na faixa superior. O snapshot não expõe o histograma, apenas limites imutáveis; reset descarta os contadores. Não registra eventos individuais nem texto. Mantém métricas anteriores e proteções de privacidade da chamada no IME. Não é medição até o quadro visível nem de duração do dedo pressionado.
- Roteiro HOMOLOGACAO-0.8.21.md com comparação física, sequência sintética de 1.000 caracteres (comprimento conferido), critérios e formulário. A digitação da sequência não foi executada no Android.

## Testes efetivos

Kotlin/JVM 1.9.0, executor isolado com adaptador mínimo JUnit: PASS=751 FAIL=0 ASSERTIONS=88343; três métodos novos, 82 asserções adicionais. Testes de percentil (posto, limites, amostras inválidas, reset, snapshot imutável, separação de operações) e índices das sugestões, incluindo valores extremos. Aviso preexistente de cast desnecessário. Compiladas 85 fontes Kotlin puras (incluindo CorePolicy) e 100 arquivos de teste; excluídos CoreConfigParserTest, SymSpellKtAdapterTest, WritingRequestRunnerTest, fontes Android/JSON/SymSpell e integrações externas. Sete scripts Python: 71 testes aprovados. Metadados sincronizados e validados.

Comparação de arquivos com 0.8.15 e 0.8.20: nenhum arquivo anterior ausente; assets lexicais, manifesto, workflow, script de assinatura, configurações Gradle de projeto e dependências preservados. Alterações no Gradle do app restritas a versionName/versionCode. Nenhum benchmark temporal, perfil físico ou teste Android executado nesta entrega. Sem Gradle/SDK Android local: build, Lint, suíte JUnit oficial, medição de RAM, CPU, bateria, GC, frames e aprovação de 1.000 toques permanecem pendentes. O ciclo de sete etapas foi implementado no código, mas não homologado; não afirmar que travadas foram eliminadas. Próxima ação: gerar APK e executar o roteiro antes de outra expansão ou mudança invasiva.
