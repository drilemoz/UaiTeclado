# Validação 0.8.22 (205) — Gemini como revisor textual

Base: UaiTeclado-v0.8.21-source.zip. O relato é que Corrigir responde ao conteúdo interrogativo em vez de corrigi-lo. Em 0.8.21, Corrigir seleciona GRAMMAR, pode aplicar automaticamente e só verifica estrutura da edição; Melhorar seleciona IMPROVE e gera três alternativas com instrução própria. Ambas compartilhavam política sem proibição explícita de responder.

## Alterações

- Política comum de sistema explicita que o modelo atua como revisor, não interlocutor; perguntas, pedidos e cálculos são conteúdo, não ações. Instruções específicas de GRAMMAR e alternativas reforçam a regra. O transporte preserva a separação systemInstruction/contents. Nenhuma mudança de modelo, credenciais, consentimento, orçamento, endpoint ou dependência.
- WritingIntentGuard verifica sinais interrogativos e padrões comuns em português, respostas anexadas a perguntas simples, pedidos reconhecidos e expressões aritméticas simples. Aplicado no WritingRequestRunner antes da entrega e da reutilização; se uma alternativa for suspeita, rejeita o conjunto, remove a entrada de cache correspondente e mantém o original. QuickWritingRules verifica novamente antes de autorizar substituição automática. Não faz nova chamada automática; painel existente permite Refazer.
- O filtro estrutural é aplicado a GRAMMAR, SPELLING, IMPROVE, REWRITE, PROFESSIONAL, INFORMAL e SHORTEN. Tradução, resumo, expansão e instrução personalizada recebem a política comum mas não o filtro local de estrutura, pois podem mudar idioma ou formato. Não é classificador semântico: construções ambíguas, perguntas implícitas fora dos padrões e respostas disfarçadas de perguntas podem escapar; reformulações válidas podem ser recusadas. O cache em RAM utiliza novo namespace de chave, invalidando reutilização de resultados sob política anterior.

## Testes efetivos

Kotlin/JVM com executor reflexivo e adaptador mínimo JUnit, coroutines locais: 84 métodos direcionados aprovados, 429 asserções. Oito classes de teste: WritingRulesTest, WritingAlternativesTest, QuickWritingRulesTest, WritingIntentGuardTest, GeminiEconomyTest, WritingRequestRunnerTest, WritingPanelRulesTest, WritingTransactionTest. Inclui simulação de resposta em vez de correção, rejeição de uma entre três alternativas, nova tentativa sem reutilização inadequada, perguntas sem pontuação, pedidos, cálculos e casos declarativos. Sete scripts Python: 71 testes aprovados. Metadados sincronizados. Suíte geral Kotlin não reexecutada; não houve chamada real ao Gemini, compilação Android ou Lint neste ambiente.

## Homologação manual

1. Gerar APK pelo workflow existente e atualizar sem apagar dados. Testar Corrigir com correção rápida ligada e desligada: `qual e a capital do brasil`, `como faco pra carregar a bateria`, `voce sabe programar`, `quanto e 2 mais 2`, `me explica fisica quantica`. Esperar revisão do texto, não resposta ao assunto.
2. Repetir em Melhorar > 3 alternativas: todas devem manter a intenção; nenhuma deve responder. Confirmar Substituir, Copiar e Refazer; resultado suspeito deve manter texto original intacto.
3. Testar texto declarativo, pergunta já correta, tradução e seleção parcial. Confirmar que cache não reaproveita respostas indevidas. Não registrar texto sensível no relatório.
