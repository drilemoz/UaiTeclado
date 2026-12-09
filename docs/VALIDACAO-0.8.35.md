# Validação 0.8.35 (218)

## Executado localmente
- Compilação Kotlin/JVM de ImeLifecycle e ImeViewRenderGate com harness de verificações: cinco cenários aprovados (ocultar/reabrir/encerrar, agrupamento de chamadas, cancelamento, abertura antes do início e destruição, contadores/reset).
- 72 testes Python dos scripts aprovados antes da sincronização de versão. Testes estruturais de ciclo de vida atualizados para verificar comportamento em vez de contagem fixa de chamadas auxiliares.
- Cinco novos testes JUnit em ImeViewRenderGateTest para execução pelo workflow. Não foram executados via Gradle localmente.

## Homologação pendente
1. Atualizar APK sem limpar dados. Confirmar que o dicionário pessoal e as sugestões aprendidas continuam disponíveis.
2. Moto G60 / Android 12: abrir ChatGPT, digitar, enviar, tocar novamente no campo; repetir 20 vezes. Deve aparecer apenas a interface inferior (modo normal).
3. Mercado Livre: pesquisar, confirmar Buscar, trocar de campo e repetir. Sem teclado residual no topo.
4. Testar troca de aplicativos, Home, Recentes, rotação, tela bloqueada/desbloqueada, painel de voz e escrita, clipboard, emojis, modo flutuante e de uma mão. Verificar que o teclado volta a aparecer e responde normalmente.
5. Se ocorrer duplicação, registrar captura e compartilhar Ajustes > Diagnóstico antes de reiniciar o processo. Contadores são agregados em memória; não representam o número de superfícies gráficas do Android.

A causa exata da imagem duplicada não foi confirmada. O patch trata riscos observados no código de reconstrução e ciclo de vida; não constitui correção comprovada de falhas do compositor do sistema.
