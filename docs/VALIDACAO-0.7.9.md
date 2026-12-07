# Validação 0.7.9 — Desempenho e estabilidade

Base exclusiva: UaiTeclado-v0.7.8-source.zip (181). Entrega 0.7.9 (182), compileSdk/targetSdk 36, minSdk 26.

## Implementação e decisões

- LatestSuggestionWorker mantém fila de um trabalho ativo e um pendente, com geração volátil e cancelamento cooperativo em escopo local à thread, restaurado em finally. Pontos de verificação na busca de prefixos (a cada 64 entradas), busca de um erro (por posição), busca de dois erros (a cada 64 nós) e antes/depois do acelerador externo. Não interrompe chamada externa já em andamento. Verificações também antes de gravar cache e em fases da pipeline; uma consulta completa ainda pode entrar no cache caso a geração mude imediatamente após o checkpoint, mas o resultado não é publicado e a geração do cache protege mudanças de léxico. Nenhum resultado parcial é publicado ou inserido no cache. Limite LRU de 128 entradas mantido.
- SuggestionRanking reutiliza as pontuações dos 12 candidatos usando um IntArray de 12 posições. Ordem, desempates, frequência, sinais de confiança e filtros mantidos. SuggestionPipeline reutiliza consulta exata do prefixo na requisição. Não altera regras editoriais, evidência de autocorreção nem aprendizado.
- ImeSuggestionController mantém a janela fixa de 40 ms. Durante extensão de uma palavra normal com mesmo contexto, sem escolha de adição ao dicionário/edição contextual, pode manter o último desenho por 90 ms após iniciar a consulta. Durante retenção, invalida escolha e evidência; escolha também bloqueada durante debounce pendente. O temporizador não é estendido por sucessivos eventos. Contextos incompatíveis e invalidações explícitas limpam a barra; o resultado novo atualiza os metadados e cancela o temporizador. Um menu expandido antigo pode ainda ficar visível durante a espera, mas sua escolha fica bloqueada. Não é uma alteração automática do texto.
- Bases lexicais idênticas byte a byte: 11.223 palavras, 2.850 contextos, 3.000 registros editoriais de correção; componente de 126 padrões de espaçamento inalterado. Nenhum arquivo original removido. SDK, dependências, manifesto, workflow, assinatura e cinco variantes de APK preservados.

## Testes executados

- Kotlin/JVM isolado: 683 métodos aprovados, zero falhas, 31.934 asserções (0.7.8: 678 métodos e 31.734 asserções). Cinco novos métodos: interrupção de trabalho obsoleto, restauração do escopo, proteção de cache, retenção visual bloqueando escolha/evidência, expiração e invalidação, equivalência da lista com ordenação de referência em 36 prefixos (180 asserções). Kotlin 1.9.0, runner reflexivo e substitutos mínimos de JUnit; excluídos CoreConfigParserTest, SymSpellKtAdapterTest, WritingRequestRunnerTest, fontes dependentes de Android/AndroidX/JSON/SymSpell, WritingRequestRunner e ToolbarIcons. Não equivale à suíte Gradle integral.
- Python: 71 testes aprovados nos sete scripts test-*.py; sincronização e verificação de versão aprovadas.

## Microbenchmark JVM

Mesmo binário benchmarks/SuggestionPerformance079.kt, mesmas bases, consultas e ambiente, Java -Xmx512m, 4 aquecimentos e mediana de 7 rodadas por processo. Prefixos: 16.000 consultas/rodada; pipeline quente: 16.000; pipeline fria: 320, invalidando cache a cada consulta. Dados de entrada sintéticos e dicionário editorial real. Execuções sequenciais 0.7.8, 0.7.9, 0.7.9 e 0.7.8; última execução atingiu o limite do comando antes do resultado frio, portanto há apenas uma medição fria de referência. Primeira tentativa concorrente com compilação descartada. Resultados em microssegundos por consulta (medianas individuais, faixas entre processos):

| Medida | 0.7.8 | 0.7.9 |
|---|---:|---:|
| Prefixos | 35,26–35,29 | 19,73–22,81 |
| Pipeline, cache quente | 3,80–4,05 | 3,70–3,87 |
| Pipeline, cache frio | 106,42 (1 processo) | 103,36–121,27 |

Checksums iguais em todas as comparações disponíveis: prefixos -2035382152; quente -1501921504; frio 885009936. Redução de tempo de aproximadamente 35–44% no microbenchmark de prefixos; desempenho completo inconclusivo (faixas sobrepostas e amostra fria insuficiente). Sem medição direta de heap, CPU total, latência de InputConnection, bateria, carga de léxico no Android ou renderização. Não extrapolar para o aparelho. A busca real em CI com corpus de frequência e acelerador não foi exercitada.

## Pendências

Gradle e SDK Android indisponíveis: compilação Android, lint, APK assinado, integração de views e homologação não executados. Corpus real do CI não baixado. Redução de RAM e CPU no dispositivo, ausência de cintilação perceptível e latência real precisam de medições no aparelho. A etapa é inicial; permanecem pendentes metas linguísticas da fase, incluindo 5.000 contextos (2.850 atuais), gramática mais abrangente e aprendizagem completa. Próxima etapa: 0.8.0 (183), consolidação geral.
