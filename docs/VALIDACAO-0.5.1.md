# Validação 0.5.1 (156)

Base: UaiTeclado-v0.5.0-source.zip (155). Correção pontual da captura: reserva de um pedido durante a espera do pré-desenho, expiração de 2 s (dependente da fila principal), remoção de listener e temporizador, cancelamento nas transições do editor e da janela. Desfecho único e contabilização na geração original do diagnóstico. A gravação já iniciada não é interrompida. Nenhuma mudança nas regras de privacidade.

Validação local: 63 testes Python, 60 verificações Kotlin/JVM isoladas sobre o código real do ticket e dos contadores, incluindo as 27 sequências de três eventos de desenho/expiração/cancelamento e o reset. Dois métodos JUnit adicionados; suíte Android/JUnit completa não executada. SDK/Gradle Android indisponíveis; nenhum novo log de CI recebido. A integração do listener, a execução do Handler e a captura real não foram testadas em dispositivo.

Homologar: tocar rapidamente duas vezes em Captura; capturar teclado e emoticons; ocultar/trocar campo imediatamente após pedido; verificar contadores e reset; testar nova captura após expiração. Conferir privacidade e preservação do salvamento no Android 10+. SDK 36, minSdk 26, identidade, assinatura, cinco variantes, workflow e dependências preservados. Próxima etapa: 0.5.2, catálogo de emojis.
