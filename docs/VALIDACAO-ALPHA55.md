# Validação — alpha.55

Base alpha.54, código 54; entrega alpha.55, código 55.

## Alterações

- Base: ZIP alpha.54, versionCode 54. Nova alpha.55, código 55. Precisão da busca de uma edição: letras duplicadas ou ausentes em uma repetição recebem a mesma penalidade de uma troca entre teclas próximas ou transposição; frequência continua determinante. Conjunto de candidatos e busca de duas edições (incluindo SymSpellKt) preservados.
- Autocorreção aproximada: preservar grafias exatas presentes no dicionário também no modo forte, mesmo com frequência baixa; erros cadastrados explicitamente e regras contextuais/gramaticais continuam ativos. Bloquear a escolha automática quando houver outra grafia com a mesma forma sem acentos, mesmo se omitida da barra. Manter limites de frequência, evidência previamente calculada, proteção de prefixo, configurações e aprendizagem.
- Decisão conservadora: possíveis erros presentes no corpus passam a depender mais de escolha manual quando não há regra explícita. A geometria QWERTY existente é aproximada e não registra coordenadas; não há novo modelo de toque, alteração de layout, nova coleta ou ganho de precisão medido em aparelho.

## Evidências locais

- `kotlinc` 1.9.0 JVM 17, adaptador JUnit local por reflexão reutilizado da alpha.54: `PASS=259 FAIL=0`. Excluídos `CoreConfigParserTest` e `SymSpellKtAdapterTest` (9 métodos). Sete novos testes em `SpellingPrecisionTest.kt`: ranking por duplicação/omissão, repetição final, inversões e vizinhança, proteção de grafia rara, bloqueio de variante de acentuação e correção inequívoca com evidência. Dicionários de teste sintéticos; não medem precisão populacional.
- `python scripts/test-auditar-vero.py`: 3 aprovados; `python scripts/test-preparar-apks.py`: 13 aprovados.
- Não foi executado build Android, lint, CI novo, instalação, teste real Gemini ou benchmark. Sem alterações de dependências, permissões, layout ou fluxo de atualização. Sem novas coletas. SDK 36/minSdk 26, applicationId, assinatura, quatro Secrets, cinco APKs e endereço institucional mantidos.

## Homologação

1. Executar workflow real, validar lint, testes com bibliotecas reais, cinco APKs e assinatura. Confirmar CI das versões anteriores ainda pendentes.
2. Testar correções durante digitação rápida e comparar com versões anteriores usando palavras válidas, nomes próprios, abreviações, acentos, letras vizinhas, repetidas, omitidas e transpostas. Medir acertos, falsos positivos e latência em aparelho antes de alegar ganho.
3. Homologar aprendizado, busca, Gemini no ChatGPT com/sem anexos e controles de privacidade conforme docs anteriores.
4. Promover beta somente após aprovação, versionCode >=56. Se ainda houver falhas, rodada corretiva; não ampliar escopo prematuramente.
