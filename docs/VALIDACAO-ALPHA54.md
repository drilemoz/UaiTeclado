# Validação — alpha.54

Base alpha.53, código 53. Entrega alpha.54, código 54.

## Alterações e decisões

- Base: ZIP alpha.53, versionCode 53. Nova alpha.54, código 54. Aprendizado contextual opcional, com consentimento separado e dependente da frequência ativa, desligado por padrão.
- `PersonalContext.kt`: até 200 pares de palavras conhecidas consecutivas, contagem limitada a 30, previsão a partir de três ocorrências. Persistência privada local, sem histórico de frases completas, horários, apps ou rede. Limpar aprendizado remove também os pares; desligar pausa o uso e a coleta. Os pares contêm palavras reais e podem revelar hábitos; não são criptografados separadamente.
- `TypingController` verifica dois tokens digitados pelo próprio teclado, consecutivos, com espaço confirmado e contexto anterior correspondente. Interrompe sequência por colagem, exclusão, seleção/mudança de cursor, troca de editor, pontuação, autocorreção, sugestões aceitas ou desativação. Não aprende palavras escolhidas na barra nesta fase contextual. Somente campos comuns elegíveis à frequência; pesquisa, senha, endereço e bloqueios preservados. Apps que não sinalizam dados sensíveis permanecem uma limitação.
- Sugestões: prevê próxima palavra e oferece conclusões compatíveis com prefixo, preservando palavra digitada, correções linguísticas e dicionário pessoal. Não usa pares na decisão de autocorreção. Consulta índice imutável no worker existente; sem dependência nova, medição de desempenho ou alegação de ganhos.
- Testes: 252 métodos Kotlin/JVM locais aprovados (7 novos; adaptador JUnit local); 16 testes Python aprovados. 9 métodos dependentes de bibliotecas reais não executados. Sem SDK/Gradle, build Android, lint, CI confirmado desta versão, teste em aparelho ou Gemini real. Consulte `docs/VALIDACAO-ALPHA54.md`. Beta.1 somente após homologação, versionCode >=55.

## Evidências locais

- Kotlin: `kotlinc` JVM 17, adaptador JUnit por reflexão reaproveitado da rodada anterior. Resultado `PASS=252 FAIL=0`. Excluídos `CoreConfigParserTest` e `SymSpellKtAdapterTest` (9 métodos). Novos testes: limiar, prefixo/acentos/caixa, proteção de correções e vocabulário pessoal, restrições e dados inválidos, capacidade, serialização e snapshot; editor simulado: sequência, colagem, nova linha, correção, cursor, texto externo e falha de commit.
- Python: `python scripts/test-auditar-vero.py` (3), `python scripts/test-preparar-apks.py` (13), todos aprovados.
- Android/Compose, persistência SharedPreferences, callbacks de seleção reais e integração no serviço revisados estaticamente, não compilados. Nenhum push ou workflow executado nesta entrega. Não foi confirmado novo CI.

## Checklist

1. GitHub Actions alpha.54, lint, cinco APKs e assinatura; confirmação de builds anteriores.
2. Habilitar frequência e aprendizado contextual, digitar três vezes dois termos conhecidos separados por espaço; verificar previsão após a primeira palavra, prefixo compatível, preservação da correção e reinício do app. Testar limpeza, desativação e mudança de editor. Verificar se callbacks de seleção ou preferências interrompem a sequência no aparelho.
3. Testar campos sensíveis e busca, texto colado, seleção de sugestão, autocorreção, pontuação e exclusão; não aprender nesses cenários. Testar Gemini conforme alpha.51 e pesquisa conforme alpha.53.
4. Só promover a beta depois da homologação real. Priorizar precisão de toques vizinhos e falsos positivos após testes, sem expansão prematura.
