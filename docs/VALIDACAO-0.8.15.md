# Validação 0.8.15 (198) — diagnóstico e sincronização

Base exclusiva: UaiTeclado-v0.8.14-source.zip (197). Sem novo log de build, medição ou relato detalhado de aparelho nesta etapa.

## Escopo

- Nas teclas com soltura explícita, a idade de evento é medida imediatamente antes de iniciar a ação de um clique válido, pelo relógio uptime comum a MotionEvent e SystemClock. Inclui fila e tratamento anterior ao callback, não o tempo do dedo pressionado, a inserção subsequente ou o desenho. Não cobre gestos, acentos, ações acessíveis, repetição de apagar ou outras teclas com listener padrão. Eventos cancelados não entram; campos privados excluídos. O diagnóstico não prova que cada evento físico chegou ao teclado.
- O adaptador AndroidEditorPort usado pelo editorPort da IME conta chamadas commitText, resultados false e exceções; preserva retorno e propagação sem repetir a chamada. Um true não garante que o aplicativo exibiu a letra. Correções e recuperação podem emitir mais de uma chamada por ação; caminhos diretos (ex. voz) não estão cobertos. Campos privados excluídos; nenhum texto, coordenada, aplicativo ou exceção armazenado. Cancelamentos cooperativos dentro da medição do cálculo são registrados separadamente, não como falha; pedidos substituídos antes de iniciar não são contabilizados.
- Leituras simples de geração do cache, worker e diagnóstico não precisam adquirir o monitor, graças a volatile; mutações e publicação continuam sob lock e a entrega do worker continua condicionada à geração. Reduz aquisições de monitor no caminho crítico, sem comprovar redução de contenção em aparelho. Intensidade do retorno tátil é lida uma vez por solicitação, com configuração atual. Política de campainha e configurações do sistema preservadas; chamadas do Android e serialização continuam síncronas. Nenhuma alteração de semântica dos gestos, correções, intervalos, dependências ou bases.
- Planejamento proposto em PLANEJAMENTO-OTIMIZACAO-0.8.15.md. Não promete metas de desempenho sem medições.

## Testes

Kotlin/JVM 1.9.0, executor isolado com adaptador mínimo JUnit e mesmo conjunto de fontes da versão 0.8.14: PASS=732 FAIL=0 ASSERTIONS=79026 (três métodos adicionais, 18 asserções). Verificam distinção de cancelamento e falha, idade de soltura com rejeição de amostras inválidas e contagem de commits sem repetição/respeito ao reset. Sete scripts Python, 71 testes aprovados; metadados validados. Excluídos CoreConfigParserTest, SymSpellKtAdapterTest, WritingRequestRunnerTest e fontes dependentes de Android/JSON/SymSpell/integrações externas. Gradle e SDK Android indisponíveis: build, lint, testes oficiais JUnit e integração Android não executados. Nenhum novo benchmark temporal, perfil de GC/heap ou teste físico.

## Homologação

Instalar APK gerado pelo CI e seguir protocolo comparativo. Conferir toques, diagnósticos novos, privacidade, modo silencioso, mudança de configurações, recusas do editor e regressões na autocorreção. Contadores podem apresentar número de commits distinto do número de cliques; interpretar conforme escopo acima. Enviar relatório agregado do aparelho para orientar a próxima otimização.
