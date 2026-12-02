# Validação beta.12

- Base beta.11, versionCode 69; nova beta.12, 70.
- Testes Kotlin puros: 4 métodos de FeedbackRulesTest com adaptador JUnit local (limites, migração e monotonicidade). Não validam chamadas Android nem o áudio físico.
- Testes Python: 3 de auditoria + 13 de distribuição.
- Verificação estrutural de referências de drawable/raw, XML e integridade do ZIP.
- Sem compilação Android, lint, execução de APK ou CI; ambiente sem Gradle/SDK.

## Homologação necessária
1. Testar som em volume normal, zero e máximo; testar modo silencioso, vibrar e alteração do volume do Android. Confirmar que toca após o carregamento do sample e não atrasa a digitação rápida.
2. Testar vibração em 0%, 25%, 50%, 100%, e com retorno tátil global desligado. O motor pode não oferecer controle de amplitude; não há garantia de força proporcional. Testar em Android 26 e 31+.
3. Confirmar que cada atalho da tela Sobre abre o mesmo destino, com fontes ampliadas e tema escuro.
4. Executar CI com testes completos, lint e cinco APKs assinados. Não confundir os testes puros locais com homologação.
5. Confirmar memória de expressões e atualização da instalação beta.11 sem perda de preferências.
