# Validação — alpha.53

Base alpha.52, código 52. Entrega alpha.53, código 53.

## Evidências

- Compilação de lógica Kotlin com kotlinc local/JVM 17 e adaptador JUnit por reflexão: 245 métodos aprovados, 0 falhas; 7 novos (3 política, 2 editor simulado, 2 aprendizado). 9 métodos que exigem bibliotecas JSON/SymSpellKt reais não executados. Não equivale ao build Android ou execução JUnit/Gradle oficial. O adaptador Android e as alterações no serviço IME foram revisados estaticamente.
- Python: 3 testes de auditoria VERO e 13 de distribuição sintética aprovados. XML, JSON, YAML analisados; comparação com ZIP alpha.52 sem arquivos removidos. SDK, minSdk, applicationId, assinatura, Secrets, workflow, cinco variantes, Core, Gemini e atualizador preservados; comportamento de disponibilidade do Gemini muda apenas em busca/filtro.
- GitHub: commits alpha.51 b4dfe6d e alpha.52 0763a41 encontrados. Status combinado de ambos sem registros; não confirma sucesso nem falha de Actions. Nenhum push ou workflow disparado por esta entrega. Último CI comprovado no histórico: alpha.50. Sem Gradle/SDK local, APK, lint, testes instrumentados, aparelho, chamadas reais Gemini ou benchmark.

## Decisões

- Base real: ZIP alpha.52, versionCode 52; nova alpha.53, código 53. Sem novas dependências, permissões, modelos ou serviços externos.
- `EditorLanguagePolicy` separa texto comum, pesquisa/filtro, endereços e bloqueios; `KeyboardEditorLayout` traduz os sinalizadores Android. Campos textuais normais com IME_ACTION_SEARCH e campos TYPE_TEXT_VARIATION_FILTER recebem sugestões manuais por prefixo não vazio se o editor permitir. Não prevê próxima palavra, não usa vocabulário pessoal, não aprende, não autocorrige e não ativa Gemini nesses campos. Campos de pesquisa antes classificados como texto comum passam a ter esse comportamento. A aceitação permanece explícita e revalida o prefixo no editor. Preservados bloqueios NO_SUGGESTIONS, AUTO_COMPLETE, senhas, NO_PERSONALIZED_LEARNING, tipos não textuais e variações desconhecidas. A captura de tela recebida mostra ausência da barra e botão buscar, mas não revela os flags reais; não há garantia de que o campo específico passe a exibi-la.
- Aprendizado opcional da alpha.52: uma escolha elegível já prioriza o par como alternativa manual na próxima digitação idêntica. Três escolhas continuam necessárias para a substituição automática aprendida (equilibrado/forte); o ranking linguístico usado pela autocorreção permanece separado. Revalida origem/destino conhecidos, mantém palavra original e prioridade do dicionário pessoal, respeita as duas opções existentes e não aumenta a capacidade de armazenamento. Sem aprendizado em buscas.
- 245 métodos Kotlin/JVM locais aprovados (7 novos, adaptador JUnit), 16 testes Python aprovados. XML/JSON/YAML verificados; nenhum arquivo anterior removido. Commits alpha.51 `b4dfe6d` e alpha.52 `0763a41` encontrados no GitHub; consulta de status combinada sem registros, não confirma CI. Sem compilação Android/Gradle, lint, APK, teste real no ChatGPT ou desempenho medido. Consulte docs/VALIDACAO-ALPHA53.md. Beta.1 deve usar código 54 ou superior após homologação.

## Checklist de homologação

1. CI alpha.53: testes JVM oficiais, lint, cinco APKs assinados, atualização e versão 53.
2. Campo de busca da captura original, busca de produtos, filtro de lista, campo normal, e-mail, URI, senha e números. Capturar somente metadados dos flags se necessário; não registrar texto. Campos NO_SUGGESTIONS, AUTO_COMPLETE e NO_PERSONALIZED_LEARNING continuam bloqueados. Testar busca sem previsão pós-espaço, sem correção ao buscar e aceitação explícita de uma sugestão sem alterar outro trecho.
3. Testar opções de frequência/correções desligadas e ligadas; uma escolha elegível deve influenciar sugestões, três devem permitir correção automática nos níveis previstos. Desfazer, limpar, trocar de editor e proteger dicionário pessoal. Não aprender termos de pesquisa.
4. Homologar Gemini no ChatGPT com e sem anexos conforme docs/VALIDACAO-ALPHA51.md. Somente promover para beta após os testes essenciais, com versionCode >=54.
