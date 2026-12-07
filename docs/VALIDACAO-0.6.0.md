# Validação 0.6.0 (163)

Base: UaiTeclado-v0.5.7-source.zip (162). Consolidação pontual do encerramento por limite global do ditado e diagnóstico da expiração.

Validação local: 71 testes Python; 10 métodos Kotlin e 42 asserções (KeyboardDiagnosticsTest e VoiceRetryPolicyTest com substitutos mínimos do JUnit). O controlador Android foi revisado estaticamente, não compilado ou executado. SDK e Gradle indisponíveis neste ambiente. Sem novo log de CI.

## Homologação pendente

- Atingir cinco minutos durante captura com hipótese parcial nos modos Natural, Corrigido e Inteligente: verificar inserção única e literal, sem comandos ou envio ao Gemini, fechamento do painel e ausência de novo reconhecimento.
- Atingir o limite durante revisão de frase definitiva: confirmar que a revisão já iniciada pode concluir, respeitando o timeout existente de 12 segundos e sem reativar o microfone. Validar também limite durante espera de reconexão, ausência de hipótese e solicitação de parada.
- Trocar de campo ou fechar o teclado durante finalização; verificar que não há inserção em outro editor. Testar campos privados.
- Conferir novo contador de expiração da sessão e reset durante reconhecimento. Não há registro de áudio ou texto.
- Confirmar catálogo de emojis, captura PNG, Ajustes gerais, espaçamento, barra padrão e demais regressões no aparelho.
- Executar workflow completo, testes Gradle, lint e geração de cinco APKs assinados. Não considerar homologada antes dos testes reais.
