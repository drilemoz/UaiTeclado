# Validação 0.8.7 (190)

Base exclusiva: UaiTeclado-v0.8.6-source.zip (189). Consolidação do ciclo complementar. Sem alteração de permissões, dependências, workflow, assinatura, SDK 36, minSdk 26 ou variantes de APK.

## Correções

- Feedback de expressão utiliza o mesmo predicado de elegibilidade da previsão e considera a escolha explícita inclusive no menu expandido; não inclui como rejeitadas as demais opções expandidas não selecionadas. Mantém ajuste limitado de contagem e apenas registros existentes.
- O filtro anterior reconhecia apenas o dicionário ortográfico principal e descartava palavras editoriais complementares como `caracteres`, `pro`, `GitHub`. Agora aceita também a grafia canônica exata do índice complementar, sem aceitar apenas a equivalência por ausência de acentos. Observação, previsão e feedback compartilham a validação; mantida rejeição de erros editoriais e marcadores sensíveis. Números continuam sujeitos às regras anteriores; exportação não os inclui. Uma palavra comum ausente, `sem`, foi anexada à base principal: 11.224 entradas distintas, todas as 11.223 anteriores preservadas na mesma ordem. Demais assets lexicais idênticos.
- Cancelamento do controlador revoga epoch/revisão e evidência antes de descartar o worker; a próxima consulta não reutiliza autoridade de uma sessão cancelada. Sem alteração das regras de autocorreção, limites 3/13, cache de 128 ou janela de retenção.

## Resultados reais

Kotlin/JVM 1.9.0: compiladas 85 fontes de produção independentes de Android e 99 arquivos de teste/suporte, usando a lista de fontes isoladas anterior mais CorePolicy. Executados por reflexão os métodos anotados com Test, usando implementação local mínima de Assert/Test, não o JUnit oficial nem Gradle. Excluídos CoreConfigParserTest, SymSpellKtAdapterTest e WritingRequestRunnerTest e as fontes dependentes de Android, JSON, SymSpell e integração externa. A tentativa inicial de compilação do harness falhou por omitir CorePolicy e a sobrecarga float de Assert; corrigido o harness. Primeira execução: 701 passaram, 2 falharam (PhraseMemoryTest.numericPrefix e TypingControllerTest.learnsRepeatedExpressionThroughTypingIncludingNumbers). Corrigida a integração do vocabulário e acrescentada regressão específica. Segunda compilação e execução: **704 passaram, zero falhas, 46.034 asserções**. Inclui três novos métodos (feedback filtrado e escolha expandida; cancelamento; elegibilidade complementar).

Python: 71 testes em sete scripts, todos aprovados após a correção final. Metadados sincronizados e validados; ZIP conferido quanto à integridade e preservação dos arquivos. Não foi executado novo benchmark nesta etapa; os resultados JVM da 0.8.6 são históricos e não representam medidas da 0.8.7.

## Limites e continuidade

Gradle e SDK Android ausentes, JUnit oficial e as três classes excluídas, corpus oficial gerado no CI, APK, testes de integração Android, instalação/atualização, avaliação linguística independente, métricas de RAM/CPU/bateria/latência e investigação de vazamentos pendentes. Consulte HOMOLOGACAO-0.8.7.md. Ciclo complementar de implementação encerrado, não homologado. Próxima versão 0.8.8 (191) se necessária para correções a partir dos logs reais ou regressões reproduzíveis. Não declarar precisão ou ausência de falhas sem medições.
