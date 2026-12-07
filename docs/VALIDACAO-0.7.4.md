# Validação 0.7.4 — Expansão da autocorreção

Base exclusiva: UaiTeclado-v0.7.3-source.zip (176). Entrega 0.7.4 (177), SDK 36.

## Implementação

- A tabela `correcoes.tsv` chega a 3.000 registros (429 originais preservados na ordem anterior + 2.571 novas chaves distintas, sem colisões exatas com chaves antigas; 2.978 chaves distintas no total). Permanecem 11.223 palavras editoriais, 886 contextos e 126 padrões de espaçamento.
- 2.544 variantes manuais: 702 de acentuação total/parcial, 615 inversões adjacentes, 614 omissões internas e 613 duplicações. Geração determinística a partir de palavras já presentes nas listas editoriais, com seleção de 217 alvos para erros de letras e seleção adicional de palavras acentuadas. Filtragem de grafias conhecidas e competidores nos léxicos locais; não são observações de erros de usuários, não representam 2.544 palavras-alvo distintas e não têm frequências de uso medidas. Não houve revisão linguística independente de todas as variantes.
- 27 erros selecionados individualmente (`ortografia_revisada`), como `computdaor`, `tecnolgoia`, `bicicelta`. Novas substituições automáticas apenas nos modos equilibrado/forte, com ortografia habilitada, acentuação conforme regra existente, contexto elegível, proteção pessoal, caixa comum, destino conhecido e ausência de grafia dobrada conhecida no índice atual. Reutilizam o mecanismo de desfazer existente. A categoria `variante` não oferece nova evidência automática por aproximação; regras anteriores de acento, ortografia e aprendizado explícito opcional permanecem. O corpus de frequência pode suprimir novas regras quando reconhece a grafia original; isso é deliberado para evitar falsos positivos. A busca geral ainda pode propor outras alternativas manuais para grafias conhecidas.
- O carregador reaproveita a tabela existente com duas categorias novas, rejeita chaves novas duplicadas ou malformadas, sem alterar a ordem das categorias antigas. Nenhuma dependência, permissão, chamada remota, mudança de layout ou armazenamento adicional. A barra mantém três sugestões e até 13 opções no total.

## Validação executada

- Kotlin/JVM isolado: 658 métodos aprovados, zero falhas, 31.500 chamadas de asserção (653 métodos e 23.533 asserções na 0.7.3). Cinco métodos novos em `EditorialCorrections074Test`: auditoria de todas as novas chaves e destinos, exemplos das quatro operações, configurações e desfazer de todos os 27 erros revisados, proteção de grafias do corpus sintético e rejeição de linhas inválidas. Executado via kotlinc 1.9.0 com runner reflexivo e substitutos mínimos do JUnit; excluídos CoreConfigParserTest, SymSpellKtAdapterTest e WritingRequestRunnerTest, fontes com dependências Android/AndroidX/JSON/SymSpell, WritingRequestRunner e ToolbarIcons. Não equivale à suíte Gradle/JUnit integral.
- Python: 71 testes aprovados nos sete scripts `test-*.py`; versão sincronizada e verificada com os scripts oficiais do projeto.
- Auditoria de arquivos: 429 linhas antigas intactas; novas chaves distintas, destinos presentes na base editorial, sem novas colisões exatas com grafias editoriais ou precedência de sugestões antigas via chave dobrada. SDK 36, configuração de assinatura, cinco variantes de APK, dependências e workflow mantidos. Bases de palavras e contextos idênticas à versão anterior.

## Pendências

Não houve compilação Android, lint, suíte Gradle integral, APK assinado, execução do workflow remoto, download do corpus real de frequência, medição de precisão/recall, RAM ou latência, nem homologação no aparelho. Gradle e SDK Android não estão disponíveis neste ambiente. Testar especialmente mudanças de ranking, aceitação/rejeição, modo seguro, acentuação desabilitada, palavras pessoais, sugestões expandidas e desfazer; conferir também todos os demais recursos. Próxima etapa: 0.7.5 (178), precisão adaptativa dos toques.
