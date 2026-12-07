# Validação 0.8.0 — Consolidação da segunda fase

Base exclusiva: UaiTeclado-v0.7.9-source.zip (182). Entrega 0.8.0 (183), compileSdk/targetSdk 36 e minSdk 26.

## Implementação e revisão

- TypingController reutiliza o estado de desfazer da pontuação (renomeado contextualUndo) também para escolhas explícitas de espaçamento. Antes da transação confirma contexto e trecho exato, guarda até 24 unidades UTF-16 anteriores e o sufixo; só cria undo após sucesso e com cursor conhecido e colapsado. Apagar imediatamente restaura o trecho original, sem rejeição de aprendizado; digitar ou mover o cursor invalida o estado. Mantido o fluxo existente de recuperação de commit recusado e undo da autocorreção.
- ImeSuggestionController só retém pixels na extensão de prefixo comum com mesmo contexto e geração, sem edição contextual nem consulta à memória de frases, sem palavra a adicionar. Uma segunda extensão compatível não reinicia o prazo de 90 ms. Contexto incompatível ou mudança de geração limpa a barra; escolha/evidência seguem bloqueadas enquanto retida. Sem alterações no debounce de 40 ms ou no worker.
- SuggestionPipeline evita classificar uma mesma sugestão simultaneamente como espaçamento e pontuação/gramática, priorizando espaçamento (teste sintético de colisão). Não altera a evidência automática nem a ordem dos candidatos editoriais.
- Nenhuma alteração nos arquivos de léxico: 11.223 palavras distintas, 2.850 chaves contextuais distintas, 3.000 registros de correção (2.978 chaves distintas; 2.544 variantes manuais e 27 erros revisados da 0.7.4), 126 padrões de espaçamento, 312 continuações compostas distintas e 5.956 associações de contexto–continuação. Não foram adicionadas frequências artificiais. Três sugestões principais, até 13 totais, cache de 128 entradas mantidos. Manifesto, configuração de dependências, workflow e assinatura preservados.

## Testes realmente executados

- Kotlin/JVM isolado: 688 métodos, 32.034 asserções, zero falhas (0.7.9: 683 e 31.934). Cinco novos métodos: desfazer espaçamento em fim de texto e antes de pontuação/texto, invalidar undo após digitação e mudança de cursor, expirar retenção em contexto incompatível/mudança de cache, prazo fixo em refreshes repetidos, colisão sintética entre metadados manuais. Kotlin 1.9.0, runner reflexivo com substitutos mínimos de JUnit; excluídos CoreConfigParserTest, SymSpellKtAdapterTest, WritingRequestRunnerTest, fontes dependentes de Android/AndroidX/JSON/SymSpell, WritingRequestRunner e ToolbarIcons. Não equivale à suíte Gradle integral.
- Python: 71 testes aprovados nos sete scripts test-*.py; sincronização e verificação de versão aprovadas. ZIP conferido por comparação com a versão anterior e teste de integridade.

## Benchmark de regressão

Mesmo benchmark SuggestionPerformance079.kt, binário reutilizado, assets iguais, Java -Xmx512m, 4 aquecimentos e mediana de 7 rodadas. Uma execução por versão, sequenciais e sem compilação simultânea. 16.000 consultas/rodada em prefixos e pipeline quente, 320 no cache frio. Tempos em microssegundos por consulta:

| Medida | 0.7.9 | 0.8.0 |
|---|---:|---:|
| Prefixos | 21,59 | 16,41 |
| Pipeline cache quente | 4,31 | 3,95 |
| Pipeline cache frio | 114,08 | 116,66 |

Checksums iguais: prefixos -2035382152; quente -1501921504; frio 885009936. Uma execução por versão não sustenta afirmação de ganho de desempenho; a implementação de prefixos é idêntica, e o tempo frio variou aproximadamente +2,3%. O benchmark não inclui renderização ou as transações de edição contextual. Resultados apenas de JVM com dados sintéticos; não mede CPU total, heap, bateria ou latência no aparelho.

## Pendências de escopo

- 2.150 contextos faltam para 5.000. Gramática continua editorial e limitada a fragmentos curtos; aprendizado de frases completas não é incluído no arquivo de exportação; adaptação dos toques permanece temporária. Revisão linguística independente, falsos positivos e representatividade dos dados não homologados.
- Sem Gradle e SDK Android neste ambiente: não foram executados build Android, lint, suíte Gradle real, geração/assinatura de APK, corpus oficial do CI ou homologação no aparelho. Não há medição Android de RAM, CPU, bateria, precisão real e cintilação.
- As dez etapas receberam entregas de código, não significa cumprimento integral de todos os objetivos. Próxima prioridade recomendada: executar CI e roteiro HOMOLOGACAO-0.8.0.md, corrigir regressões observadas antes de definir nova fase.
