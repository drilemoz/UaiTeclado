# Validação — alpha.57

Base alpha.56, código 56; entrega alpha.57, código 57.

## Alterações e decisões

- Base real: ZIP alpha.56, versionCode 56; alpha.57, código 57. Concordância verbal ampliada para a expressão «a gente» no início visível de frase, com alguns advérbios intermediários. Correção de formas de primeira pessoa do plural após sujeito singular explícito (por exemplo, «você precisamos» → «você precisa»). «Eu estao», «ela estao» e «nós estao» recebem a concordância adequada. Regras de concordância permanecem restritas aos modos equilibrado/forte e à opção de ortografia; a opção de acentos continua respeitada.
- Acentuação de «que» → «quê» ao terminar pergunta com «?», depois de «por», «para», «pra» ou «o», sem texto não branco à direita. Preserva «por que» ao digitar espaço. Funciona também no modo seguro com acentos ligados. Não reescreve palavras anteriores nem usa rede; regras de lista fechada, não análise gramatical geral.
- Reconhecimento de «a gente» conservador: exige começo visível ou pontuação seguida de espaço/quebra de linha, rejeita início truncado e não infere sujeito a partir de «com a gente»/«eu e a gente». Mantidos limites do editor, dicionário pessoal e desfazer; frases ambíguas, citações e formas coloquiais ainda podem exigir correção manual ou desativação da concordância.
- Testes locais: 269 métodos Kotlin/JVM aprovados (6 novos, adaptador JUnit por reflexão), 16 testes Python aprovados; 9 métodos dependentes de bibliotecas reais não executados. Sem Gradle/SDK, build Android, lint, CI confirmado desta versão, teste em aparelho, Gemini real ou benchmark. Commits alpha.52–56 encontrados no GitHub, mas execução dos workflows não confirmada nesta rodada. Consulte `docs/VALIDACAO-ALPHA57.md`. Beta.1 somente após homologação, versionCode >=58.

## Evidências locais

- `kotlinc` JVM 17 com adaptador JUnit local reutilizado da alpha.56: `PASS=269 FAIL=0`. Foram excluídos `CoreConfigParserTest` e `SymSpellKtAdapterTest` (9 métodos). Novo `ContextGrammar57Test`: seis métodos verificando sujeito singular composto, preservação de contexto incerto, flexões com sujeito explícito, acento interrogativo final, opções, desfazer e digitação sequencial simulada. Não é teste de InputConnection real nem amostra representativa de textos.
- `python scripts/test-auditar-vero.py`: 3 aprovados; `python scripts/test-preparar-apks.py`: 13 aprovados.
- GitHub: commit alpha.56 `bccd92d`, alpha.55 `38b38d7`, alpha.54 `d00482a`, alpha.53 `f02a074`, alpha.52 `0763a41` encontrados. Não foi possível obter resultados de CI nesta rodada; presença de commit não equivale a build aprovado.
- Refatoração: 66 arquivos Kotlin de produção, 5832 linhas (antes 5816), serviço IME permanece com 499 linhas. Alterações em `AgreementCorrection.kt` e `ContextualCorrection.kt`. Sem novas dependências, mudanças de layout, privacidade, permissões ou novas configurações. SDK 36/minSdk 26, applicationId, assinatura, quatro Secrets, workflow, cinco APKs, Core e endereço institucional preservados.

## Homologação obrigatória

1. Confirmar builds das versões pendentes e da alpha.57, lint, APKs assinados e instalação/atualização.
2. Testar concordância com «a gente», pronomes explícitos e variantes informais, textos ambíguos, modo seguro e desfazer em editor real. Verificar digitação sequencial, campos protegidos e dicionário pessoal.
3. Testar acento de «por quê?» e preservar «por que» durante a escrita. Confirmar ausência de correções com acentos desligados.
4. Homologar colagem rápida, aprendizado pessoal, pesquisa e Gemini no ChatGPT com/sem anexos, conforme validações anteriores. Beta.1 somente após homologação, código >=58. Sem alegações de ganho de precisão global ou desempenho medido.
