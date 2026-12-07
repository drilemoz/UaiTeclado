# Validação 0.8.2 — Ampliação da cobertura gramatical

Base exclusiva: UaiTeclado-v0.8.1-source.zip (184). Entrega: 0.8.2 (185), compileSdk/targetSdk 36 e minSdk 26.

## Implementação

- `ContextualGrammar`: 214 construções explícitas (68 preservadas + 146), 42 famílias de conjugação por pessoa e tempo (10 + 32), 49 substantivos em pares singular/plural (98 formas, incluindo as 8 formas plurais anteriores) e 36 famílias adjetivais (6 + 30). Não se trata de 42 verbos distintos: alguns têm duas famílias temporais. As construções e famílias não integram `correcoes.tsv`.
- Sujeito pronominal explícito com ou sem negação `não`; concordância nominal em singular/plural com determinante de gênero/número compatível, inclusive demonstrativos. Famílias com formas compartilhadas (recebemos, conseguimos, lemos, cremos, vimos) só produzem sugestão quando as interpretações convergem na mesma forma de destino. Preserva construções coloquiais `o que que`, repetições triplas e evita novos casos ambíguos de crase facultativa e sujeito `agente` sem artigo.
- Novas construções para subjuntivo presente e futuro, crase obrigatória e indevida, regência, pronomes na norma-padrão, mas/mais, mal/mau, porquês, impessoalidade e locuções. Revisão manual, não julgamento de variedade regional nem correção automática. Nenhuma mudança nas demais famílias do motor automático.
- Mantém edição contextual de até 64 caracteres, proteção de contexto truncado, campos especiais, seleção, texto à direita, caixa mista e dicionário pessoal; usa a mesma configuração Pontuação inteligente, a mesma posição contextual, o mecanismo validado de substituição e o desfazer imediato. Não há nova dependência, rede ou permissão. Mantidas três sugestões visíveis e até 13 totais.
- Bases editoriais preservadas byte a byte: 11.223 palavras, 5.135 contextos, 3.000 registros de autocorreção (2.978 chaves distintas), 126 padrões de espaçamento. Workflow, manifesto, assinatura e cinco variantes de APK preservados.

## Testes executados

- Kotlin/JVM isolado: 697 métodos, 45.998 asserções, zero falhas (0.8.1: 692 e 45.764). Cinco novos métodos em GrammarExpansion082Test: concordância verbal negativa, singular/plural nominal, construções explícitas, controles válidos/ambíguos e evidência de autocorreção/proteção do dicionário pessoal. Os testes anteriores foram mantidos integralmente. A suíte inclui os testes anteriores de aceitação, rejeição de transação e desfazer contextual. Não há teste de cada combinação possível.
- Kotlin 1.9.0, runner reflexivo e substitutos mínimos de JUnit; excluídos CoreConfigParserTest, SymSpellKtAdapterTest, WritingRequestRunnerTest, fontes dependentes de Android/AndroidX/JSON/SymSpell, WritingRequestRunner e ToolbarIcons. Não equivale à suíte Gradle integral.
- Python: 71 testes aprovados nos sete scripts test-*.py; verificação de versão aprovada. Auditoria dos arquivos, preservação das bases e integridade do ZIP realizadas antes da entrega.

## Limitações

- A expansão é baseada em padrões e famílias selecionadas, não em um analisador sintático universal; não reconhece toda a concordância em textos longos ou todos os tempos verbais. Casos sem interpretação única entre as famílias cadastradas são ignorados. Uma sugestão manual pode não ser apropriada para o significado pretendido; não há medição de precisão em corpus independente. Gramática e pontuação ainda compartilham a mesma opção e posição contextual.
- Sem Gradle e SDK Android neste ambiente: build, lint, suíte Gradle, corpus oficial de frequência, geração/assinatura dos APKs e homologação não executados. Também não foi medido o impacto de RAM/CPU/latência das novas tabelas. No aparelho, acrescentar aos cenários de HOMOLOGACAO-0.8.0.md: `Eles não tem`, `O computador atualizada`, `Quando eu poder sair`, `Isso é para mim fazer`, aceitar e desfazer; preservar `Ele recebemos` sem sugestão gramatical de tempo ambíguo, `Graças a sua colaboração`, `O que que aconteceu`, campos especiais e preferências desativadas. Testar com vocabulário oficial e pessoal, sem dados sensíveis reais.
- Próxima entrega 0.8.3 (186): aprendizado contextual e portabilidade da memória de expressões. Consulte PLANEJAMENTO-COMPLEMENTAR.md.
