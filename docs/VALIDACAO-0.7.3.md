# Validação 0.7.3 — Pontuação gramatical contextual

Base exclusiva: UaiTeclado-v0.7.2-source.zip (175). Entrega 0.7.3 (176), SDK 36.

## Implementação

- `ContextualPunctuation` oferece até uma proposta contextual por fragmento de até 48 caracteres: vírgulas depois de saudações, conectivos e vocativos selecionados, antes de conjunções adversativas em alguns contextos; interrogação em construções iniciais reconhecidas; dois-pontos em gatilhos editoriais; fechamento de um parêntese ou aspas simples de abertura (retas duplas, curvas duplas, angulares); substituição de três pontos ASCII seguidos de espaço por reticências Unicode. Preserva as letras originais, inclusive acentos decompostos. Não é um analisador gramatical geral: perguntas indiretas ou frases ambíguas podem receber propostas; nunca são aplicadas automaticamente. Não fecha sinais aninhados nem analisa parágrafos inteiros.
- O componente reutiliza `SmartPunctuation.colonCues`, incluindo seis novos gatilhos (`importante`, `nota`, `lembrete`, `resultado`, `pergunta`, `resposta`) para o espaço após dois-pontos explícitos. Os gatilhos editoriais são reconhecidos mesmo se faltarem no dicionário, como `lembrete`.
- O snapshot só oferece pontuação contextual com configuração Pontuação inteligente habilitada, campo de linguagem comum, cursor conhecido sem seleção e sem texto à direita. Rejeita fragmentos estruturados, caixa alta/mista, números, tabulações e fragmentos possivelmente truncados. O worker verifica a última palavra reconhecida (exceto gatilhos de dois-pontos), preserva sugestões pessoais e correções aprendidas, mantém a prioridade de espaçamento e não altera a evidência automática. Seleção usa o trecho original exato, revalidação de contexto, batch e recuperação existente; Backspace imediato restaura a grafia original sem rejeição aprendida, se cursor e texto continuarem intactos. Histórico opcional existente continua disponível.
- A barra mantém três sugestões e até 13 opções totais. Não muda layout, armazenamento, permissões, dependências ou uso de IA. O texto das opções pode ficar truncado visualmente em telas estreitas; homologar leitura e escolha. Não há nova ação automática gramatical; somente o ajuste de espaço explícito foi ampliado. A maioria das propostas aparece antes do espaço final da frase; reticências são a exceção.

## Validação

- Python: 71 testes aprovados nos sete scripts test-*.py; metadados de versão sincronizados e verificados.
- Primeira rodada Kotlin/JVM isolada: 652 aprovados, uma falha (`Lembrete` não constava no dicionário editorial); o gatilho de dois-pontos foi corrigido e a lista compartilhada com SmartPunctuation. A seleção seguinte também inclui a validação do guard de desfazer. Resultado final: 653 métodos aprovados, zero falhas e 23.533 chamadas de asserção (644 métodos e 23.411 asserções na 0.7.2); nove métodos novos.
- Léxicos conferidos: 11.223 palavras editoriais distintas, 886 contextos, 429 registros de correção, 126 padrões de espaçamento preservados. Workflow de release e dependências idênticos à versão anterior; SDK 36 e configuração de assinatura e cinco variantes mantidas.
- Kotlin/JVM isolado via kotlinc 1.9.0 e runner reflexivo com substitutos mínimos do JUnit, como na versão anterior. Excluídos CoreConfigParserTest, SymSpellKtAdapterTest e WritingRequestRunnerTest; fontes com dependências Android/AndroidX/JSON/SymSpell, WritingRequestRunner e ToolbarIcons não compiladas. Não equivale a Gradle/JUnit integral. A integração em UaiImeService e SettingsScreens foi revisada estaticamente.

## Homologação pendente

Executar o workflow, instalar sobre 0.7.2 e testar as sugestões com Pontuação inteligente habilitada/desabilitada, cursor antes de sinal, seleção, buscas, URLs, números, mudança de aplicativo, opções expandidas e Backspace imediato. Conferir preservação de digitação por deslize, voz, clipboard, emoticons, autocorreção, histórico, configurações e demais recursos. Não há Gradle/SDK Android disponíveis no ambiente local; não houve APK, lint, suíte Gradle integral, corpus de frequência real nem medição de latência/RAM. Próxima etapa: 0.7.4 (177), expansão da autocorreção.
