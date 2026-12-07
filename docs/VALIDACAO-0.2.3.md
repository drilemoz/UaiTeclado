# Validação 0.2.3 (132)

Base: UaiTeclado-v0.2.2-source.zip (131).

- 51 testes Python aprovados; 13 verificações Kotlin isoladas de preferência, alternância, limite de largura e proporções. Adicionados testes JUnit para execução futura no Gradle. 33 XML válidos, metadados sincronizados e workflow byte a byte preservado.
- Modo de uma mão persistente e desligado por padrão. Largura de 80% e controles laterais de 20%, alinhamento físico esquerda/direita. Limite de 350 dp úteis estimado pela configuração e insets disponíveis no momento da renderização. Altura das teclas inalterada.
- Ditado, emojis, área de transferência e painel de escrita permanecem em largura completa. Prévia de aparência continua em largura completa e explicitamente identificada. Não há largura ajustável, arraste ou modo flutuante nesta entrega.
- Homologar no aparelho: ativar em Aparência; alternar lados, restaurar largura, reabrir teclado, rotacionar, testar multijanela, senhas, números, acentos, deslizamento, atalhos, sugestões e painéis. Conferir legibilidade dos ícones e toque nas teclas estreitas. Conferir insets após rotação.
- Sem logs de compilação recebidos. Gradle, SDK Android, lint, APK e testes reais não executados.
