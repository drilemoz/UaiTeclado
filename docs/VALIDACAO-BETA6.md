# Validação beta.6 — identidade integral

Base beta.5, código 63; entrega beta.6, código 64. Novo pacote `com.alsistemas.uaiteclado`. A mudança abrange fontes, caminhos, testes, benchmark, Core, atualizador, script de empacotamento, workflow e documentação. Nomes históricos de arquivos e pacote foram descritos genericamente nos registros anteriores para não confundir a nomenclatura atual. (Registro histórico; identificadores substituídos na beta.37.)

## Testes executados

- 3 testes de auditoria VERO e 13 testes de empacotamento sintético aprovados, incluindo cinco variantes e seus nomes singulares.
- Inspeção estática de referências, versão, XML/JSON e sintaxe Bash. ZIP verificado.

## Limitações e homologação

Não houve execução da suíte Kotlin completa, build Android, lint, CI, APK real, instalação ou teste de dispositivo. Não foi realizada operação no repositório remoto. O importador GitHub deve remover os diretórios antigos ao enviar o novo ZIP. Instalar o novo aplicativo e ativá-lo no Android; dados privados da instalação anterior, chave Gemini e preferências não são migrados automaticamente. Os quatro Secrets de assinatura existentes devem ser preservados, inclusive o alias real. A partir de beta.6, verificar atualização entre versões com a nova identidade. Validar cinco APKs, assinatura, Core, Gemini e digitação no aparelho.
