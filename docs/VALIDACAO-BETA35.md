# Validação beta.35 — consolidação Gemini e estatísticas

Base: ZIP beta.34. Versão 0.1.0-beta.35, versionCode 93.

## Implementação
- Contabilização local das tentativas POST generateContent, incluindo teste de chave/modelo, e metadados numéricos retornados pela API, antes de validar candidatos. GET de modelos não entra na contagem. Sem chamadas extras para medir consumo.
- Total fornecido pelo Google é somado diretamente; entrada, saída, raciocínio e entrada em cache do Google aparecem separadamente, sem somá-los outra vez ao total. Ausência de total (incluindo pendentes, falhas e cancelamentos) fica explícita. Contagens de componentes são parciais quando metadados estão ausentes. Não estimamos tokens economizados nem valores monetários.
- Cache local registra uma chamada evitada por reutilização, sem alterar contagem de tokens. Refazer continua a forçar nova geração. Estatísticas persistem como números agregados em SharedPreferences privado, sem textos, credenciais ou histórico por aplicativo/modelo. Reset confirmado invalida respostas de gerações iniciadas antes dele. Dados do cache de textos continuam exclusivamente em RAM.
- Painel Economia de tokens mostra total informado, tentativas, tentativas sem total e chamadas evitadas, com link para Uso e diagnóstico (rolável, atualização por listener). Mantidas permissões e verificações do editor. Workflow, assinatura, SDK 36, pacote e dependências inalterados.

## Executado
- 81 métodos Kotlin/JVM executados via kotlinc e adaptador JUnit mínimo: 74 casos anteriores e sete de GeminiUsageTest (total sem dupla contagem, acumulação, ausência de metadados, metadados parciais, cache hit, reset com resposta tardia e saturação/valores negativos).
- 26 testes Python dos quatro scripts test-*.py aprovados.

## Pendente de homologação
Sem SDK/Gradle Android no ambiente: não executados build, lint, APK, CI, persistência SharedPreferences no Android, interface no aparelho ou chamadas reais Gemini. Conferir contadores com usageMetadata das respostas reais, incluindo teste da chave, erro HTTP, cancelamento, resposta bloqueada, alternância de modelo, reabertura da Activity, reinício do aplicativo, reset durante geração e cache hit sem HTTP. Verificar que as estatísticas nunca incluem texto ou credenciais; dados anteriores à beta.35 não podem ser recuperados. Contadores podem não refletir solicitações recebidas pelo servidor sem resposta local; não representam fatura, cotas ou outros aparelhos. Continuar homologação da beta.34 (docs/VALIDACAO-BETA34.md), dos sete atalhos, tradução, alternativas, correção rápida e desfazer. Rodada concluída em código, não homologada no Android. Não antecipar Hunspell.
