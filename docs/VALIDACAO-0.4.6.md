# Validação 0.4.6 (153)

Base: UaiTeclado-v0.4.5-source.zip (152). A autocorreção passa a usar todo o contexto contíguo disponível para regras de concordância e acentos contextuais. Contexto truncado mantém marcador de predecessor desconhecido para evitar inferências de sujeito ou artigo. A regra de correção de frases e a janela de leitura do editor não mudam. Acrescentadas 10 grafias explícitas (364 registros ao todo) e dois métodos de regressão em CorrectionPrecisionTest.

Validação local: 61 testes Python aprovados, 49 verificações Kotlin/JVM com motor e assets reais aprovadas; metadados sincronizados e XML analisados. Métodos JUnit adicionados, não executados via Gradle. Sem SDK/Gradle local ou novo log de CI. Workflow, identidade e dependências preservados. Ganhos reais de precisão e desempenho não medidos.

Homologar: frases com sujeitos coordenados e vários advérbios, pronomes de objeto, contexto truncado, maiúsculas e acentos, campos privados, desfazer e opções de correção. Confirmar captura PNG, emoticons e ditado. Próxima etapa 0.4.7: diagnóstico e desempenho, priorizando regressões de CI.
