# Validação — 0.1.0-beta.41 (99)

Base: ZIP beta.40 (98). Identidade, SDK, assinatura, workflow, dependências e distribuição preservados.

## Executado localmente

- 141 métodos Kotlin/JVM aprovados (0 falhas), compilados com kotlinc e adaptador mínimo JUnit. Inclui regressões de autocorreção, pontuação, edição, dicionário pessoal, frequências, contexto, correções aprendidas, escrita agrupada e pipeline de sugestões. Não equivale à execução Gradle/Android.
- Cinco novos testes no dicionário pessoal: bloqueio de erros conhecidos, promoção a manual, limpeza seletiva de registros antigos, limite/reset das observações e proteção de ambiguidades. Testes existentes adaptados à exigência de três ocorrências de palavras e duas de endereços.
- 37 testes Python aprovados, incluindo versão e identidade. Notas de release e documentação sincronizadas.

## Comportamento e limitações

- A remoção automática de erros antigos só ocorre após carga das bases pelo IME; entradas manuais não são removidas. Erros desconhecidos repetidos podem continuar sendo aprendidos. Contagens históricas de frequência/contexto não são expurgadas.
- Dados pessoais permanecem locais e não são enviados ao Gemini por este mecanismo. Não foram adicionadas dependências.
- A próxima etapa é beta.42: eficiência do Gemini, sem ampliar funcionalidades desnecessariamente.

## Pendências

- Executar GitHub Actions (Gradle, lint, testes Android e cinco APKs).
- Testar no dispositivo a opção de aprendizado, consentimento de endereços, restauração da lista, Fixar, limpeza confirmada, atualização a partir de beta.40 e campos privados. Verificar a interface em telas pequenas. Não há teste real de persistência Android, memória ou velocidade nesta entrega.
