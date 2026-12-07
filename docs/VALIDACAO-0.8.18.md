# Validação 0.8.18 (201) — motor de sugestões e correção do Lint

Base exclusiva de implementação: UaiTeclado-v0.8.17-source.zip. Quarta etapa do programa PLANEJAMENTO-OTIMIZACAO-0.8.15.md. Log recebido: UaiTeclado-Android-APK-Release-127-logs.zip (versão 0.8.16, validada pelo próprio workflow).

## Erro de compilação anterior

O log 0_build.txt registra sucesso na etapa de testes JVM, seguido de falha em :app:lintRelease (1 erro, 82 avisos). KeyboardFeedback.kt:70 inicializava VibrationAttributes.createForUsage em um delegado lazy fora de um escopo explicitamente limitado à API 33. A chamada ao atributo fica agora no objeto privado TouchVibrationApi33, anotado com RequiresApi(33) e acessado exclusivamente no ramo SDK_INT >= 33. APIs 26–32 continuam usando AudioAttributes. Cache dos efeitos e dos atributos mantido. Não foi desativado o Lint, modificado seu baseline ou elevado o minSdk. A correção é de código e não foi validada pelo Lint Android local; o novo workflow deve confirmar. Os 82 avisos não foram tratados nesta etapa.

## Alterações e decisões

- PersonalContext ordena os grupos por pontuação e desempate lexical uma vez no índice imutável; o filtro por prefixo/acentos precede a consulta lexical, e a sequência ordenada para depois de três candidatos válidos. PersonalFrequency também evita consultas lexicais de candidatos incompatíveis. A ordenação inicial pode ter custo adicional ao reconstruir o índice; nenhum benchmark de tempo ou heap foi feito.
- Checkpoints adicionais no dicionário pessoal, frequência, contexto, memória de expressões e fronteiras do pipeline; sem cancelamento dentro de blocos de inicialização lazy ou chamadas externas não cooperativas. A verificação automática deixa de enumerar competidores quando o líder linguístico não aparece na lista final. O líder precisa continuar visível e as evidências concorrentes continuam necessárias; a API interna anterior permanece compatível.
- LatestSuggestionWorker reutiliza Runnable de drenagem e callback de entrega. Mantém uma tarefa em execução, uma pendente e uma entrega atual, com verificação de geração e descarte por sessão. Sem aumentar paralelismo ou alterar prioridade do executor e intervalos de 65/40 ms. O diagnóstico registra espera entre submissão e início do cálculo (apenas tarefas iniciadas) e entre resultado disponível e callback atual na UI (não garante renderização pelo controlador). Relógio monotônico e geração de diagnóstico por fase; reset descarta fases iniciadas antes dele. Sem texto, identidade do editor ou histórico de eventos. O diagnóstico adiciona contadores e sincronização breve; não comprova redução de CPU. Cancelamento detectado no final do cálculo medido deixa de ser classificado como sucesso.

## Testes efetivamente realizados

Kotlin/JVM 1.9.0, adaptador mínimo de JUnit e executor isolado: PASS=742 FAIL=0 ASSERTIONS=85111. Quatro métodos novos e 18 asserções adicionais. Testes confirmam ordem e quantidade de consultas contextuais, supressão da busca de competidores quando o líder está oculto, separação de espera na fila e entrega (relógio simulado), exclusão de resultados invalidados, reset e cancelamento no fim do cálculo. Regressões existentes continuam aprovadas. Um aviso preexistente de cast desnecessário em teste. Excluídos CoreConfigParserTest, SymSpellKtAdapterTest, WritingRequestRunnerTest e fontes dependentes de Android/JSON/SymSpell/integrações externas. Sete scripts Python: 71 testes aprovados. Metadados sincronizados e conferidos.

Sem Gradle/SDK Android neste ambiente: Lint, compilação, testes JUnit oficiais e integração no dispositivo pendentes. Nenhuma medição temporal real, benchmark de CPU/RAM ou teste físico nesta versão. Não confundir resultados determinísticos de operação e relógio simulado com ganhos de desempenho comprovados.

## Homologação

Gerar APK da 0.8.18 (201), conferir lintRelease e os cinco APKs. Verificar vibração em API 26–32 e >=33 (modo sistema/custom, silêncio, força e desligado). Digitar texto sintético com e sem aprendizado, alternar campos, abrir menu expandido, conferir correções e cancelamentos. Zerar diagnóstico antes de cada rodada e comparar fila, cálculo, entrega e atualização visual sem somar métricas sobrepostas. Conferir texto final e latência física conforme plano. Próxima etapa 0.8.19 (202): renderização gráfica, prévia, feedback e GC.
