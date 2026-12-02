# Validação beta.5 — Uai Teclado

Base: ZIP-fonte histórico da versão 0.1.0-beta.4 (nome legado) (62). Entrega: `UaiTeclado-v0.1.0-beta.5-source.zip` (63).

## Validação executada

- `python3 -B scripts/test-auditar-vero.py`: 3 testes aprovados.
- `python3 -B scripts/test-preparar-apks.py`: 13 testes aprovados, inclusive cinco variantes e nomes legados, usando fixtures sintéticos.
- Verificação estática: recurso `app_name`, rótulos do aplicativo e serviço IME no manifesto, uso do recurso na tela inicial e no botão de seleção; ausência da expressão plural nas fontes Android e documentos Markdown; correspondência da versão e notas; leitura sintática dos XML/JSON.
- Comparação byte a byte com o ZIP anterior: nenhum arquivo original removido; sem alterações na assinatura, configuração Core, manifesto, XML do IME, empacotador ou componentes de layout, feedback e correção verificados. Workflow alterado apenas no título do release; Gradle do aplicativo apenas na versão. 71 arquivos Kotlin de produção, 5.984 linhas físicas.
- ZIP completo verificado após empacotamento.

## Compatibilidade

O nome público e a identificação documental são Uai Teclado. Os identificadores internos e nomes técnicos de APK (prefixo plural histórico), chave e concorrência permanecem para não interromper atualizações existentes. Na beta.5, a assinatura e o identificador Android histórico foram preservados. A beta.6 altera o identificador por solicitação expressa. O Core lê o nome a partir do rótulo do aplicativo Android. Referências históricas aos arquivos anteriores conservam os nomes reais.

## Pendências

Não foram executados Gradle, lint, CI, testes Kotlin/JVM nesta rodada, APK, instalação, teste de dispositivo, Gemini ou benchmark. Confirmar título do release, nome no launcher, seletor Android, tela inicial e Sobre; validar atualização assinada beta.4 → beta.5 sem perda de dados. As pendências de interface e funcionamento da beta.4 permanecem. Próxima versão beta.6 somente para regressões ou homologação, com código >=64.
