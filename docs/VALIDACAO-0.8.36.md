# Validação 0.8.36 (219)

## Executado localmente
- 19 métodos de teste Kotlin/JVM das classes ImeLifecycleTest, ImeViewRenderGateTest e DiagnosticJournalTest passaram, com compilador local 1.9.0 e substitutos mínimos para as asserções/anotações do JUnit e TemporaryFolder. Inclui abertura antes da janela, rejeição de callbacks ocultos, troca de editor, invalidação de sessões, coalescência, persistência do histórico em novas instâncias, privacidade de mensagens, rotação e limpeza dos arquivos. Não equivale à compilação Gradle/Android.
- 72 testes Python dos sete scripts test-*.py aprovados (incluindo verificações estruturais atualizadas para a nova lógica de abertura).
- Sincronização de versão, código, notas e documentação pelo script oficial; verificação final do ZIP.

## Homologação no Moto G60 / Android 12
1. Compilar pelo workflow existente; atualizar sem desinstalar, mantendo assinatura e dados.
2. Abrir ChatGPT, tocar no editor e digitar. Fechar/reabrir 20 vezes; repetir no Mercado Livre, navegador e campos numéricos/privados. Confirmar teclado único, altura normal, barra de ferramentas, sugestões e teclas responsivas. Alternar app, rotação, Home, Recentes e bloqueio de tela.
3. Abrir o aplicativo Uai Teclado pela gaveta do Android, Ajustes > Diagnóstico > Coletor de erros. Tocar em Recolher erros. Deve haver PROCESS_STARTED e, se o teclado foi acionado, eventos de serviço, raiz e sessão. Verificar PID/horários/versão. Copiar ou compartilhar diagnóstico completo.
4. Fechar o processo e reabrir: registros anteriores devem continuar presentes; histórico do Android pode apontar encerramento conforme a disponibilidade do sistema. Se houver crash espontâneo, conferir UNCAUGHT_EXCEPTION ou RENDER_FAILURE e a última etapa. Não provocar crash em produção.
5. Testar confirmação de apagar registros locais: histórico do Android permanece. Zerar contadores não apaga registros persistentes.
6. Verificar que os dados aprendidos, dicionários, preferências e demais ferramentas permanecem disponíveis.

## Limites
- Não há SDK Android/Gradle no ambiente local; lint, APK assinado, instalação e testes reais dependem do workflow e do aparelho. A correção elimina um risco identificado, mas ainda não demonstra que o defeito relatado foi resolvido.
- O coletor não lê logcat de outros processos, mensagens de exceções ou arquivos de trace bruto; encerramentos abruptos/nativos podem não ter stack Java salvo. O histórico do Android depende da retenção pelo sistema e pode incluir versões anteriores. O registro de etapas é feito com pequenas gravações síncronas no ciclo de vida; medir latência real de abertura na homologação.
